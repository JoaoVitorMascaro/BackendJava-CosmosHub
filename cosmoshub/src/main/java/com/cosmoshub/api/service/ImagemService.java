package com.cosmoshub.api.service;

import com.cosmoshub.api.exception.RegraNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Guarda a imagem de cada publicação em uploads/publicacao-{id}.{extensão}
@Service
public class ImagemService {

    private static final long TAMANHO_MAXIMO = 5 * 1024 * 1024;
    private static final String[] EXTENSOES = {"jpg", "png", "webp"};

    private final Path pasta = Path.of("uploads");

    public Path buscar(Long publicacaoId) {
        for (String extensao : EXTENSOES) {
            Path arquivo = pasta.resolve("publicacao-" + publicacaoId + "." + extensao);
            if (Files.exists(arquivo)) {
                return arquivo;
            }
        }
        return null;
    }

    // Endereço devolvido ao front. O "v" muda quando a imagem é trocada.
    public String url(Long publicacaoId) {
        Path arquivo = buscar(publicacaoId);
        if (arquivo == null) {
            return null;
        }
        return "/api/publicacoes/" + publicacaoId + "/imagem?v=" + arquivo.toFile().lastModified();
    }

    public void salvar(Long publicacaoId, MultipartFile imagem) {
        if (imagem.isEmpty() || imagem.getSize() > TAMANHO_MAXIMO) {
            throw new RegraNegocioException("A imagem deve ter até 5 MB", HttpStatus.BAD_REQUEST);
        }
        try {
            byte[] bytes = imagem.getBytes();
            String extensao = extensao(bytes);
            Files.createDirectories(pasta);
            remover(publicacaoId);
            Files.write(pasta.resolve("publicacao-" + publicacaoId + "." + extensao), bytes);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void remover(Long publicacaoId) {
        try {
            Path arquivo = buscar(publicacaoId);
            if (arquivo != null) {
                Files.delete(arquivo);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Confere o conteúdo do arquivo, não apenas o nome
    private String extensao(byte[] b) {
        if (b.length > 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (b.length > 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "png";
        }
        if (b.length > 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "webp";
        }
        throw new RegraNegocioException("Envie uma imagem JPG, PNG ou WebP", HttpStatus.BAD_REQUEST);
    }
}
