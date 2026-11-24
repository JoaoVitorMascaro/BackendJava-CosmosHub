package com.cosmoshub.api.controller;

import com.cosmoshub.api.dto.AlterarSenhaRequest;
import com.cosmoshub.api.dto.LoginInfoResponse;
import com.cosmoshub.api.dto.LoginRequest;
import com.cosmoshub.api.dto.LoginResponse;
import com.cosmoshub.api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/login")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return service.autenticar(req);
    }

    @GetMapping("/{cadastroId}")
    public LoginInfoResponse buscar(@PathVariable Long cadastroId) {
        return service.buscarPorCadastroId(cadastroId);
    }

    @PutMapping("/{cadastroId}/senha")
    public ResponseEntity<Void> alterarSenha(@PathVariable Long cadastroId,
                                             @Valid @RequestBody AlterarSenhaRequest req) {
        service.alterarSenha(cadastroId, req);
        return ResponseEntity.noContent().build();

    }
}