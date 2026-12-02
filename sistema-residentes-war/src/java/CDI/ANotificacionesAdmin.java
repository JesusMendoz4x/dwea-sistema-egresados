package CDI;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import javax.faces.application.FacesMessage;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Named;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import logneg.MMensaje;
import logneg.MNotificacion;
import modelo.Notificacion;
import java.util.stream.Collectors;
import logneg.MValidacionEgresado;
import modelo.Egresado;
import modelo.Mensaje;
import modelo.Usuario;

@Named("aNotificacionesAdmin")
@ViewScoped
public class ANotificacionesAdmin implements Serializable {
    private static final long serialVersionUID = 1L;

    @EJB private MValidacionEgresado validacion;
    @EJB private MMensaje mensajeria;

    private List<Egresado> registrosPendientes = Collections.emptyList();
    private List<Egresado> perfilesPendientes = Collections.emptyList();
    private List<Mensaje> mensajesNoLeidos = Collections.emptyList();
    private long cantidadMensajesNoLeidos;
    @EJB private MNotificacion notificaciones;
    private List<Notificacion> interacciones = Collections.emptyList();

    private Set<String> solicitudesAnteriores;
    private int ultimoMensaje;

    @PostConstruct
    public void cargar() {
        Usuario usuario = usuarioActual();
        if (usuario == null || !puedeVerCampana(usuario)) {
            return;
        }
        try {
            mensajesNoLeidos = mensajeria.consultarNoLeidosRecibidos(usuario.getIdUsuario());
            cantidadMensajesNoLeidos = mensajeria.contarNoLeidosRecibidos(usuario.getIdUsuario());
            if ("Administrador".equals(usuario.getRol())) {
                registrosPendientes = validacion.pendientesRegistro();
                perfilesPendientes = validacion.pendientesPerfil();
                interacciones = notificaciones.consultarInteraccionesAdmin(usuario.getIdUsuario());
            } else {
                registrosPendientes = Collections.emptyList();
                perfilesPendientes = Collections.emptyList();
                interacciones = Collections.emptyList();
            }
            Set<String> solicitudes = new HashSet<>();
            for (Notificacion nota : getInteracciones()) {
                solicitudes.add("interaccion:" + nota.getIdNotificacion());
            }
            for (Egresado registro : registrosPendientes) {
                solicitudes.add("registro:" + registro.getIdEgresado());
            }
            for (Egresado perfil : perfilesPendientes) {
                solicitudes.add("perfil:" + perfil.getIdEgresado() + ":" + perfil.getFechaEnvioValidacion());
            }
            int mensajeMayor = ultimoMensaje;
            for (Mensaje mensaje : mensajesNoLeidos) {
                mensajeMayor = Math.max(mensajeMayor, mensaje.getIdMensaje());
            }
            if (solicitudesAnteriores != null && (!solicitudesAnteriores.containsAll(solicitudes)
                    || mensajeMayor > ultimoMensaje)) {
                FacesContext.getCurrentInstance().addMessage("formNotif:campanaAdmin",
                        new FacesMessage("Tienes nuevas notificaciones"));
            }
            solicitudesAnteriores = solicitudes;
            ultimoMensaje = mensajeMayor;
        } catch (RuntimeException ex) {
            java.util.logging.Logger.getLogger(getClass().getName()).log(
                    java.util.logging.Level.WARNING, "No se pudieron cargar las notificaciones administrativas", ex);
        }
    }

    private Usuario usuarioActual() {
        return (Usuario) FacesContext.getCurrentInstance().getExternalContext()
                .getSessionMap().get("usuarioPanel");
    }

    public boolean isCampanaDisponible() {
        Usuario usuario = usuarioActual();
        return usuario != null && puedeVerCampana(usuario);
    }

    private static boolean puedeVerCampana(Usuario usuario) {
        return "Administrador".equals(usuario.getRol()) || "Vinculación".equals(usuario.getRol());
    }

    public boolean isAdministrador() {
        Usuario usuario = usuarioActual();
        return usuario != null && "Administrador".equals(usuario.getRol());
    }

    public List<Egresado> getRegistrosPendientes() { return registrosPendientes; }
    public List<Egresado> getPerfilesPendientes() { return perfilesPendientes; }
    public List<Mensaje> getMensajesNoLeidos() { return mensajesNoLeidos; }
    public long getCantidadMensajesNoLeidos() { return cantidadMensajesNoLeidos; }
    public List<Notificacion> getInteracciones() {
        // Una vista conservada por Payara puede preceder a este campo.
        return interacciones == null ? Collections.emptyList() : interacciones;
    }

    public void marcarInteraccionesLeidas() {
        Usuario usuario = usuarioActual();
        if (usuario == null || !"Administrador".equals(usuario.getRol())) return;
        notificaciones.marcarInteraccionesAdmin(usuario.getIdUsuario(), getInteracciones().stream()
                .map(Notificacion::getIdNotificacion).collect(Collectors.toList()));
        cargar();
    }

    public long getTotal() {
        return registrosPendientes.size() + perfilesPendientes.size() + cantidadMensajesNoLeidos + getInteracciones().size();
    }
    public String getZonaHoraria() {
        return java.util.TimeZone.getDefault().getID();
    }
}
