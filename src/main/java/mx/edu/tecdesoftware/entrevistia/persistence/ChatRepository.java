package mx.edu.tecdesoftware.entrevistia.persistence;

import mx.edu.tecdesoftware.entrevistia.domain.Conversation;
import mx.edu.tecdesoftware.entrevistia.domain.StoredMessage;
import mx.edu.tecdesoftware.entrevistia.domain.repository.ConversationRepository;
import mx.edu.tecdesoftware.entrevistia.persistence.crud.ConversacionCrudRepository;
import mx.edu.tecdesoftware.entrevistia.persistence.crud.MensajeCrudRepository;
import mx.edu.tecdesoftware.entrevistia.persistence.entity.Conversacion;
import mx.edu.tecdesoftware.entrevistia.persistence.entity.Mensaje;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación con PostgreSQL de ConversationRepository.
 * En la base el tipo se guarda en español (ASISTENTE / ENTREVISTA) y en la
 * API en inglés (ASSISTANT / INTERVIEW), igual que vacantes / vacancies.
 */
@Repository
public class ChatRepository implements ConversationRepository {

    private static final Map<String, String> TO_DB = Map.of("ASSISTANT", "ASISTENTE", "INTERVIEW", "ENTREVISTA");
    private static final Map<String, String> TO_API = Map.of("ASISTENTE", "ASSISTANT", "ENTREVISTA", "INTERVIEW");

    private final ConversacionCrudRepository conversacionCrud;
    private final MensajeCrudRepository mensajeCrud;

    public ChatRepository(ConversacionCrudRepository conversacionCrud, MensajeCrudRepository mensajeCrud) {
        this.conversacionCrud = conversacionCrud;
        this.mensajeCrud = mensajeCrud;
    }

    @Override
    public List<Conversation> getAll(String uid, String type) {
        return conversacionCrud.findByFirebaseUidAndTipoOrderByActualizadoEnDesc(uid, TO_DB.get(type))
                .stream().map(this::toConversation).toList();
    }

    @Override
    public Optional<Conversation> get(String uid, int conversationId) {
        return conversacionCrud.findByIdConversacionAndFirebaseUid(conversationId, uid).map(this::toConversation);
    }

    @Override
    public List<StoredMessage> getMessages(int conversationId) {
        return mensajeCrud.findByIdConversacionOrderByIdMensajeAsc(conversationId).stream()
                .map(m -> new StoredMessage(m.getRol(), m.getTexto(), parseIds(m.getIdsVacantes()), m.getCreadoEn()))
                .toList();
    }

    @Override
    public Conversation create(String uid, String type, String title, Integer resumeId, Integer vacancyId) {
        Conversacion c = new Conversacion();
        c.setFirebaseUid(uid);
        c.setTipo(TO_DB.get(type));
        c.setTitulo(title.length() > 120 ? title.substring(0, 117) + "..." : title);
        c.setIdCv(resumeId);
        c.setIdVacante(vacancyId);
        c.setTerminada(false);
        c.setActualizadoEn(OffsetDateTime.now());
        return toConversation(conversacionCrud.save(c));
    }

    @Override
    public void addMessage(int conversationId, String role, String text, List<Integer> vacancyIds) {
        Mensaje m = new Mensaje();
        m.setIdConversacion(conversationId);
        m.setRol(role);
        m.setTexto(text);
        m.setIdsVacantes(vacancyIds == null || vacancyIds.isEmpty() ? null
                : vacancyIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        mensajeCrud.save(m);
    }

    @Override
    public void touch(int conversationId, boolean finished) {
        conversacionCrud.findById(conversationId).ifPresent(c -> {
            c.setActualizadoEn(OffsetDateTime.now());
            if (finished) c.setTerminada(true);
            conversacionCrud.save(c);
        });
    }

    @Override
    public void delete(int conversationId) {
        conversacionCrud.deleteById(conversationId); // los mensajes se borran en cascada
    }

    private Conversation toConversation(Conversacion c) {
        return new Conversation(c.getIdConversacion(), TO_API.get(c.getTipo()), c.getTitulo(),
                c.getIdCv(), c.getIdVacante(), Boolean.TRUE.equals(c.getTerminada()), c.getActualizadoEn());
    }

    private List<Integer> parseIds(String ids) {
        if (ids == null || ids.isBlank()) return List.of();
        return Arrays.stream(ids.split(",")).map(String::trim).map(Integer::valueOf).toList();
    }
}
