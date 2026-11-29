package CDI;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import logneg.MEvento;
import logneg.MNotificacion;
import modelo.Evento;
import modelo.Notificacion;
import modelo.Usuario;

@Named("aPortalComunicacion")
@RequestScoped
public class APortalComunicacion {
    @Inject
    private AAcceso acceso;
    @EJB
    private MNotificacion notificaciones;
    @EJB
    private MEvento eventos;
    private List<Notificacion> avisos;
    private List<Notificacion> publicaciones;
    private List<Evento> proximosEventos;
    private Set<Integer> idsLeidos;
    private Set<Integer> idsLeidosVista;
    private boolean marcadosEnPeticion;
    private boolean errorAvisos;
    private boolean errorPublicaciones;
    private boolean errorEventos;

    public List<Notificacion> getAvisos() {
        if (avisos == null) {
            Usuario usuario = acceso.getUsuario();
            avisos = Collections.emptyList();
            if (usuario != null && "Egresado".equals(usuario.getRol())) {
                try {
                    avisos = notificaciones.consultarParaEgresado(usuario.getIdUsuario());
                } catch (RuntimeException ex) {
                    errorAvisos = true;
                    Logger.getLogger(getClass().getName()).log(Level.WARNING, "Error al consultar avisos del egresado", ex);
                }
            }
        }
        return avisos;
    }

    public List<Notificacion> getPublicaciones() {
        if (publicaciones == null) {
            Usuario usuario = acceso.getUsuario();
            publicaciones = Collections.emptyList();
            if (usuario != null && "Egresado".equals(usuario.getRol())) {
                try {
                    publicaciones = notificaciones.consultarPublicacionesEgresado(usuario.getIdUsuario());
                } catch (RuntimeException ex) {
                    errorPublicaciones = true;
                    Logger.getLogger(getClass().getName()).log(Level.WARNING, "Error al consultar noticias y logros institucionales", ex);
                }
            }
        }
        return publicaciones;
    }

    public List<Evento> getProximosEventos() {
        if (proximosEventos == null) {
            try {
                proximosEventos = eventos.consultarProximos();
            } catch (RuntimeException ex) {
                errorEventos = true;
                proximosEventos = Collections.emptyList();
                Logger.getLogger(getClass().getName()).log(Level.WARNING, "Error al consultar próximos eventos", ex);
            }
        }
        return proximosEventos;
    }

    public List<Notificacion> getAvisosRecientes() {
        List<Notificacion> lista = getAvisos();
        return lista.subList(0, Math.min(5, lista.size()));
    }

    private Set<Integer> getIdsLeidos() {
        if (idsLeidos == null) {
            Usuario usuario = acceso.getUsuario();
            idsLeidos = Collections.emptySet();
            if (usuario != null && "Egresado".equals(usuario.getRol())) {
                try {
                    idsLeidos = notificaciones.consultarAvisosLeidos(usuario.getIdUsuario());
                } catch (RuntimeException ex) {
                    Logger.getLogger(getClass().getName()).log(Level.WARNING, "Error al consultar lectura de avisos", ex);
                }
            }
        }
        return idsLeidos;
    }

    public int getCantidadAvisosNoLeidos() {
        if (marcadosEnPeticion || errorAvisos) {
            return 0;
        }
        return MNotificacion.contarNoLeidos(getAvisos(), getIdsLeidos());
    }

    public boolean isTieneAvisosNoLeidos() {
        return getCantidadAvisosNoLeidos() > 0;
    }

    public String getTextoBadgeAvisos() {
        return MNotificacion.textoDistintivo(getCantidadAvisosNoLeidos());
    }

    public String getAriaLabelNotificaciones() {
        int pendientes = getCantidadAvisosNoLeidos();
        if (pendientes <= 0) {
            return "Avisos";
        }
        return pendientes == 1 ? "Avisos (1 sin leer)" : "Avisos (" + pendientes + " sin leer)";
    }

    public boolean isAvisoNoLeido(Notificacion aviso) {
        if (aviso == null || aviso.getIdNotificacion() == null) {
            return false;
        }
        Set<Integer> referencia = idsLeidosVista != null ? idsLeidosVista : getIdsLeidos();
        return !referencia.contains(aviso.getIdNotificacion());
    }

    public void marcarAvisosLeidos() {
        Usuario usuario = acceso.getUsuario();
        if (usuario == null || !"Egresado".equals(usuario.getRol())) {
            return;
        }
        try {
            notificaciones.marcarAvisosLeidos(usuario.getIdUsuario());
            marcadosEnPeticion = true;
        } catch (RuntimeException ex) {
            Logger.getLogger(getClass().getName()).log(Level.WARNING, "No se pudieron marcar los avisos como leídos", ex);
        }
    }

    public void marcarAvisosComoLeidosAlEntrar() {
        FacesContext contexto = FacesContext.getCurrentInstance();
        if (contexto != null && contexto.isPostback()) {
            return;
        }
        idsLeidosVista = new HashSet<>(getIdsLeidos());
        if (MNotificacion.contarNoLeidos(getAvisos(), idsLeidosVista) > 0) {
            marcarAvisosLeidos();
        }
    }

    public String etiquetaTipo(Notificacion aviso) {
        if (aviso == null || aviso.getTipo() == null || aviso.getTipo().trim().isEmpty()) {
            return MNotificacion.TIPO_AVISO;
        }
        return aviso.getTipo();
    }

    public String etiquetaAlcance(Notificacion aviso) {
        if (aviso == null || aviso.getAlcance() == null || MNotificacion.ALCANCE_INDIVIDUAL.equals(aviso.getAlcance())) {
            return "Personal";
        }
        if (MNotificacion.ALCANCE_CARRERA.equals(aviso.getAlcance())) {
            return aviso.getCarrera() == null || aviso.getCarrera().trim().isEmpty() ? "Tu carrera" : aviso.getCarrera();
        }
        return "General";
    }

    public boolean isErrorAvisos() {
        return errorAvisos;
    }

    public boolean isErrorPublicaciones() {
        return errorPublicaciones;
    }

    public boolean isErrorEventos() {
        return errorEventos;
    }

    public java.util.TimeZone getZonaHoraria() {
        return java.util.TimeZone.getDefault();
    }
}
