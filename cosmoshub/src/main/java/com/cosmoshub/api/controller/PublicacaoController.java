package com.cosmoshub.api.controller;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;
import com.cosmoshub.api.dto.PublicacaoRequest;
import com.cosmoshub.api.dto.PublicacaoResponse;
import com.cosmoshub.api.dto.StatusPublicacaoRequest;
import com.cosmoshub.api.service.PublicacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/publicacoes")
public class PublicacaoController {

    private final PublicacaoService service;

    public PublicacaoController(PublicacaoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PublicacaoResponse> criar(@Valid @RequestBody PublicacaoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(req));
    }

    @GetMapping
    public List<PublicacaoResponse> listar(@RequestParam(defaultValue = "Aprovado") String status) {
        return service.listar(status);
    }

    @GetMapping("/usuario/{cadastroId}")
    public List<PublicacaoResponse> listarDoUsuario(@PathVariable Long cadastroId) {
        return service.listarDoAutor(cadastroId);
    }

    @PostMapping(value = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PublicacaoResponse enviarImagem(@PathVariable Long id,
                                           @RequestParam Long cadastroId,
                                           @RequestParam MultipartFile imagem) {
        return service.salvarImagem(id, cadastroId, imagem);
    }

    @DeleteMapping("/{id}/imagem")
    public PublicacaoResponse removerImagem(@PathVariable Long id,
                                            @RequestParam Long cadastroId) {
        return service.removerImagem(id, cadastroId);
    }

    @GetMapping("/{id}/imagem")
    public ResponseEntity<Resource> verImagem(@PathVariable Long id) {
        Path arquivo = service.arquivoDaImagem(id);
        String nome = arquivo.getFileName().toString();
        MediaType tipo = nome.endsWith(".png") ? MediaType.IMAGE_PNG
                : nome.endsWith(".webp") ? MediaType.parseMediaType("image/webp")
                : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(tipo).body(new FileSystemResource(arquivo));
    }

    @GetMapping("/{id}")
    public PublicacaoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}")
    public PublicacaoResponse atualizar(@PathVariable Long id,
                                        @Valid @RequestBody PublicacaoRequest req) {
        return service.atualizar(id, req);
    }

    @PutMapping("/{id}/status")
    public PublicacaoResponse avaliar(@PathVariable Long id,
                                      @Valid @RequestBody StatusPublicacaoRequest req) {
        return service.avaliar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id,
                                        @RequestParam Long cadastroId) {
        service.excluir(id, cadastroId);
        return ResponseEntity.noContent().build();
    }
}