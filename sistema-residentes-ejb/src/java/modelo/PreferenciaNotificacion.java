package modelo;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

/** Preferencias de notificación por usuario egresado (HU 14). */
@Entity
@Table(name = "PreferenciaNotificacion",
        uniqueConstraints = @UniqueConstraint(columnNames = {"idUsuario"}))
public class PreferenciaNotificacion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idPreferencia")
    private Integer idPreferencia;

    @NotNull
    @OneToOne(optional = false)
    @JoinColumn(name = "idUsuario", referencedColumnName = "idUsuario", nullable = false, unique = true)
    private Usuario idUsuario;

    @Basic(optional = false)
    @Column(name = "avisos", nullable = false)
    private boolean avisos = true;

    @Basic(optional = false)
    @Column(name = "vacantes", nullable = false)
    private boolean vacantes = true;

    @Basic(optional = false)
    @Column(name = "eventos", nullable = false)
    private boolean eventos = true;

    @Basic(optional = false)
    @Column(name = "mensajes", nullable = false)
    private boolean mensajes = true;

    public PreferenciaNotificacion() {
    }

    public Integer getIdPreferencia() {
        return idPreferencia;
    }

    public void setIdPreferencia(Integer idPreferencia) {
        this.idPreferencia = idPreferencia;
    }

    public Usuario getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Usuario idUsuario) {
        this.idUsuario = idUsuario;
    }

    public boolean isAvisos() {
        return avisos;
    }

    public void setAvisos(boolean avisos) {
        this.avisos = avisos;
    }

    public boolean isVacantes() {
        return vacantes;
    }

    public void setVacantes(boolean vacantes) {
        this.vacantes = vacantes;
    }

    public boolean isEventos() {
        return eventos;
    }

    public void setEventos(boolean eventos) {
        this.eventos = eventos;
    }

    public boolean isMensajes() {
        return mensajes;
    }

    public void setMensajes(boolean mensajes) {
        this.mensajes = mensajes;
    }

    @Override
    public int hashCode() {
        return idPreferencia == null ? 0 : idPreferencia.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof PreferenciaNotificacion)) {
            return false;
        }
        PreferenciaNotificacion other = (PreferenciaNotificacion) obj;
        return this.idPreferencia != null && this.idPreferencia.equals(other.idPreferencia);
    }
}
