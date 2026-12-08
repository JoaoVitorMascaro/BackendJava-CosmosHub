package com.cosmoshub.api.service;

import com.cosmoshub.api.dto.PublicacaoRequest;
import com.cosmoshub.api.dto.PublicacaoResponse;
import com.cosmoshub.api.dto.StatusPublicacaoRequest;
import com.cosmoshub.api.exception.RegraNegocioException;
import com.cosmoshub.api.model.Cadastro;
import com.cosmoshub.api.model.Publicacao;
import com.cosmoshub.api.repository.CadastroRepository;
import com.cosmoshub.api.repository.CurtidaRepository;
import com.cosmoshub.api.repository.PublicacaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PublicacaoService {

    private final PublicacaoRepository publicacaoRepository;
    private final CadastroRepository cadastroRepository;
    private final CurtidaRepository curtidaRepository;

    private final ImagemService imagemService;

    public PublicacaoService(PublicacaoRepository publicacaoRepository,
                             CadastroRepository cadastroRepository,
                             CurtidaRepository curtidaRepository,
                             ImagemService imagemService) {
        this.publicacaoRepository = publicacaoRepository;
        this.cadastroRepository = cadastroRepository;
        this.curtidaRepository = curtidaRepository;
        this.imagemService = imagemService;
    }

    @Transactional
    public PublicacaoResponse criar(PublicacaoRequest req) {
        Cadastro autor = buscarCadastro(req.cadastroId());

        Publicacao p = new Publicacao();
        p.setAutor(autor);
        p.setTitulo(req.titulo().trim());
        p.setConteudo(req.conteudo().trim());
        p.setStatus("Pendente");
        p = publicacaoRepository.save(p);

        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public List<PublicacaoResponse> listar(String status) {
        if (!List.of("Pendente", "Aprovado", "Rejeitado").contains(status)) {
            throw new RegraNegocioException(
                    "Status deve ser Pendente, Aprovado ou Rejeitado", HttpStatus.BAD_REQUEST);
        }
        return publicacaoRepository
                .findByStatusAndExcluidoFalseOrderByDataCriacaoDesc(status).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PublicacaoResponse buscar(Long id) {
        return toResponse(buscarAtiva(id));
    }

    @Transactional
    public PublicacaoResponse atualizar(Long id, PublicacaoRequest req) {
        Publicacao p = buscarAtiva(id);

        // Só o autor edita a própria publicação
        if (p.getAutor().getId().longValue() != req.cadastroId()) {
            throw new RegraNegocioException(
                    "Só o autor pode editar a publicação", HttpStatus.FORBIDDEN);
        }

        p.setTitulo(req.titulo().trim());
        p.setConteudo(req.conteudo().trim());
        p.setDataEdicao(LocalDateTime.now());

        // Editou, volta para análise
        p.setStatus("Pendente");
        p.setAprovadoPor(null);
        p.setDataAprovacao(null);

        return toResponse(p);
    }

    @Transactional
    public PublicacaoResponse avaliar(Long id, StatusPublicacaoRequest req) {
        Publicacao p = buscarAtiva(id);
        Cadastro aprovador = buscarCadastro(req.aprovadoPor());

        String tipo = aprovador.getTipoUsuario();
        if (!tipo.equals("Professor") && !tipo.equals("Administrador")) {
            throw new RegraNegocioException(
                    "Só Professor ou Administrador pode aprovar ou rejeitar", HttpStatus.FORBIDDEN);
        }

        p.setStatus(req.status());
        p.setAprovadoPor(aprovador);
        p.setDataAprovacao(LocalDateTime.now());

        return toResponse(p);
    }

    @Transactional
    public void excluir(Long id, Long cadastroId) {
        Publicacao p = buscarAtiva(id);
        Cadastro solicitante = buscarCadastro(cadastroId);

        boolean autor = p.getAutor().getId().equals(solicitante.getId());
        boolean admin = solicitante.getTipoUsuario().equals("Administrador");
        if (!autor && !admin) {
            throw new RegraNegocioException(
                    "Só o autor ou um Administrador pode excluir", HttpStatus.FORBIDDEN);
        }

        p.setExcluido(true); // exclusão lógica
    }

    // "Minhas publicações": todos os status, sem as excluídas
    @Transactional(readOnly = true)
    public List<PublicacaoResponse> listarDoAutor(Long cadastroId) {
        return publicacaoRepository
                .findByAutorIdAndExcluidoFalseOrderByDataCriacaoDesc(cadastroId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PublicacaoResponse salvarImagem(Long id, Long cadastroId, MultipartFile imagem) {
        Publicacao p = buscarDoAutor(id, cadastroId);
        imagemService.salvar(id, imagem);
        voltarParaAnalise(p);
        return toResponse(p);
    }

    @Transactional
    public PublicacaoResponse removerImagem(Long id, Long cadastroId) {
        Publicacao p = buscarDoAutor(id, cadastroId);
        imagemService.remover(id);
        voltarParaAnalise(p);
        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public Path arquivoDaImagem(Long id) {
        buscarAtiva(id);
        Path arquivo = imagemService.buscar(id);
        if (arquivo == null) {
            throw new RegraNegocioException("Imagem não encontrada", HttpStatus.NOT_FOUND);
        }
        return arquivo;
    }

    // ---------- auxiliares ----------

    private Publicacao buscarDoAutor(Long id, Long cadastroId) {
        Publicacao p = buscarAtiva(id);
        if (p.getAutor().getId().longValue() != cadastroId) {
            throw new RegraNegocioException(
                    "Só o autor pode editar a publicação", HttpStatus.FORBIDDEN);
        }
        return p;
    }

    // Mudou o conteúdo, precisa ser aprovado de novo
    private void voltarParaAnalise(Publicacao p) {
        p.setStatus("Pendente");
        p.setAprovadoPor(null);
        p.setDataAprovacao(null);
        p.setDataEdicao(LocalDateTime.now());
    }

    private Publicacao buscarAtiva(Long id) {
        return publicacaoRepository.findByIdAndExcluidoFalse(id)
                .orElseThrow(() -> new RegraNegocioException(
                        "Publicação não encontrada", HttpStatus.NOT_FOUND));
    }

    private Cadastro buscarCadastro(Long id) {
        return cadastroRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException(
                        "Cadastro não encontrado", HttpStatus.NOT_FOUND));
    }

    private PublicacaoResponse toResponse(Publicacao p) {
        long curtidas = curtidaRepository.countByPublicacaoIdAndCurtidaAtivaTrue(p.getId());
        return PublicacaoResponse.de(p, curtidas, imagemService.url(p.getId()));
    }
}