package mx.edu.tecdesoftware.entrevistia.persistence.crud;

import mx.edu.tecdesoftware.entrevistia.persistence.entity.Conversacion;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface ConversacionCrudRepository extends CrudRepository<Conversacion, Integer> {

    List<Conversacion> findByFirebaseUidAndTipoOrderByActualizadoEnDesc(String firebaseUid, String tipo);

    // Busca por id Y dueño: así nadie puede leer el chat de otro usuario
    Optional<Conversacion> findByIdConversacionAndFirebaseUid(Integer idConversacion, String firebaseUid);
}
