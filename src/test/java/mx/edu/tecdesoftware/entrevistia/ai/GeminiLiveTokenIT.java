package mx.edu.tecdesoftware.entrevistia.ai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba real contra Google: solo corre si existe GEMINI_API_KEY en el
 * ambiente (no corre en CI ni sin llave).
 */
@EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
class GeminiLiveTokenIT {

    @Test
    void createsSingleUseLiveToken() {
        var client = new GeminiClient(System.getenv("GEMINI_API_KEY"),
                "gemini-flash-lite-latest", "gemini-flash-latest");
        String token = client.createLiveToken(Map.of(
                "model", "models/gemini-3.8-live",
                "generationConfig", Map.of("responseModalities", List.of("AUDIO")),
                "systemInstruction", Map.of("parts", List.of(Map.of("text", "Prueba")))));
        assertTrue(token.startsWith("auth_tokens/"), "el token debe venir de auth_tokens");
    }
}
