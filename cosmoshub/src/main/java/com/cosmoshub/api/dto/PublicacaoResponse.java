package com.cosmoshub.api.dto;

import com.cosmoshub.api.model.Publicacao;

import java.time.LocalDateTime;

public record PublicacaoResponse(
        Long id,
        Integer autorId,
        String autorNome,
        String titulo,
        String conteudo,
        String status,
        LocalDateTime dataCriacao,
        LocalDateTime dataEdicao,
        LocalDateTime dataAprovacao,
        long curtidas,
        String imagemUrl
) {
    public static PublicacaoResponse de(Publicacao p, long curtidas, String imagemUrl) {
        return new PublicacaoResponse(
                p.getId(),
                p.getAutor().getId(),
                p.getAutor().getNome(),
                p.getTitulo(),
                p.getConteudo(),
                p.getStatus(),
                p.getDataCriacao(),
                p.getDataEdicao(),
                p.getDataAprovacao(),
                curtidas,
                imagemUrl);
    }
}