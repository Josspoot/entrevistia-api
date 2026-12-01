package mx.edu.tecdesoftware.entrevistia.domain;

/**
 * Lo que dice el entrevistador. finished = true cuando ya dio la
 * retroalimentación final y la entrevista terminó.
 */
public record InterviewReply(String reply, boolean finished, Integer conversationId) {
}
