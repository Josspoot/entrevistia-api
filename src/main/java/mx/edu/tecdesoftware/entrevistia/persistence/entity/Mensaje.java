package mx.edu.tecdesoftware.entrevistia.persistence.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

/** Tabla mensajes: un mensaje de una conversación. */
@Entity
@Table(name = "mensajes")
public class Mensaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mensaje")
    private Integer idMensaje;

    @Column(name = "id_conversacion")
    private Integer idConversacion;

    private String rol;

    private String texto;

    @Column(name = "ids_vacantes")
    private String idsVacantes; // "3,5,8" o null

    @Column(name = "creado_en", insertable = false, updatable = false)
    private OffsetDateTime creadoEn;

    public Integer getIdMensaje() { return idMensaje; }
    public Integer getIdConversacion() { return idConversacion; }
    public void setIdConversacion(Integer idConversacion) { this.idConversacion = idConversacion; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public String getIdsVacantes() { return idsVacantes; }
    public void setIdsVacantes(String idsVacantes) { this.idsVacantes = idsVacantes; }
    public OffsetDateTime getCreadoEn() { return creadoEn; }
}
