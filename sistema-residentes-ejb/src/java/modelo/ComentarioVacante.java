package modelo;

import java.util.Date;
import javax.persistence.*;

@Entity
@Table(name = "ComentarioVacante")
public class ComentarioVacante implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idComentario;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "idVacante")
    private Vacante vacante;
    @ManyToOne(optional = false)
    @JoinColumn(name = "idUsuario")
    private Usuario autor;
    @Column(nullable = false, length = 500)
    private String contenido;
    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date fecha;

    protected ComentarioVacante() {
    }

    public ComentarioVacante(Vacante vacante, Usuario autor, String contenido) {
        this.vacante = vacante;
        this.autor = autor;
        this.contenido = contenido;
        this.fecha = new Date();
    }

    public Integer getIdVacante() { return vacante.getIdVacante(); }
    public String getNombreAutor() { return autor.getNombre(); }
    public String getContenido() { return contenido; }
    public Date getFecha() { return fecha; }
}
