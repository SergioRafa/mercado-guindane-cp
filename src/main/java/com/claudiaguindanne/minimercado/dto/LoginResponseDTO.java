package com.claudiaguindanne.minimercado.dto;

public record LoginResponseDTO(
        String token,
        String tipo,
        String username
) {
    public static LoginResponseDTO bearer(String token, String username) {
        return new LoginResponseDTO(token, "Bearer", username);
    }
}
