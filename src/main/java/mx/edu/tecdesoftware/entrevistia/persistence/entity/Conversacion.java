package mx.edu.tecdesoftware.entrevistia.persistence.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

/** Tabla conversaciones: un chat con el asistente o una entrevista de práctica. */
@Entity
@Table(name = "conversaciones")
public class Conversacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_conversacion")
    private Integer idConversacion;

    @Column(name = "firebase_uid")
    private String firebaseUid;

    private String tipo;

    private String titulo;

    @Column(name = "id_cv")
    private Integer idCv;

    @Column(name = "id_vacante")
    private Integer idVacante;

    private Boolean terminada;

    @Column(name = "creado_en", insertable = false, updatable = false)
    private OffsetDateTime creadoEn;

    @Column(name = "actualizado_en")
    private OffsetDateTime actualizadoEn;

    public Integer getIdConversacion() { return idConversacion; }
    public void setIdConversacion(Integer idConversacion) { this.idConversacion = idConversacion; }
    public String getFirebaseUid() { return firebaseUid; }
    public void setFirebaseUid(String firebaseUid) { this.firebaseUid = firebaseUid; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Integer getIdCv() { return idCv; }
    public void setIdCv(Integer idCv) { this.idCv = idCv; }
    public Integer getIdVacante() { return idVacante; }
    public void setIdVacante(Integer idVacante) { this.idVacante = idVacante; }
    public Boolean getTerminada() { return terminada; }
    public void setTerminada(Boolean terminada) { this.terminada = terminada; }
    public OffsetDateTime getCreadoEn() { return creadoEn; }
    public OffsetDateTime getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(OffsetDateTime actualizadoEn) { this.actualizadoEn = actualizadoEn; }
}
