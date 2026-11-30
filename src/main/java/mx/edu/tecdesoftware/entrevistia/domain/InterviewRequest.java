package mx.edu.tecdesoftware.entrevistia.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Turno de una entrevista simulada. La app manda el CV, la vacante
 * (opcional) y la conversación completa; el servidor no guarda historial.
 * Con messages vacío la IA abre la entrevista con su primera pregunta.
 */
public record InterviewRequest(
        @NotNull Integer resumeId,
        Integer vacancyId,
        @NotNull @Size(max = 14) List<@Valid AssistantMessage> messages) {
}
