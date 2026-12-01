package mx.edu.tecdesoftware.entrevistia.domain.repository;

import mx.edu.tecdesoftware.entrevistia.domain.Conversation;
import mx.edu.tecdesoftware.entrevistia.domain.StoredMessage;

import java.util.List;
import java.util.Optional;

/**
 * Contrato del dominio para el historial de chats. Igual que con los CVs,
 * todas las búsquedas reciben el uid del dueño: nadie ve los chats de otro.
 */
public interface ConversationRepository {

    List<Conversation> getAll(String uid, String type);

    Optional<Conversation> get(String uid, int conversationId);

    List<StoredMessage> getMessages(int conversationId);

    Conversation create(String uid, String type, String title, Integer resumeId, Integer vacancyId);

    void addMessage(int conversationId, String role, String text, List<Integer> vacancyIds);

    /** Marca la fecha de actualización y, si aplica, que ya terminó. */
    void touch(int conversationId, boolean finished);

    void delete(int conversationId);
}
