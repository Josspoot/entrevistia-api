package mx.edu.tecdesoftware.entrevistia.domain;

import java.time.OffsetDateTime;
import java.util.List;

/** Un mensaje guardado de una conversación. role: "user" o "assistant". */
public record StoredMessage(String role, String text, List<Integer> vacancyIds,
                            OffsetDateTime createdAt) {
}
