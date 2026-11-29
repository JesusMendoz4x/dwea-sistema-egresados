package modelo;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

/** Una visualización por egresado, vacante y día. */
@Entity
@Table(name = "visualizacionVacante", uniqueConstraints = @UniqueConstraint(columnNames = {"idVacante", "idUsuario", "fecha"}))
public class VisualizacionVacante implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVisualizacion;
    private Integer idVacante;
    private Integer idUsuario;
    @Temporal(TemporalType.DATE)
    private Date fecha;
    public VisualizacionVacante() { }
}
