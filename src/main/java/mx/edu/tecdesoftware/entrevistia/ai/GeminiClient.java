package mx.edu.tecdesoftware.entrevistia.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Cliente REST mínimo de la API de Gemini (generateContent).
 * La llave vive solo aquí, en el servidor: nunca viaja a la app.
 *
 * Si el modelo principal está saturado (Google responde 503 o no contesta),
 * se reintenta una vez con el modelo de respaldo.
 */
@Component
public class GeminiClient {

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta";

    private final RestClient restClient;
    private final String apiKey;
    private final List<String> models; // principal y respaldo

    public GeminiClient(@Value("${gemini.api-key:}") String apiKey,
                        @Value("${gemini.model:gemini-flash-lite-latest}") String model,
                        @Value("${gemini.fallback-model:gemini-flash-latest}") String fallback) {
        this.apiKey = apiKey;
        this.models = model.equals(fallback) ? List.of(model) : List.of(model, fallback);
        var timeouts = new SimpleClientHttpRequestFactory();
        timeouts.setConnectTimeout(Duration.ofSeconds(10));
        timeouts.setReadTimeout(Duration.ofSeconds(25)); // 2 intentos caben en el tiempo de la app
        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .requestFactory(timeouts)
                .build();
    }

    /**
     * Envía instrucciones de sistema + historial y devuelve el texto de la respuesta.
     * Con {@code responseSchema} Gemini responde JSON que cumple ese esquema.
     */
    public String generate(String systemInstruction, List<Content> history,
                           Map<String, Object> responseSchema) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El asistente no está configurado (falta gemini.api-key)");
        }

        var request = new Request(
                new Content("user", List.of(new Part(systemInstruction))),
                history,
                new GenerationConfig(0.4, "application/json", responseSchema));

        RestClientException lastError = null;
        for (String model : models) {
            try {
                Response response = restClient.post()
                        .uri("/models/{model}:generateContent", model)
                        .header("x-goog-api-key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(request)
                        .retrieve()
                        .body(Response.class);
                return firstText(response);
            } catch (HttpClientErrorException.TooManyRequests e) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "Se alcanzó el límite de uso de la IA. Intenta en un minuto.");
            } catch (HttpClientErrorException e) {
                // 400/401/403/404: error de la petición o de la llave; reintentar no sirve
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "La IA rechazó la petición. Revisa la configuración.", e);
            } catch (RestClientException e) {
                lastError = e; // 5xx o tiempo agotado: probar con el siguiente modelo
            }
        }
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "La IA no respondió. Intenta de nuevo.", lastError);
    }

    /**
     * Crea un token temporal de un solo uso para que la app se conecte
     * directo a la Live API (voz en tiempo real) sin conocer la llave.
     * [setup] fija modelo, voz e instrucciones: la app no los puede cambiar.
     * La sesión debe empezar en 1 minuto y el token vence en 30.
     */
    public String createLiveToken(Map<String, Object> setup) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "La voz no está configurada (falta gemini.api-key)");
        }
        Instant now = Instant.now();
        var body = Map.of(
                "uses", 1,
                "expireTime", now.plus(Duration.ofMinutes(30)).toString(),
                "newSessionExpireTime", now.plus(Duration.ofMinutes(1)).toString(),
                "bidiGenerateContentSetup", setup);
        try {
            TokenResponse token = restClient.post()
                    .uri("https://generativelanguage.googleapis.com/v1alpha/auth_tokens")
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(TokenResponse.class);
            if (token == null || token.name() == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo iniciar la llamada");
            }
            return token.name();
        } catch (HttpClientErrorException.TooManyRequests e) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Se alcanzó el límite de uso de la IA. Intenta en un minuto.");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo iniciar la llamada", e);
        }
    }

    record TokenResponse(String name) {}

    private String firstText(Response response) {
        if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "La IA no devolvió respuesta");
        }
        var content = response.candidates().getFirst().content();
        if (content == null || content.parts() == null || content.parts().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "La IA no devolvió respuesta");
        }
        return content.parts().getFirst().text();
    }

    // ── Formato JSON de la API de Gemini ──────────────────────
    // role: "user" (persona) o "model" (Gemini)
    public record Content(String role, List<Part> parts) {
        public static Content of(String role, String text) {
            return new Content(role, List.of(new Part(text)));
        }
    }

    public record Part(String text) {}

    record GenerationConfig(double temperature, String responseMimeType,
                            Map<String, Object> responseSchema) {}

    record Request(Content systemInstruction, List<Content> contents,
                   GenerationConfig generationConfig) {}

    record Response(List<Candidate> candidates) {}

    record Candidate(Content content) {}
}
