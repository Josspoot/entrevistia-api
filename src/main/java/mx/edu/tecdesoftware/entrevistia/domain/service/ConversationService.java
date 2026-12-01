package mx.edu.tecdesoftware.entrevistia.domain.service;

import mx.edu.tecdesoftware.entrevistia.domain.Conversation;
import mx.edu.tecdesoftware.entrevistia.domain.ConversationDetail;
import mx.edu.tecdesoftware.entrevistia.domain.repository.ConversationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

/**
 * Historial de chats. La IA sigue recibiendo la conversación completa desde
 * la app; este servicio solo guarda cada turno para poder verlo después.
 */
@Service
public class ConversationService {

    private static final Set<String> TYPES = Set.of("ASSISTANT", "INTERVIEW");

    private final ConversationRepository repository;

    public ConversationService(ConversationRepository repository) {
        this.repository = repository;
    }

    public List<Conversation> getAll(String uid, String type) {
        if (!TYPES.contains(type)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "type debe ser ASSISTANT o INTERVIEW");
        }
        return repository.getAll(uid, type);
    }

    public ConversationDetail get(String uid, int id) {
        Conversation c = repository.get(uid, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversación no encontrada"));
        return new ConversationDetail(c, repository.getMessages(id));
    }

    public boolean delete(String uid, int id) {
        if (repository.get(uid, id).isEmpty()) return false;
        repository.delete(id);
        return true;
    }

    /** Guarda de una vez todos los turnos de una llamada de voz terminada. */
    @Transactional
    public int saveTranscript(String uid, String type, String title, Integer resumeId,
                              Integer vacancyId,
                              List<mx.edu.tecdesoftware.entrevistia.domain.AssistantMessage> turns) {
        int id = repository.create(uid, type, title, resumeId, vacancyId).id();
        for (var t : turns) {
            repository.addMessage(id, t.role(), t.text(), null);
        }
        repository.touch(id, true);
        return id;
    }

    /**
     * Guarda un turno: el mensaje del usuario (si hay) y la respuesta de la IA.
     * Si conversationId es null crea la conversación con [title].
     * Regresa el id de la conversación para que la app lo mande en el siguiente turno.
     */
    @Transactional
    public int saveTurn(String uid, String type, Integer conversationId, String title,
                        Integer resumeId, Integer vacancyId, String userText,
                        String reply, List<Integer> vacancyIds, boolean finished) {
        int id = conversationId == null
                ? repository.create(uid, type, title, resumeId, vacancyId).id()
                : repository.get(uid, conversationId)
                        .filter(c -> c.type().equals(type))
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Conversación no encontrada"))
                        .id();
        if (userText != null) repository.addMessage(id, "user", userText, null);
        repository.addMessage(id, "assistant", reply, vacancyIds);
        repository.touch(id, finished);
        return id;
    }
}
