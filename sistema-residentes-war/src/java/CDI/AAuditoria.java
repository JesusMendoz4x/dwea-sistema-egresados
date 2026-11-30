package CDI;

import java.io.Serializable;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import logneg.MAuditoria;
import modelo.Auditoria;
import modelo.Usuario;

/** Controlador de consulta y filtrado del historial de auditoría (HU 19). */
@Named("aAuditoria")
@ViewScoped
public class AAuditoria implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String RUTA = "/vistas/administracion/auditoria.xhtml";

    @EJB
    private MAuditoria servicio;

    private List<Auditoria> registros = Collections.emptyList();
    private List<Usuario> usuarios = Collections.emptyList();
    private Auditoria seleccionado;

    private String filtroUsuarioId = "";
    private String filtroCategoria = "";
    private Date fechaDesde;
    private Date fechaHasta;
    private String filtroTexto = "";

    private void error(Exception ex) {
        Logger.getLogger(getClass().getName()).log(Level.WARNING, "No se pudo consultar el historial de auditoría", ex);
        Throwable causa = ex;
        while (causa.getCause() != null) {
            causa = causa.getCause();
        }
        String mensaje = causa instanceof IllegalArgumentException
                ? causa.getMessage()
                : "No se pudo cargar el historial de auditoría. Revisa la conexión a la base de datos.";
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, mensaje, null));
    }

    @PostConstruct
    public void cargar() {
        if (!AccesoVista.permitir(RUTA, true)) {
            return;
        }
        try {
            registros = servicio.consultarRecientes();
            usuarios = servicio.consultarUsuarios();
        } catch (Exception ex) {
            error(ex);
        }
    }

    public void aplicarFiltros() {
        if (!AccesoVista.permitir(RUTA, true)) {
            return;
        }
        if (fechaDesde != null && fechaHasta != null && fechaDesde.after(fechaHasta)) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN,
                            "La fecha «Desde» no puede ser posterior a la fecha «Hasta».", null));
        }
    }

    public void limpiarFiltros() {
        if (!AccesoVista.permitir(RUTA, true)) {
            return;
        }
        filtroUsuarioId = "";
        filtroCategoria = "";
        fechaDesde = null;
        fechaHasta = null;
        filtroTexto = "";
    }

    public void verDetalle(Auditoria registro) {
        if (!AccesoVista.permitir(RUTA, true)) {
            return;
        }
        seleccionado = registro;
    }

    public List<Auditoria> getRegistrosFiltrados() {
        if (fechaDesde != null && fechaHasta != null && fechaDesde.after(fechaHasta)) {
            return Collections.emptyList();
        }
        return MAuditoria.filtrar(registros, usuarioIdNumerico(), filtroCategoria,
                fechaDesde, fechaHasta, filtroTexto);
    }

    private Integer usuarioIdNumerico() {
        if (filtroUsuarioId == null || filtroUsuarioId.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(filtroUsuarioId.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public String estiloCategoria(String categoria) {
        if (MAuditoria.CATEGORIA_VALIDACION.equals(categoria)) {
            return "auditoria-badge auditoria-badge-validacion";
        }
        if (MAuditoria.CATEGORIA_PUBLICACION.equals(categoria)) {
            return "auditoria-badge auditoria-badge-publicacion";
        }
        if (MAuditoria.CATEGORIA_CAMBIO_ROL.equals(categoria)) {
            return "auditoria-badge auditoria-badge-rol";
        }
        if (MAuditoria.CATEGORIA_EMPRESA.equals(categoria)) {
            return "auditoria-badge auditoria-badge-empresa";
        }
        return "auditoria-badge auditoria-badge-usuario";
    }

    public String resumenDetalle(String detalle) {
        if (detalle == null) {
            return "";
        }
        String limpio = detalle.trim();
        return limpio.length() <= 110 ? limpio : limpio.substring(0, 107) + "…";
    }

    public List<String> getCategorias() {
        return MAuditoria.CATEGORIAS;
    }

    public TimeZone getZonaHoraria() {
        return TimeZone.getTimeZone(MAuditoria.ZONA);
    }

    public List<Auditoria> getRegistros() {
        return registros;
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public Auditoria getSeleccionado() {
        return seleccionado;
    }

    public String getFiltroUsuarioId() {
        return filtroUsuarioId;
    }

    public void setFiltroUsuarioId(String filtroUsuarioId) {
        this.filtroUsuarioId = filtroUsuarioId == null ? "" : filtroUsuarioId.trim();
    }

    public String getFiltroCategoria() {
        return filtroCategoria;
    }

    public void setFiltroCategoria(String filtroCategoria) {
        this.filtroCategoria = filtroCategoria == null ? "" : filtroCategoria.trim();
    }

    public Date getFechaDesde() {
        return fechaDesde;
    }

    public void setFechaDesde(Date fechaDesde) {
        this.fechaDesde = fechaDesde;
    }

    public Date getFechaHasta() {
        return fechaHasta;
    }

    public void setFechaHasta(Date fechaHasta) {
        this.fechaHasta = fechaHasta;
    }

    public String getFiltroTexto() {
        return filtroTexto;
    }

    public void setFiltroTexto(String filtroTexto) {
        this.filtroTexto = filtroTexto == null ? "" : filtroTexto;
    }
}
