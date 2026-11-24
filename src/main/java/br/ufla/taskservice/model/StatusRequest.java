package br.ufla.taskservice.model;

import jakarta.validation.constraints.NotNull;

public record StatusRequest(
        @NotNull(message = "o status é obrigatório")
        TaskStatus status
) {
}
