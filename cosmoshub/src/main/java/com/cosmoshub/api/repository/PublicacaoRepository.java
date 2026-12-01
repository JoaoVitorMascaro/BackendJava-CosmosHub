package com.cosmoshub.api.repository;

import com.cosmoshub.api.model.Publicacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PublicacaoRepository extends JpaRepository<Publicacao, Long> {

    @Modifying
    @Query("delete from Publicacao p where p.autor.id = :id")
    void apagarDoAutor(@Param("id") Long id);

    @Modifying
    @Query("update Publicacao p set p.aprovadoPor = null where p.aprovadoPor.id = :id")
    void limparAprovador(@Param("id") Long id);

    // Todas as consultas ignoram as publicações com exclusão lógica (excluido = true)
    Optional<Publicacao> findByIdAndExcluidoFalse(Long id);

    List<Publicacao> findByStatusAndExcluidoFalseOrderByDataCriacaoDesc(String status);

    List<Publicacao> findByAutorIdAndExcluidoFalseOrderByDataCriacaoDesc(Long autorId);

    boolean existsByAutorId(Long cadastroId);

    boolean existsByAprovadoPorId(Long cadastroId);
}