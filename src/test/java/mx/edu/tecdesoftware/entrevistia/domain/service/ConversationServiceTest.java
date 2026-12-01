package mx.edu.tecdesoftware.entrevistia.domain.service;

import mx.edu.tecdesoftware.entrevistia.domain.Conversation;
import mx.edu.tecdesoftware.entrevistia.domain.StoredMessage;
import mx.edu.tecdesoftware.entrevistia.domain.repository.ConversationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas del historial con un repositorio en memoria (sin base de datos). */
class ConversationServiceTest {

    /** Repositorio falso: guarda todo en mapas. */
    static class FakeRepo implements ConversationRepository {
        final Map<Integer, Conversation> conversations = new HashMap<>();
        final Map<Integer, String> owners = new HashMap<>();
        final Map<Integer, List<StoredMessage>> messages = new HashMap<>();
        int nextId = 1;

        public List<Conversation> getAll(String uid, String type) {
            return conversations.values().stream()
                    .filter(c -> owners.get(c.id()).equals(uid) && c.type().equals(type)).toList();
        }
        public Optional<Conversation> get(String uid, int id) {
            return Optional.ofNullable(conversations.get(id)).filter(c -> owners.get(id).equals(uid));
        }
        public List<StoredMessage> getMessages(int id) { return messages.getOrDefault(id, List.of()); }
        public Conversation create(String uid, String type, String title, Integer resumeId, Integer vacancyId) {
            Conversation c = new Conversation(nextId++, type, title, resumeId, vacancyId, false, OffsetDateTime.now());
            conversations.put(c.id(), c); owners.put(c.id(), uid);
            return c;
        }
        public void addMessage(int id, String role, String text, List<Integer> vacancyIds) {
            messages.computeIfAbsent(id, k -> new ArrayList<>())
                    .add(new StoredMessage(role, text, vacancyIds == null ? List.of() : vacancyIds, OffsetDateTime.now()));
        }
        public void touch(int id, boolean finished) {
            Conversation c = conversations.get(id);
            conversations.put(id, new Conversation(c.id(), c.type(), c.title(), c.resumeId(), c.vacancyId(),
                    c.finished() || finished, OffsetDateTime.now()));
        }
        public void delete(int id) { conversations.remove(id); messages.remove(id); }
    }

    private final FakeRepo repo = new FakeRepo();
    private final ConversationService service = new ConversationService(repo);

    @Test
    void firstTurnCreatesConversationAndNextTurnsReuseIt() {
        int id = service.saveTurn("ana", "ASSISTANT", null, "¿Qué vacante paga más?", null, null,
                "¿Qué vacante paga más?", "La de DevOps.", List.of(4), false);
        int again = service.saveTurn("ana", "ASSISTANT", id, "ignorado", null, null,
                "¿Y remota?", "Community Manager.", List.of(18), false);

        assertEquals(id, again);
        assertEquals(1, service.getAll("ana", "ASSISTANT").size());
        List<StoredMessage> msgs = service.get("ana", id).messages();
        assertEquals(List.of("user", "assistant", "user", "assistant"), msgs.stream().map(StoredMessage::role).toList());
        assertEquals(List.of(4), msgs.get(1).vacancyIds());
    }

    @Test
    void interviewOpeningHasNoUserMessageAndFinishIsKept() {
        int id = service.saveTurn("ana", "INTERVIEW", null, "Entrevista general", 1, null,
                null, "Primera pregunta", null, false);
        service.saveTurn("ana", "INTERVIEW", id, "x", 1, null, "Mi respuesta", "Retroalimentación", null, true);

        assertEquals(3, service.get("ana", id).messages().size());
        assertTrue(service.get("ana", id).conversation().finished());
    }

    @Test
    void anotherUserCannotReadOrWriteMyConversation() {
        int id = service.saveTurn("ana", "ASSISTANT", null, "Hola", null, null, "Hola", "Hola", List.of(), false);

        assertThrows(ResponseStatusException.class, () -> service.get("luis", id));
        assertThrows(ResponseStatusException.class, () ->
                service.saveTurn("luis", "ASSISTANT", id, "x", null, null, "x", "x", List.of(), false));
        assertFalse(service.delete("luis", id));
        assertTrue(service.delete("ana", id));
    }

    @Test
    void unknownTypeIsRejected() {
        assertThrows(ResponseStatusException.class, () -> service.getAll("ana", "OTHER"));
    }
}
