package mx.edu.tecdesoftware.entrevistia.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Lo que se dijo en una llamada de voz, para guardarlo en el historial.
 * type: ASSISTANT (llamada con el asistente) o INTERVIEW (entrevista con un CV).
 */
public record VoiceTranscript(
        @NotEmpty @Size(max = 200) List<@Valid AssistantMessage> turns,
        @Pattern(regexp = "ASSISTANT|INTERVIEW") String type,
        Integer resumeId,
        Integer vacancyId) {
}
