package mx.edu.tecdesoftware.entrevistia.persistence.crud;

import mx.edu.tecdesoftware.entrevistia.persistence.entity.Mensaje;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface MensajeCrudRepository extends CrudRepository<Mensaje, Integer> {

    List<Mensaje> findByIdConversacionOrderByIdMensajeAsc(Integer idConversacion);
}
