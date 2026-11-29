package CDI;

import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import logneg.MPreferenciaNotificacion;
import modelo.PreferenciaNotificacion;
import modelo.Usuario;

/** Controlador de configuración de preferencias de notificación del egresado (HU 14). */
@Named("aPreferenciasNotificacion")
@ViewScoped
public class APreferenciasNotificacion implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(APreferenciasNotificacion.class.getName());

    @Inject private AAcceso acceso;
    @Inject private APortalComunicacion portalComunicacion;
    @EJB private MPreferenciaNotificacion servicio;

    private boolean avisos = true;
    private boolean vacantes = true;
    private boolean eventos = true;
    private boolean mensajes = true;

    private Usuario usuarioActual() {
        Usuario u = acceso == null ? null : acceso.getUsuario();
        return u != null && "Egresado".equals(u.getRol()) ? u : null;
    }

    @PostConstruct
    public void cargar() {
        Usuario u = usuarioActual();
        if (u == null) return;
        try {
            PreferenciaNotificacion pref = servicio.consultarParaUsuario(u.getIdUsuario());
            avisos = pref.isAvisos();
            vacantes = pref.isVacantes();
            eventos = pref.isEventos();
            mensajes = pref.isMensajes();
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudieron cargar las preferencias de notificación", ex);
        }
    }

    public void guardar() {
        Usuario u = usuarioActual();
        FacesContext contexto = FacesContext.getCurrentInstance();
        if (u == null) return;
        try {
            servicio.guardar(u.getIdUsuario(), avisos, vacantes, eventos, mensajes);
            if (portalComunicacion != null) {
                portalComunicacion.refrescar();
            }
            if (contexto != null) {
                contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                        "Tus preferencias de notificación se guardaron correctamente.", null));
            }
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Error al guardar preferencias de notificación", ex);
            Throwable causa = ex;
            while (causa.getCause() != null) causa = causa.getCause();
            String msg = causa instanceof IllegalArgumentException ? causa.getMessage()
                    : "No se pudieron guardar tus preferencias. Verifica que la tabla PreferenciaNotificacion esté creada.";
            if (contexto != null) {
                contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null));
            }
        }
    }

    public boolean isAvisos() { return avisos; }
    public void setAvisos(boolean value) { avisos = value; }
    public boolean isVacantes() { return vacantes; }
    public void setVacantes(boolean value) { vacantes = value; }
    public boolean isEventos() { return eventos; }
    public void setEventos(boolean value) { eventos = value; }
    public boolean isMensajes() { return mensajes; }
    public void setMensajes(boolean value) { mensajes = value; }
}
