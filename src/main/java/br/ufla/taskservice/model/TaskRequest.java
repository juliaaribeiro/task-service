package br.ufla.taskservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @NotBlank(message = "o título é obrigatório")
        @Size(max = 100, message = "o título deve ter no máximo 100 caracteres")
        String title,

        @Size(max = 500, message = "a descrição deve ter no máximo 500 caracteres")
        String description
) {
}
