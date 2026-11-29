package modelo;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/** Reacción de un usuario sobre un evento institucional (HU 10). */
@Entity
@Table(name = "ReaccionEvento",
        uniqueConstraints = @UniqueConstraint(columnNames = {"idEvento", "idUsuario"}))
public class ReaccionEvento implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idReaccionEvento")
    private Integer idReaccionEvento;

    @NotNull
    @JoinColumn(name = "idEvento", referencedColumnName = "idEvento", nullable = false)
    @ManyToOne(optional = false)
    private Evento idEvento;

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

    public ReaccionEvento() {
    }

    public Integer getIdReaccionEvento() { return idReaccionEvento; }
    public void setIdReaccionEvento(Integer idReaccionEvento) { this.idReaccionEvento = idReaccionEvento; }
    public Evento getIdEvento() { return idEvento; }
    public void setIdEvento(Evento idEvento) { this.idEvento = idEvento; }
    public Usuario getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Usuario idUsuario) { this.idUsuario = idUsuario; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    @Override
    public int hashCode() { return idReaccionEvento == null ? 0 : idReaccionEvento.hashCode(); }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ReaccionEvento)) return false;
        ReaccionEvento other = (ReaccionEvento) obj;
        return this.idReaccionEvento != null && this.idReaccionEvento.equals(other.idReaccionEvento);
    }
}
