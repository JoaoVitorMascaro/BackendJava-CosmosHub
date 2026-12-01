package com.cosmoshub.api.repository;

import com.cosmoshub.api.model.Curtida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CurtidaRepository extends JpaRepository<Curtida, Long> {

    @Modifying
    @Query("delete from Curtida c where c.usuario.id = :id")
    void apagarDoUsuario(@Param("id") Long id);

    @Modifying
    @Query("delete from Curtida c where c.publicacao.id in " +
            "(select p.id from Publicacao p where p.autor.id = :id)")
    void apagarDasPublicacoesDoAutor(@Param("id") Long id);

    Optional<Curtida> findByPublicacaoIdAndUsuarioId(Long publicacaoId, Long usuarioId);

    long countByPublicacaoIdAndCurtidaAtivaTrue(Long publicacaoId);

    boolean existsByUsuarioId(Long cadastroId);
}

