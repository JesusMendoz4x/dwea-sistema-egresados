package modelo;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

/** Registro de lectura de un aviso por egresado. */
@Entity
@Table(name = "NotificacionLeida",
        uniqueConstraints = @UniqueConstraint(columnNames = {"idNotificacion", "idUsuario"}))
public class NotificacionLeida implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idNotificacionLeida")
    private Long idNotificacionLeida;

    @JoinColumn(name = "idNotificacion", referencedColumnName = "idNotificacion", nullable = false)
    @ManyToOne(optional = false)
    private Notificacion idNotificacion;

    @JoinColumn(name = "idUsuario", referencedColumnName = "idUsuario", nullable = false)
    @ManyToOne(optional = false)
    private Usuario idUsuario;

    @Basic(optional = false)
    @Column(name = "fechaLectura", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaLectura;

    public NotificacionLeida() {
    }

    public Long getIdNotificacionLeida() {
        return idNotificacionLeida;
    }

    public void setIdNotificacionLeida(Long idNotificacionLeida) {
        this.idNotificacionLeida = idNotificacionLeida;
    }

    public Notificacion getIdNotificacion() {
        return idNotificacion;
    }

    public void setIdNotificacion(Notificacion idNotificacion) {
        this.idNotificacion = idNotificacion;
    }

    public Usuario getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Usuario idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Date getFechaLectura() {
        return fechaLectura;
    }

    public void setFechaLectura(Date fechaLectura) {
        this.fechaLectura = fechaLectura;
    }

    @Override
    public int hashCode() {
        return idNotificacionLeida != null ? idNotificacionLeida.hashCode() : 0;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof NotificacionLeida)) {
            return false;
        }
        NotificacionLeida other = (NotificacionLeida) object;
        if ((this.idNotificacionLeida == null && other.idNotificacionLeida != null)
                || (this.idNotificacionLeida != null && !this.idNotificacionLeida.equals(other.idNotificacionLeida))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.NotificacionLeida[ idNotificacionLeida=" + idNotificacionLeida + " ]";
    }
}
