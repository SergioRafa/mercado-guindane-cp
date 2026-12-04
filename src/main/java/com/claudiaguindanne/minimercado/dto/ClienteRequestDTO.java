package com.claudiaguindanne.minimercado.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequestDTO(
        @NotBlank(message = "Nome do cliente e obrigatorio")
        String nome,

        @Size(max = 30, message = "Telefone deve ter no maximo 30 caracteres")
        String telefone,

        @Size(max = 255, message = "Endereco deve ter no maximo 255 caracteres")
        String endereco,

        @Size(max = 20, message = "CEP deve ter no maximo 20 caracteres")
        String cep,

        @Size(max = 255, message = "Referencia deve ter no maximo 255 caracteres")
        String referencia
) {
}

