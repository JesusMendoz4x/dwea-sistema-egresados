package CDI;
import logneg.MEgresado;
import logneg.MValidacionEgresado;
import modelo.*;
import java.util.*;
import java.io.Serializable;
import javax.annotation.PostConstruct;
import javax.ejb.*;
import javax.faces.view.ViewScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;
@Named("aEgresado")
@ViewScoped
public class AEgresado implements Serializable {
    private static final long serialVersionUID = 1L;
    @EJB private MEgresado servicio;
    @EJB private MValidacionEgresado validacion;
    private Egresado actual = new Egresado();
    private List<Egresado> registros = Collections.emptyList();
    private List<Egresado> pendientesRegistro = Collections.emptyList();
    private List<Egresado> pendientesPerfil = Collections.emptyList();
    private Integer idUsuario;
    private String estado;
    private List<Usuario> opcionesUsuario = Collections.emptyList();
    private Integer idRechazo;
    private Egresado perfilDetalle;
    private boolean rechazoPerfil;
    private String comentarioRevision;
    private void error(Exception ex) {
        java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.WARNING, "Operación fallida", ex);
        Throwable causa = ex;
        while (causa.getCause() != null) causa = causa.getCause();
        String mensaje = causa instanceof IllegalArgumentException ? causa.getMessage() : "No se pudo completar la operación. Revisa los datos y la conexión a la base de datos.";
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, mensaje, null));
    }
    private void aviso(String texto) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(texto));
    }
    @PostConstruct public void cargar() {
        if (!AccesoVista.permitir("/vistas/egresados/gestionEgresados.xhtml", true)) return;

        try { registros = servicio.consultar();
            opcionesUsuario = servicio.consultarUsuario();
            pendientesRegistro = validacion.pendientesRegistro();
            pendientesPerfil = validacion.pendientesPerfil();
        } catch (Exception ex) { error(ex); }
    }
    public void nuevo() {
        if (!AccesoVista.permitir("/vistas/egresados/gestionEgresados.xhtml", true)) return;
  actual = new Egresado();
        idUsuario = null;
        estado = null;
    }
    public void editar(Egresado dato) {
        if (!AccesoVista.permitir("/vistas/egresados/gestionEgresados.xhtml", true)) return;
  actual = new Egresado();
        actual.setIdEgresado(dato.getIdEgresado());
        actual.setCarrera(dato.getCarrera());
        actual.setAñoEgreso(dato.getAñoEgreso());
        actual.setIdUsuario(dato.getIdUsuario());

        idUsuario = dato.getIdUsuario() == null ? null : dato.getIdUsuario().getIdUsuario();
        estado = dato.getIdUsuario() == null ? null : dato.getIdUsuario().getEstado();
    }
    public void guardar() {
        if (!AccesoVista.permitir("/vistas/egresados/gestionEgresados.xhtml", true)) return;

        try {
            if (actual.getIdEgresado() == null) {
                throw new IllegalArgumentException("Selecciona un egresado de la tabla para editarlo. Los nuevos egresados se registran en Administración → Usuarios y roles.");
            }
            servicio.actualizar(actual, estado);
            nuevo();
            cargar();
            aviso("Registro guardado.");
        } catch (Exception ex) { error(ex); }
    }
    public void aprobarRegistro(Egresado dato) {
        if (!AccesoVista.permitir("/vistas/egresados/gestionEgresados.xhtml", true)) return;
        try {
            validacion.aprobarRegistro(dato.getIdEgresado());
            cargar();
            aviso("Registro aprobado. El egresado ya puede iniciar sesión.");
        } catch (Exception ex) { error(ex); }
    }
    public void prepararRechazoRegistro(Egresado dato) {
        if (!AccesoVista.permitir("/vistas/egresados/gestionEgresados.xhtml", true)) return;
        idRechazo = dato.getIdEgresado();
        rechazoPerfil = false;
        comentarioRevision = null;
    }
    public void aprobarPerfil(Egresado dato) {
        if (!AccesoVista.permitir("/vistas/egresados/gestionEgresados.xhtml", true)) return;
        try {
            validacion.aprobarPerfil(dato.getIdEgresado());
            cargar();
            aviso("Perfil profesional aprobado.");
        } catch (Exception ex) { error(ex); }
    }
    public void verPerfil(Egresado dato) {
        if (!AccesoVista.permitir("/vistas/egresados/gestionEgresados.xhtml", true)) return;
        try {
            perfilDetalle = dato == null ? null : validacion.detalle(dato.getIdEgresado());
            if (perfilDetalle == null) {
                throw new IllegalArgumentException("No se pudo cargar el detalle de este perfil.");
            }
        } catch (Exception ex) {
            perfilDetalle = null;
            error(ex);
        }
    }
    public void prepararRechazoPerfil(Egresado dato) {
        if (!AccesoVista.permitir("/vistas/egresados/gestionEgresados.xhtml", true)) return;
        idRechazo = dato.getIdEgresado();
        rechazoPerfil = true;
        comentarioRevision = null;
    }
    public void confirmarRechazo() {
        if (!AccesoVista.permitir("/vistas/egresados/gestionEgresados.xhtml", true)) return;
        try {
            if (idRechazo == null) {
                throw new IllegalArgumentException("Selecciona la solicitud que deseas rechazar.");
            }
            if (rechazoPerfil) {
                validacion.rechazarPerfil(idRechazo, comentarioRevision);
            } else {
                validacion.rechazarRegistro(idRechazo, comentarioRevision);
            }
            idRechazo = null;
            comentarioRevision = null;
            cargar();
            aviso(rechazoPerfil ? "Perfil profesional rechazado." : "Registro rechazado.");
        } catch (Exception ex) { error(ex); }
    }
    public Egresado getActual() { return actual; }
    public List<Egresado> getRegistros() { return registros; }
    public List<Egresado> getPendientesRegistro() { return pendientesRegistro; }
    public List<Egresado> getPendientesPerfil() { return pendientesPerfil; }
    public Egresado getPerfilDetalle() { return perfilDetalle; }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer value) { idUsuario = value; }
    public String getEstado() { return estado; }
    public void setEstado(String value) { estado = value; }
    public List<Usuario> getOpcionesUsuario() { return opcionesUsuario; }
    public Integer getIdRechazo() { return idRechazo; }
    public void setIdRechazo(Integer value) { idRechazo = value; }
    public boolean isRechazoPerfil() { return rechazoPerfil; }
    public void setRechazoPerfil(boolean value) { rechazoPerfil = value; }
    public String getComentarioRevision() { return comentarioRevision; }
    public void setComentarioRevision(String value) { comentarioRevision = value; }
    public void eliminar(Egresado dato) {
        if (!AccesoVista.permitir("/vistas/egresados/gestionEgresados.xhtml", true)) return;

        try { servicio.eliminar(dato.getIdEgresado()); nuevo(); cargar();
            aviso("Registro eliminado.");
        } catch (Exception ex) { error(ex); }
    }
}
