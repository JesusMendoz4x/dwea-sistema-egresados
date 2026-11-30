package modelo;

import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.Size;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 * Perfil académico y profesional del egresado (HU4/HU5).
 *
 * @author jesusmn
 */
@Entity
@Table(name = "Egresado")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Egresado.findAll", query = "SELECT e FROM Egresado e"),
    @NamedQuery(name = "Egresado.findByIdEgresado", query = "SELECT e FROM Egresado e WHERE e.idEgresado = :idEgresado"),
    @NamedQuery(name = "Egresado.findByCarrera", query = "SELECT e FROM Egresado e WHERE e.carrera = :carrera"),
    @NamedQuery(name = "Egresado.findByA\u00f1oEgreso", query = "SELECT e FROM Egresado e WHERE e.a\u00f1oEgreso = :a\u00f1oEgreso")})
public class Egresado implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idEgresado")
    private Integer idEgresado;
    @Size(max = 255)
    @Column(name = "carrera")
    private String carrera;
    @Column(name = "a\u00f1oEgreso")
    private Integer añoEgreso;
    @Size(max = 30)
    @Column(name = "telefono", length = 30)
    private String telefono;
    @Size(max = 120)
    @Column(name = "ciudad", length = 120)
    private String ciudad;
    @Size(max = 1000)
    @Column(name = "resumen", length = 1000)
    private String resumen;
    @Size(max = 20)
    @Column(name = "estadoValidacion", length = 20)
    private String estadoValidacion;
    @Size(max = 1000)
    @Column(name = "comentarioValidacion", length = 1000)
    private String comentarioValidacion;
    @Column(name = "fechaEnvioValidacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaEnvioValidacion;
    @Column(name = "fechaValidacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaValidacion;
    @JoinColumn(name = "idUsuario", referencedColumnName = "idUsuario")
    @ManyToOne(optional = false)
    private Usuario idUsuario;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idEgresado", orphanRemoval = true)
    private Collection<FormacionAcademica> formacionAcademicaCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idEgresado", orphanRemoval = true)
    private Collection<ExperienciaLaboral> experienciaLaboralCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idEgresado", orphanRemoval = true)
    private Collection<Habilidad> habilidadCollection;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idEgresado", orphanRemoval = true)
    private Collection<EnlacePortafolio> enlacePortafolioCollection;

    public Egresado() {
    }

    public Egresado(Integer idEgresado) {
        this.idEgresado = idEgresado;
    }

    public Integer getIdEgresado() {
        return idEgresado;
    }

    public void setIdEgresado(Integer idEgresado) {
        this.idEgresado = idEgresado;
    }

    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    public Integer getAñoEgreso() {
        return añoEgreso;
    }

    public void setAñoEgreso(Integer añoEgreso) {
        this.añoEgreso = añoEgreso;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getResumen() {
        return resumen;
    }

    public void setResumen(String resumen) {
        this.resumen = resumen;
    }

    public String getEstadoValidacion() {
        return estadoValidacion;
    }

    public void setEstadoValidacion(String estadoValidacion) {
        this.estadoValidacion = estadoValidacion;
    }

    public String getComentarioValidacion() {
        return comentarioValidacion;
    }

    public void setComentarioValidacion(String comentarioValidacion) {
        this.comentarioValidacion = comentarioValidacion;
    }

    public Date getFechaEnvioValidacion() {
        return fechaEnvioValidacion;
    }

    public void setFechaEnvioValidacion(Date fechaEnvioValidacion) {
        this.fechaEnvioValidacion = fechaEnvioValidacion;
    }

    public Date getFechaValidacion() {
        return fechaValidacion;
    }

    public void setFechaValidacion(Date fechaValidacion) {
        this.fechaValidacion = fechaValidacion;
    }

    public Usuario getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Usuario idUsuario) {
        this.idUsuario = idUsuario;
    }

    @XmlTransient
    public Collection<FormacionAcademica> getFormacionAcademicaCollection() {
        return formacionAcademicaCollection;
    }

    public void setFormacionAcademicaCollection(Collection<FormacionAcademica> formacionAcademicaCollection) {
        this.formacionAcademicaCollection = formacionAcademicaCollection;
    }

    @XmlTransient
    public Collection<ExperienciaLaboral> getExperienciaLaboralCollection() {
        return experienciaLaboralCollection;
    }

    public void setExperienciaLaboralCollection(Collection<ExperienciaLaboral> experienciaLaboralCollection) {
        this.experienciaLaboralCollection = experienciaLaboralCollection;
    }

    @XmlTransient
    public Collection<Habilidad> getHabilidadCollection() {
        return habilidadCollection;
    }

    public void setHabilidadCollection(Collection<Habilidad> habilidadCollection) {
        this.habilidadCollection = habilidadCollection;
    }

    @XmlTransient
    public Collection<EnlacePortafolio> getEnlacePortafolioCollection() {
        return enlacePortafolioCollection;
    }

    public void setEnlacePortafolioCollection(Collection<EnlacePortafolio> enlacePortafolioCollection) {
        this.enlacePortafolioCollection = enlacePortafolioCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idEgresado != null ? idEgresado.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Egresado)) {
            return false;
        }
        Egresado other = (Egresado) object;
        if ((this.idEgresado == null && other.idEgresado != null) || (this.idEgresado != null && !this.idEgresado.equals(other.idEgresado))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.Egresado[ idEgresado=" + idEgresado + " ]";
    }
}
