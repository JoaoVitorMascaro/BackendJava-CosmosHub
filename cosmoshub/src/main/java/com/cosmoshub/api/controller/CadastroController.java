package com.cosmoshub.api.controller;

import com.cosmoshub.api.dto.CadastroRequest;
import com.cosmoshub.api.dto.CadastroResponse;
import com.cosmoshub.api.dto.CadastroUpdateRequest;
import com.cosmoshub.api.service.CadastroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cadastro")
public class CadastroController {

    private final CadastroService service;

    public CadastroController(CadastroService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CadastroResponse> cadastrar(@Valid @RequestBody CadastroRequest req,
                                                      @RequestParam(required = false) Long adminId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(req, adminId));
    }

    @GetMapping
    public List<CadastroResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public CadastroResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public CadastroResponse atualizar(@PathVariable Long id,
                                      @Valid @RequestBody CadastroUpdateRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}