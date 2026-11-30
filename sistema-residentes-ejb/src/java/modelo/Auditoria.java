package modelo;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.Size;

/** Registro trazable de acciones críticas del sistema (HU 19). */
@Entity
@Table(name = "Auditoria")
public class Auditoria implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "idAuditoria")
    private Integer idAuditoria;

    @JoinColumn(name = "idUsuario", referencedColumnName = "idUsuario", nullable = true)
    @ManyToOne(optional = true)
    private Usuario idUsuario;

    @Size(max = 255)
    @Column(name = "nombreUsuario", nullable = false, length = 255)
    private String nombreUsuario;

    @Size(max = 50)
    @Column(name = "rolUsuario", nullable = false, length = 50)
    private String rolUsuario;

    @Size(max = 40)
    @Column(name = "categoria", nullable = false, length = 40)
    private String categoria;

    @Size(max = 120)
    @Column(name = "accion", nullable = false, length = 120)
    private String accion;

    @Size(max = 60)
    @Column(name = "entidad", nullable = false, length = 60)
    private String entidad;

    @Column(name = "idEntidad", nullable = true)
    private Integer idEntidad;

    @Size(max = 1000)
    @Column(name = "detalle", nullable = false, length = 1000)
    private String detalle;

    @Column(name = "fecha", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date fecha;

    public Auditoria() {
    }

    public Integer getIdAuditoria() {
        return idAuditoria;
    }

    public void setIdAuditoria(Integer idAuditoria) {
        this.idAuditoria = idAuditoria;
    }

    public Usuario getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Usuario idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getRolUsuario() {
        return rolUsuario;
    }

    public void setRolUsuario(String rolUsuario) {
        this.rolUsuario = rolUsuario;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getEntidad() {
        return entidad;
    }

    public void setEntidad(String entidad) {
        this.entidad = entidad;
    }

    public Integer getIdEntidad() {
        return idEntidad;
    }

    public void setIdEntidad(Integer idEntidad) {
        this.idEntidad = idEntidad;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idAuditoria != null ? idAuditoria.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Auditoria)) {
            return false;
        }
        Auditoria other = (Auditoria) object;
        return !((this.idAuditoria == null && other.idAuditoria != null)
                || (this.idAuditoria != null && !this.idAuditoria.equals(other.idAuditoria)));
    }

    @Override
    public String toString() {
        return "modelo.Auditoria[ idAuditoria=" + idAuditoria + " ]";
    }
}
