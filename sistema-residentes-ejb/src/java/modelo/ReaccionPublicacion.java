package modelo;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/** Reacción de un usuario sobre una publicación institucional (HU 10). */
@Entity
@Table(name = "ReaccionPublicacion",
        uniqueConstraints = @UniqueConstraint(columnNames = {"idNotificacion", "idUsuario"}))
public class ReaccionPublicacion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idReaccion")
    private Integer idReaccion;

    @NotNull
    @JoinColumn(name = "idNotificacion", referencedColumnName = "idNotificacion", nullable = false)
    @ManyToOne(optional = false)
    private Notificacion idNotificacion;

    @NotNull
    @JoinColumn(name = "idUsuario", referencedColumnName = "idUsuario", nullable = false)
    @ManyToOne(optional = false)
    private Usuario idUsuario;

    @NotNull
    @Size(min = 1, max = 30)
    @Column(name = "tipo", length = 30, nullable = false)
    private String tipo;

    @Column(name = "fecha")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fecha;

    public ReaccionPublicacion() {
    }

    public Integer getIdReaccion() {
        return idReaccion;
    }

    public void setIdReaccion(Integer idReaccion) {
        this.idReaccion = idReaccion;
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    @Override
    public int hashCode() {
        return idReaccion == null ? 0 : idReaccion.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ReaccionPublicacion)) {
            return false;
        }
        ReaccionPublicacion other = (ReaccionPublicacion) obj;
        return this.idReaccion != null && this.idReaccion.equals(other.idReaccion);
    }
}
