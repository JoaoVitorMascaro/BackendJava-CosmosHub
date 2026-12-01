package com.cosmoshub.api.controller;

import com.cosmoshub.api.dto.CurtidaRequest;
import com.cosmoshub.api.dto.CurtidaResponse;
import com.cosmoshub.api.service.CurtidaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/publicacoes/{publicacaoId}/curtidas")
public class CurtidaController {

    private final CurtidaService service;

    public CurtidaController(CurtidaService service) {
        this.service = service;
    }

    @PostMapping
    public CurtidaResponse curtir(@PathVariable Long publicacaoId,
                                  @Valid @RequestBody CurtidaRequest req) {
        return service.curtir(publicacaoId, req.cadastroId());
    }

    @DeleteMapping
    public CurtidaResponse descurtir(@PathVariable Long publicacaoId,
                                     @RequestParam Long cadastroId) {
        return service.descurtir(publicacaoId, cadastroId);
    }
}