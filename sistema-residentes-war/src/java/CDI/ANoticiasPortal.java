package CDI;

import java.io.Serializable;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import logneg.ContactoChat;
import logneg.MEvento;
import logneg.MInteraccionPublicacion;
import logneg.MMensaje;
import logneg.MNotificacion;
import modelo.ComentarioEvento;
import modelo.ComentarioPublicacion;
import modelo.Evento;
import modelo.Notificacion;
import modelo.ReaccionEvento;
import modelo.ReaccionPublicacion;
import modelo.Usuario;

/** Controlador del feed interactivo de avisos, noticias y búsqueda por relevancia (HU 10 y HU 11). */
@Named("aNoticiasPortal")
@ViewScoped
public class ANoticiasPortal implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(ANoticiasPortal.class.getName());

    @Inject private AAcceso acceso;
    @EJB private MNotificacion notificaciones;
    @EJB private MEvento eventosServicio;
    @EJB private MInteraccionPublicacion interacciones;
    @EJB private MMensaje mensajeria;

    private ContactoChat contactoVinculacion;

    private List<Notificacion> publicaciones = Collections.emptyList();
    private List<Evento> proximosEventos = Collections.emptyList();
    private Map<Integer, List<ReaccionPublicacion>> reaccionesPorPub = Collections.emptyMap();
    private Map<Integer, List<ComentarioPublicacion>> comentariosPorPub = Collections.emptyMap();
    private Map<Integer, String> borradores = new HashMap<>();
    private Map<Integer, List<ReaccionEvento>> reaccionesPorEvento = Collections.emptyMap();
    private Map<Integer, List<ComentarioEvento>> comentariosPorEvento = Collections.emptyMap();
    private Map<Integer, String> borradoresEvento = new HashMap<>();

    private String busqueda = "";
    private String filtroTipo = "";
    private boolean errorPublicaciones;
    private boolean errorEventos;

    private Usuario usuarioActual() {
        Usuario u = acceso == null ? null : acceso.getUsuario();
        if (u != null && "Egresado".equals(u.getRol())) {
            return u;
        }
        return null;
    }

    private void mostrarError(Exception ex, String respaldo) {
        LOGGER.log(Level.WARNING, respaldo, ex);
        Throwable causa = ex;
        while (causa.getCause() != null) causa = causa.getCause();
        String msg = causa instanceof IllegalArgumentException ? causa.getMessage() : respaldo;
        FacesContext contexto = FacesContext.getCurrentInstance();
        if (contexto != null) {
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null));
        }
    }

    @PostConstruct
    public void cargar() {
        try {
            if (mensajeria != null) {
                contactoVinculacion = mensajeria.obtenerContactoVinculacionPrincipal();
            }
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo cargar el contacto de Vinculación", ex);
        }
        recargarDatos();
    }

    public void actualizarEnVivo() {
        recargarDatos();
    }

    private void recargarDatos() {
        Usuario u = usuarioActual();
        errorPublicaciones = false;
        errorEventos = false;
        if (u != null) {
            try {
                publicaciones = notificaciones.consultarPublicacionesEgresado(u.getIdUsuario());
                cargarInteracciones();
            } catch (RuntimeException ex) {
                errorPublicaciones = true;
                publicaciones = Collections.emptyList();
                reaccionesPorPub = Collections.emptyMap();
                comentariosPorPub = Collections.emptyMap();
                LOGGER.log(Level.WARNING, "Error al consultar publicaciones institucionales", ex);
            }
        } else {
            publicaciones = Collections.emptyList();
            reaccionesPorPub = Collections.emptyMap();
            comentariosPorPub = Collections.emptyMap();
        }
        try {
            proximosEventos = eventosServicio.consultarProximos();
            cargarInteraccionesEventos();
        } catch (RuntimeException ex) {
            errorEventos = true;
            proximosEventos = Collections.emptyList();
            reaccionesPorEvento = Collections.emptyMap();
            comentariosPorEvento = Collections.emptyMap();
            LOGGER.log(Level.WARNING, "Error al consultar próximos eventos", ex);
        }
    }

    private void cargarInteraccionesEventos() {
        List<Integer> ids = new ArrayList<>();
        for (Evento e : proximosEventos) {
            if (e.getIdEvento() != null) {
                ids.add(e.getIdEvento());
            }
        }
        if (ids.isEmpty()) {
            reaccionesPorEvento = Collections.emptyMap();
            comentariosPorEvento = Collections.emptyMap();
            return;
        }
        try {
            reaccionesPorEvento = interacciones.consultarReaccionesPorEvento(ids);
            comentariosPorEvento = interacciones.consultarComentariosPorEvento(ids);
        } catch (RuntimeException ex) {
            reaccionesPorEvento = Collections.emptyMap();
            comentariosPorEvento = Collections.emptyMap();
            LOGGER.log(Level.WARNING, "No se pudieron cargar reacciones y comentarios de eventos", ex);
        }
    }

    private void cargarInteracciones() {
        List<Integer> ids = new ArrayList<>();
        for (Notificacion n : publicaciones) {
            if (n.getIdNotificacion() != null) {
                ids.add(n.getIdNotificacion());
            }
        }
        if (ids.isEmpty()) {
            reaccionesPorPub = Collections.emptyMap();
            comentariosPorPub = Collections.emptyMap();
            return;
        }
        try {
            reaccionesPorPub = interacciones.consultarReaccionesPorPublicacion(ids);
            comentariosPorPub = interacciones.consultarComentariosPorPublicacion(ids);
        } catch (RuntimeException ex) {
            reaccionesPorPub = Collections.emptyMap();
            comentariosPorPub = Collections.emptyMap();
            LOGGER.log(Level.WARNING, "No se pudieron cargar reacciones y comentarios", ex);
        }
    }

    public void alternarReaccion(Integer idNotificacion, String tipo) {
        Usuario u = usuarioActual();
        if (u == null) return;
        try {
            interacciones.alternarReaccion(idNotificacion, u.getIdUsuario(), tipo);
            cargarInteracciones();
        } catch (Exception ex) {
            mostrarError(ex, "No se pudo registrar tu reacción. Intenta de nuevo.");
        }
    }

    public void comentar(Integer idNotificacion) {
        Usuario u = usuarioActual();
        if (u == null) return;
        String texto = borradores.get(idNotificacion);
        try {
            interacciones.comentar(idNotificacion, u.getIdUsuario(), texto);
            borradores.remove(idNotificacion);
            cargarInteracciones();
        } catch (Exception ex) {
            mostrarError(ex, "No se pudo publicar tu comentario. Intenta de nuevo.");
        }
    }

    public void eliminarComentario(Integer idComentario) {
        Usuario u = usuarioActual();
        if (u == null) return;
        try {
            interacciones.eliminarComentario(idComentario, u.getIdUsuario());
            cargarInteracciones();
        } catch (Exception ex) {
            mostrarError(ex, "No se pudo eliminar el comentario.");
        }
    }

    public void alternarReaccionEvento(Integer idEvento, String tipo) {
        Usuario u = usuarioActual();
        if (u == null) return;
        try {
            interacciones.alternarReaccionEvento(idEvento, u.getIdUsuario(), tipo);
            cargarInteraccionesEventos();
        } catch (Exception ex) {
            mostrarError(ex, "No se pudo registrar tu reacción en el evento. Intenta de nuevo.");
        }
    }

    public void comentarEvento(Integer idEvento) {
        Usuario u = usuarioActual();
        if (u == null) return;
        String texto = borradoresEvento.get(idEvento);
        try {
            interacciones.comentarEvento(idEvento, u.getIdUsuario(), texto);
            borradoresEvento.remove(idEvento);
            cargarInteraccionesEventos();
        } catch (Exception ex) {
            mostrarError(ex, "No se pudo publicar tu comentario en el evento. Intenta de nuevo.");
        }
    }

    public void eliminarComentarioEvento(Integer idComentarioEvento) {
        Usuario u = usuarioActual();
        if (u == null) return;
        try {
            interacciones.eliminarComentarioEvento(idComentarioEvento, u.getIdUsuario());
            cargarInteraccionesEventos();
        } catch (Exception ex) {
            mostrarError(ex, "No se pudo eliminar el comentario.");
        }
    }

    public long contarReaccionesEvento(Integer idEvento, String tipo) {
        List<ReaccionEvento> lista = reaccionesPorEvento.get(idEvento);
        if (lista == null || lista.isEmpty()) return 0;
        long total = 0;
        for (ReaccionEvento r : lista) {
            if (tipo.equals(r.getTipo())) total++;
        }
        return total;
    }

    public boolean tieneReaccionEvento(Integer idEvento, String tipo) {
        Usuario u = usuarioActual();
        if (u == null) return false;
        List<ReaccionEvento> lista = reaccionesPorEvento.get(idEvento);
        if (lista == null || lista.isEmpty()) return false;
        for (ReaccionEvento r : lista) {
            if (r.getIdUsuario() != null
                    && u.getIdUsuario().equals(r.getIdUsuario().getIdUsuario())
                    && tipo.equals(r.getTipo())) {
                return true;
            }
        }
        return false;
    }

    public List<ComentarioEvento> comentariosDeEvento(Integer idEvento) {
        List<ComentarioEvento> lista = comentariosPorEvento.get(idEvento);
        return lista == null ? Collections.<ComentarioEvento>emptyList() : lista;
    }

    public int contarComentariosEvento(Integer idEvento) {
        return comentariosDeEvento(idEvento).size();
    }

    public boolean esComentarioEventoPropio(ComentarioEvento c) {
        Usuario u = usuarioActual();
        return u != null && c != null && c.getIdUsuario() != null
                && u.getIdUsuario().equals(c.getIdUsuario().getIdUsuario());
    }

    public Map<Integer, String> getBorradoresEvento() { return borradoresEvento; }

    public void seleccionarTipo(String tipo) {
        this.filtroTipo = tipo == null ? "" : tipo;
    }

    public void limpiarBusqueda() {
        this.busqueda = "";
        this.filtroTipo = "";
    }

    public void aplicarBusqueda() {
        // El valor de busqueda ya se actualiza en el modelo y getPublicacionesFiltradas recalcula.
    }

    public List<Notificacion> getPublicacionesFiltradas() {
        return MInteraccionPublicacion.buscarPorRelevancia(publicaciones, busqueda, filtroTipo);
    }

    public List<Evento> getEventosFiltrados() {
        return MInteraccionPublicacion.buscarEventosPorRelevancia(proximosEventos, busqueda);
    }

    public long contarReacciones(Integer idNotificacion, String tipo) {
        List<ReaccionPublicacion> lista = reaccionesPorPub.get(idNotificacion);
        if (lista == null || lista.isEmpty()) return 0;
        long total = 0;
        for (ReaccionPublicacion r : lista) {
            if (tipo.equals(r.getTipo())) total++;
        }
        return total;
    }

    public boolean tieneReaccion(Integer idNotificacion, String tipo) {
        Usuario u = usuarioActual();
        if (u == null) return false;
        List<ReaccionPublicacion> lista = reaccionesPorPub.get(idNotificacion);
        if (lista == null || lista.isEmpty()) return false;
        for (ReaccionPublicacion r : lista) {
            if (r.getIdUsuario() != null
                    && u.getIdUsuario().equals(r.getIdUsuario().getIdUsuario())
                    && tipo.equals(r.getTipo())) {
                return true;
            }
        }
        return false;
    }

    public List<ComentarioPublicacion> comentariosDe(Integer idNotificacion) {
        List<ComentarioPublicacion> lista = comentariosPorPub.get(idNotificacion);
        return lista == null ? Collections.<ComentarioPublicacion>emptyList() : lista;
    }

    public int contarComentarios(Integer idNotificacion) {
        return comentariosDe(idNotificacion).size();
    }

    public boolean esComentarioPropio(ComentarioPublicacion c) {
        Usuario u = usuarioActual();
        return u != null && c != null && c.getIdUsuario() != null
                && u.getIdUsuario().equals(c.getIdUsuario().getIdUsuario());
    }

    public String etiquetaTipo(Notificacion pub) {
        return pub == null || pub.getTipo() == null || pub.getTipo().trim().isEmpty() ? "Aviso" : pub.getTipo();
    }

    public String etiquetaAlcance(Notificacion pub) {
        if (pub == null || pub.getAlcance() == null || MNotificacion.ALCANCE_INDIVIDUAL.equals(pub.getAlcance())) {
            return "Personal";
        }
        if (MNotificacion.ALCANCE_CARRERA.equals(pub.getAlcance())) {
            return pub.getCarrera() == null || pub.getCarrera().trim().isEmpty() ? "Tu carrera" : pub.getCarrera();
        }
        return "General";
    }

    public boolean isHayFiltroActivo() {
        return (busqueda != null && !busqueda.trim().isEmpty())
                || (filtroTipo != null && !filtroTipo.trim().isEmpty());
    }

    public List<String> getTiposDisponibles() {
        return java.util.Arrays.asList(MNotificacion.TIPO_NOTICIA, MNotificacion.TIPO_LOGRO);
    }
    public Map<Integer, String> getBorradores() { return borradores; }
    public String getBusqueda() { return busqueda; }
    public void setBusqueda(String value) { busqueda = value == null ? "" : value; }
    public String getFiltroTipo() { return filtroTipo; }
    public void setFiltroTipo(String value) { filtroTipo = value == null ? "" : value; }
    public boolean isErrorPublicaciones() { return errorPublicaciones; }
    public boolean isErrorEventos() { return errorEventos; }
    public TimeZone getZonaHoraria() { return TimeZone.getDefault(); }

    public String getAutorInstitucional() {
        return contactoVinculacion != null
                ? contactoVinculacion.getNombre() + " (Vinculación)"
                : "Área de Vinculación";
    }

    public Integer getIdContactoVinculacion() {
        return contactoVinculacion == null ? null : contactoVinculacion.getIdUsuario();
    }

    public String contextoPublicacion(Notificacion pub) {
        String titulo = pub != null && pub.getTitulo() != null ? pub.getTitulo().trim() : "esta publicación";
        return "Hola, tengo una consulta sobre la publicación «" + titulo + "»: ";
    }

    public String contextoEvento(Evento evento) {
        String titulo = evento != null && evento.getTitulo() != null ? evento.getTitulo().trim() : "este evento";
        return "Hola, tengo una consulta sobre el evento «" + titulo + "»: ";
    }
}
