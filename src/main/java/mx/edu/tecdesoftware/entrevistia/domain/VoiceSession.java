package mx.edu.tecdesoftware.entrevistia.domain;

/**
 * Lo que necesita la app para abrir la llamada de voz directo con Gemini:
 * un token temporal de un solo uso y el modelo que quedó fijado en él.
 */
public record VoiceSession(String token, String model, String voice) {
}
