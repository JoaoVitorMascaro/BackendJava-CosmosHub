package com.cosmoshub.api.repository;

import com.cosmoshub.api.model.Cadastro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CadastroRepository extends JpaRepository<Cadastro, Long> {

    boolean existsByEmail(String email);

    boolean existsByTipoUsuario(String tipoUsuario);

    boolean existsByCpf(String cpf);

    boolean existsByRa(String ra);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByCpfAndIdNot(String cpf, Long id);

    boolean existsByRaAndIdNot(String ra, Long id);

    Optional<Cadastro> findByEmail(String email);
}