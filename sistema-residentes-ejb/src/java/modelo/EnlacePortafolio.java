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

/** Enlace a portafolio declarado por el egresado en su perfil profesional (HU4). */
@Entity
@Table(name = "EnlacePortafolio")
@XmlRootElement
public class EnlacePortafolio implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idEnlace")
    private Integer idEnlace;
    @Size(max = 120)
    @Column(name = "nombre", length = 120)
    private String nombre;
    @Size(max = 500)
    @Column(name = "url", length = 500)
    private String url;
    @JoinColumn(name = "idEgresado", referencedColumnName = "idEgresado", nullable = false)
    @ManyToOne(optional = false)
    private Egresado idEgresado;

    public EnlacePortafolio() {
    }

    public Integer getIdEnlace() {
        return idEnlace;
    }

    public void setIdEnlace(Integer idEnlace) {
        this.idEnlace = idEnlace;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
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
        hash += (idEnlace != null ? idEnlace.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof EnlacePortafolio)) {
            return false;
        }
        EnlacePortafolio other = (EnlacePortafolio) object;
        return !((this.idEnlace == null && other.idEnlace != null)
                || (this.idEnlace != null && !this.idEnlace.equals(other.idEnlace)));
    }

    @Override
    public String toString() {
        return "modelo.EnlacePortafolio[ idEnlace=" + idEnlace + " ]";
    }
}
