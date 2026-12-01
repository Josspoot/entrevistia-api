package mx.edu.tecdesoftware.entrevistia.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Turno de una entrevista simulada. La app manda el CV, la vacante
 * (opcional) y la conversación completa; el servidor no guarda historial.
 * Con messages vacío la IA abre la entrevista con su primera pregunta.
 * questions: cuántas preguntas tendrá (3 a 8; si no se manda, 5).
 */
public record InterviewRequest(
        @NotNull Integer resumeId,
        Integer vacancyId,
        @Min(3) @Max(8) Integer questions,
        // 8 preguntas + 8 respuestas como máximo
        @NotNull @Size(max = 16) List<@Valid AssistantMessage> messages,
        // null en el primer turno; después, el que regresó el servidor
        Integer conversationId) {
}
