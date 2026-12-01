package mx.edu.tecdesoftware.entrevistia.domain;

import java.time.OffsetDateTime;

/**
 * Una conversación guardada (para la lista del historial).
 * type: ASSISTANT (chat de vacantes) o INTERVIEW (entrevista de práctica).
 */
public record Conversation(Integer id, String type, String title, Integer resumeId,
                           Integer vacancyId, boolean finished, OffsetDateTime updatedAt) {
}
