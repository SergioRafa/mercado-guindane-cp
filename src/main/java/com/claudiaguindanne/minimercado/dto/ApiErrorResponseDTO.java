package com.claudiaguindanne.minimercado.dto;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponseDTO(
        Instant timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        Map<String, String> camposInvalidos
) {
    public static ApiErrorResponseDTO of(
            int status,
            String erro,
            String mensagem,
            String caminho
    ) {
        return new ApiErrorResponseDTO(Instant.now(), status, erro, mensagem, caminho, null);
    }

    public static ApiErrorResponseDTO comCampos(
            int status,
            String erro,
            String mensagem,
            String caminho,
            Map<String, String> camposInvalidos
    ) {
        return new ApiErrorResponseDTO(Instant.now(), status, erro, mensagem, caminho, camposInvalidos);
    }
}
