package com.cosmoshub.api.service;

import java.time.LocalDateTime;

import com.cosmoshub.api.dto.*;
import com.cosmoshub.api.exception.RegraNegocioException;
import com.cosmoshub.api.model.Login;
import com.cosmoshub.api.repository.LoginRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final LoginRepository loginRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(LoginRepository loginRepository, PasswordEncoder passwordEncoder) {
        this.loginRepository = loginRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public LoginResponse autenticar(LoginRequest req) {
        // Mesma mensagem para "e-mail não existe" e "senha errada":
        // quem tenta invadir não descobre quais e-mails estão cadastrados.
        Login login = loginRepository.findByCadastroEmail(req.cadastro().trim().toLowerCase())
                .orElseThrow(() -> new RegraNegocioException(
                        "E-mail ou senha inválidos", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(req.senha(), login.getSenha())) {
            throw new RegraNegocioException("E-mail ou senha inválidos", HttpStatus.UNAUTHORIZED);
        }

        return new LoginResponse("Login realizado com sucesso",
                CadastroResponse.de(login.getCadastro()));
    }

    @Transactional(readOnly = true)
    public LoginInfoResponse buscarPorCadastroId(Long cadastroId) {
        Login login = loginRepository.findByCadastroId(cadastroId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Login não encontrado", HttpStatus.NOT_FOUND));
        return new LoginInfoResponse(cadastroId, login.getDataAlteracao());
    }

    @Transactional
    public void alterarSenha(Long cadastroId, AlterarSenhaRequest req) {
        Login login = loginRepository.findByCadastroId(cadastroId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Login não encontrado", HttpStatus.NOT_FOUND));

        if (!passwordEncoder.matches(req.senhaAtual(), login.getSenha())) {
            throw new RegraNegocioException("Senha atual incorreta", HttpStatus.UNAUTHORIZED);
        }

        login.setSenha(passwordEncoder.encode(req.novaSenha()));
        login.setDataAlteracao(LocalDateTime.now());
    }
}