package com.cosmoshub.api.service;

import com.cosmoshub.api.dto.CurtidaResponse;
import com.cosmoshub.api.exception.RegraNegocioException;
import com.cosmoshub.api.model.Cadastro;
import com.cosmoshub.api.model.Curtida;
import com.cosmoshub.api.model.Publicacao;
import com.cosmoshub.api.repository.CadastroRepository;
import com.cosmoshub.api.repository.CurtidaRepository;
import com.cosmoshub.api.repository.PublicacaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CurtidaService {

    private final CurtidaRepository curtidaRepository;
    private final PublicacaoRepository publicacaoRepository;
    private final CadastroRepository cadastroRepository;

    public CurtidaService(CurtidaRepository curtidaRepository,
                          PublicacaoRepository publicacaoRepository,
                          CadastroRepository cadastroRepository) {
        this.curtidaRepository = curtidaRepository;
        this.publicacaoRepository = publicacaoRepository;
        this.cadastroRepository = cadastroRepository;
    }

    @Transactional
    public CurtidaResponse curtir(Long publicacaoId, Long cadastroId) {
        Publicacao publicacao = publicacaoRepository.findByIdAndExcluidoFalse(publicacaoId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Publicação não encontrada", HttpStatus.NOT_FOUND));

        if (!publicacao.getStatus().equals("Aprovado")) {
            throw new RegraNegocioException(
                    "Só é possível curtir publicações aprovadas", HttpStatus.BAD_REQUEST);
        }

        Cadastro usuario = cadastroRepository.findById(cadastroId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Cadastro não encontrado", HttpStatus.NOT_FOUND));

        Curtida curtida = curtidaRepository
                .findByPublicacaoIdAndUsuarioId(publicacaoId, cadastroId)
                .orElse(null);

        if (curtida == null) {
            curtida = new Curtida();
            curtida.setPublicacao(publicacao);
            curtida.setUsuario(usuario);
        }
        curtida.setCurtidaAtiva(true);
        curtidaRepository.save(curtida);

        return resposta(publicacaoId, true);
    }

    @Transactional
    public CurtidaResponse descurtir(Long publicacaoId, Long cadastroId) {
        Curtida curtida = curtidaRepository
                .findByPublicacaoIdAndUsuarioId(publicacaoId, cadastroId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Você ainda não curtiu esta publicação", HttpStatus.CONFLICT));

        if (!curtida.isCurtidaAtiva()) {
            throw new RegraNegocioException(
                    "Você já descurtiu esta publicação", HttpStatus.CONFLICT);
        }

        curtida.setCurtidaAtiva(false);

        return resposta(publicacaoId, false);
    }

    private CurtidaResponse resposta(Long publicacaoId, boolean ativa) {
        long total = curtidaRepository.countByPublicacaoIdAndCurtidaAtivaTrue(publicacaoId);
        return new CurtidaResponse(publicacaoId, ativa, total);
    }
}