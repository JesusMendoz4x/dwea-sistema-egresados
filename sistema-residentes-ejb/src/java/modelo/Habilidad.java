package modelo;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;

/** Habilidad declarada por el egresado en su perfil profesional (HU4). */
@Entity
@Table(name = "Habilidad")
@XmlRootElement
public class Habilidad implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idHabilidad")
    private Integer idHabilidad;
    @Size(max = 120)
    @Column(name = "nombre", length = 120)
    private String nombre;
    @Size(max = 30)
    @Column(name = "nivel", length = 30)
    private String nivel;
    @JoinColumn(name = "idEgresado", referencedColumnName = "idEgresado", nullable = false)
    @ManyToOne(optional = false)
    private Egresado idEgresado;

    public Habilidad() {
    }

    public Integer getIdHabilidad() {
        return idHabilidad;
    }

    public void setIdHabilidad(Integer idHabilidad) {
        this.idHabilidad = idHabilidad;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    public Egresado getIdEgresado() {
        return idEgresado;
    }

    public void setIdEgresado(Egresado idEgresado) {
        this.idEgresado = idEgresado;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idHabilidad != null ? idHabilidad.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Habilidad)) {
            return false;
        }
        Habilidad other = (Habilidad) object;
        return !((this.idHabilidad == null && other.idHabilidad != null)
                || (this.idHabilidad != null && !this.idHabilidad.equals(other.idHabilidad)));
    }

    @Override
    public String toString() {
        return "modelo.Habilidad[ idHabilidad=" + idHabilidad + " ]";
    }
}
