package modelo;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/** Comentario de un usuario sobre un evento institucional (HU 10). */
@Entity
@Table(name = "ComentarioEvento")
public class ComentarioEvento implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idComentarioEvento")
    private Integer idComentarioEvento;

    @NotNull
    @JoinColumn(name = "idEvento", referencedColumnName = "idEvento", nullable = false)
    @ManyToOne(optional = false)
    private Evento idEvento;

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

    public ComentarioEvento() {
    }

    public Integer getIdComentarioEvento() { return idComentarioEvento; }
    public void setIdComentarioEvento(Integer idComentarioEvento) { this.idComentarioEvento = idComentarioEvento; }
    public Evento getIdEvento() { return idEvento; }
    public void setIdEvento(Evento idEvento) { this.idEvento = idEvento; }
    public Usuario getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Usuario idUsuario) { this.idUsuario = idUsuario; }
    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    @Override
    public int hashCode() { return idComentarioEvento == null ? 0 : idComentarioEvento.hashCode(); }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ComentarioEvento)) return false;
        ComentarioEvento other = (ComentarioEvento) obj;
        return this.idComentarioEvento != null && this.idComentarioEvento.equals(other.idComentarioEvento);
    }
}
