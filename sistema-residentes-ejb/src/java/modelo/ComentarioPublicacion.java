package modelo;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/** Comentario de un usuario sobre una publicación institucional (HU 10). */
@Entity
@Table(name = "ComentarioPublicacion")
public class ComentarioPublicacion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idComentario")
    private Integer idComentario;

    @NotNull
    @JoinColumn(name = "idNotificacion", referencedColumnName = "idNotificacion", nullable = false)
    @ManyToOne(optional = false)
    private Notificacion idNotificacion;

    @NotNull
    @JoinColumn(name = "idUsuario", referencedColumnName = "idUsuario", nullable = false)
    @ManyToOne(optional = false)
    private Usuario idUsuario;

    @NotNull
    @Size(min = 1, max = 500)
    @Column(name = "contenido", length = 500, nullable = false)
    private String contenido;

    @Column(name = "fecha")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fecha;

    public ComentarioPublicacion() {
    }

    public Integer getIdComentario() {
        return idComentario;
    }

    public void setIdComentario(Integer idComentario) {
        this.idComentario = idComentario;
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

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    @Override
    public int hashCode() {
        return idComentario == null ? 0 : idComentario.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ComentarioPublicacion)) {
            return false;
        }
        ComentarioPublicacion other = (ComentarioPublicacion) obj;
        return this.idComentario != null && this.idComentario.equals(other.idComentario);
    }
}
