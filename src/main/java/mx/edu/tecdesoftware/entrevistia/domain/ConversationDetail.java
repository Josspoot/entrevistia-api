package mx.edu.tecdesoftware.entrevistia.domain;

import java.util.List;

/** Una conversación con todos sus mensajes, en orden. */
public record ConversationDetail(Conversation conversation, List<StoredMessage> messages) {
}
