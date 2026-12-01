package mx.edu.tecdesoftware.entrevistia.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * La app manda la conversación completa; la IA no tiene memoria entre turnos.
 * Se limita a 20 mensajes para controlar el consumo de la IA.
 * conversationId: null en el primer mensaje; después, el que regresó el servidor
 * (así cada turno se guarda en la misma conversación del historial).
 */
public record AssistantRequest(
        @NotEmpty @Size(max = 20) List<@Valid AssistantMessage> messages,
        Integer conversationId) {
}
