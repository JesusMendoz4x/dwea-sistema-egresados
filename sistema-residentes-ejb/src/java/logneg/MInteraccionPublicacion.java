package logneg;

import dao.*;
import java.text.Normalizer;
import java.util.*;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.*;

/**
 * Lógica de reacciones, comentarios (HU 10) y búsqueda por relevancia (HU 11)
 * en publicaciones.
 */
@Stateless
@LocalBean
public class MInteraccionPublicacion {

    public static final List<String> REACCIONES = Collections.unmodifiableList(
            Arrays.asList("Me gusta", "Me interesa", "Celebrar"));
    public static final int MAX_COMENTARIO = 500;

    @EJB
    private ReaccionPublicacionFacade daoReaccion;
    @EJB
    private ComentarioPublicacionFacade daoComentario;
    @EJB
    private ReaccionEventoFacade daoReaccionEvento;
    @EJB
    private ComentarioEventoFacade daoComentarioEvento;
    @EJB
    private NotificacionFacade daoNotificacion;
    @EJB
    private EventoFacade daoEvento;
    @EJB
    private UsuarioFacade daoUsuario;
    @EJB
    private EgresadoFacade daoEgresado;

    public static String validarTipoReaccion(String tipo) {
        String limpio = tipo == null ? "" : tipo.trim();
        if (!REACCIONES.contains(limpio)) {
            throw new IllegalArgumentException("Tipo de reacción no válido.");
        }
        return limpio;
    }

    public static String validarComentario(String contenido) {
        String limpio = contenido == null ? "" : contenido.trim();
        if (limpio.isEmpty() || limpio.length() > MAX_COMENTARIO) {
            throw new IllegalArgumentException("Escribe un comentario de entre 1 y " + MAX_COMENTARIO + " caracteres.");
        }
        return limpio;
    }

    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinAcentos.trim().toLowerCase(Locale.ROOT);
    }

    private static int puntuarCoincidencia(String tituloNorm, String cuerpoNorm, String extraNorm,
            String frase, String[] terminos) {
        String todo = tituloNorm + " " + cuerpoNorm + " " + extraNorm;
        for (String termino : terminos) {
            if (!todo.contains(termino)) {
                return 0;
            }
        }
        int puntaje = 0;
        if (tituloNorm.contains(frase)) {
            puntaje += 100;
        }
        if (cuerpoNorm.contains(frase)) {
            puntaje += 30;
        }
        for (String termino : terminos) {
            if (tituloNorm.contains(termino)) {
                puntaje += 25;
                if (tituloNorm.startsWith(termino)) {
                    puntaje += 10;
                }
            }
            if (cuerpoNorm.contains(termino)) {
                puntaje += 10;
            }
            if (extraNorm.contains(termino)) {
                puntaje += 5;
            }
        }
        return puntaje;
    }

    /**
     * Filtra publicaciones por tipo y ordena coincidencias por relevancia (HU
     * 11).
     */
    public static List<Notificacion> buscarPorRelevancia(List<Notificacion> origen,
            String consulta, String tipoFiltro) {
        if (origen == null || origen.isEmpty()) {
            return Collections.emptyList();
        }
        String tipo = tipoFiltro == null ? "" : tipoFiltro.trim();
        String frase = normalizar(consulta);
        String[] terminos = frase.isEmpty() ? new String[0] : frase.split("\\s+");

        List<Notificacion> filtradas = new ArrayList<>();
        final Map<Integer, Integer> puntajes = new HashMap<>();
        int indice = 0;
        final Map<Integer, Integer> ordenOriginal = new HashMap<>();

        for (Notificacion n : origen) {
            String nTipo = n.getTipo() == null || n.getTipo().trim().isEmpty() ? "Aviso" : n.getTipo().trim();
            if (!tipo.isEmpty() && !tipo.equals(nTipo)) {
                continue;
            }
            Integer clave = n.getIdNotificacion() != null ? n.getIdNotificacion() : -1 - indice;
            ordenOriginal.put(clave, indice++);
            if (terminos.length == 0) {
                filtradas.add(n);
            } else {
                int puntaje = puntuarCoincidencia(
                        normalizar(n.getTitulo()),
                        normalizar(n.getCuerpo()),
                        normalizar(nTipo + " " + (n.getCarrera() == null ? "" : n.getCarrera())),
                        frase, terminos);
                if (puntaje > 0) {
                    puntajes.put(clave, puntaje);
                    filtradas.add(n);
                }
            }
        }

        if (terminos.length > 0) {
            Collections.sort(filtradas, new Comparator<Notificacion>() {
                @Override
                public int compare(Notificacion a, Notificacion b) {
                    Integer ka = a.getIdNotificacion() != null ? a.getIdNotificacion() : 0;
                    Integer kb = b.getIdNotificacion() != null ? b.getIdNotificacion() : 0;
                    int cmp = Integer.compare(
                            puntajes.getOrDefault(kb, 0),
                            puntajes.getOrDefault(ka, 0));
                    if (cmp != 0) {
                        return cmp;
                    }
                    long fa = a.getFechaEmision() == null ? 0L : a.getFechaEmision().getTime();
                    long fb = b.getFechaEmision() == null ? 0L : b.getFechaEmision().getTime();
                    cmp = Long.compare(fb, fa);
                    if (cmp != 0) {
                        return cmp;
                    }
                    return Integer.compare(
                            ordenOriginal.getOrDefault(ka, 0),
                            ordenOriginal.getOrDefault(kb, 0));
                }
            });
        }
        return filtradas;
    }

    /**
     * Filtra eventos próximos por palabras clave ordenados por relevancia (HU
     * 11).
     */
    public static List<Evento> buscarEventosPorRelevancia(List<Evento> origen, String consulta) {
        if (origen == null || origen.isEmpty()) {
            return Collections.emptyList();
        }
        String frase = normalizar(consulta);
        if (frase.isEmpty()) {
            return new ArrayList<>(origen);
        }
        String[] terminos = frase.split("\\s+");
        List<Evento> filtrados = new ArrayList<>();
        final Map<Integer, Integer> puntajes = new HashMap<>();
        int indice = 0;
        for (Evento e : origen) {
            int puntaje = puntuarCoincidencia(
                    normalizar(e.getTitulo()),
                    normalizar(e.getDescripcion()),
                    normalizar((e.getTipo() == null ? "" : e.getTipo()) + " " + (e.getSede() == null ? "" : e.getSede())),
                    frase, terminos);
            if (puntaje > 0) {
                Integer clave = e.getIdEvento() != null ? e.getIdEvento() : -1 - indice;
                puntajes.put(clave, puntaje);
                filtrados.add(e);
            }
            indice++;
        }
        Collections.sort(filtrados, new Comparator<Evento>() {
            @Override
            public int compare(Evento a, Evento b) {
                Integer ka = a.getIdEvento() != null ? a.getIdEvento() : 0;
                Integer kb = b.getIdEvento() != null ? b.getIdEvento() : 0;
                int cmp = Integer.compare(
                        puntajes.getOrDefault(kb, 0),
                        puntajes.getOrDefault(ka, 0));
                if (cmp != 0) {
                    return cmp;
                }
                long fa = a.getFecha() == null ? Long.MAX_VALUE : a.getFecha().getTime();
                long fb = b.getFecha() == null ? Long.MAX_VALUE : b.getFecha().getTime();
                return Long.compare(fa, fb);
            }
        });
        return filtrados;
    }

    private Usuario validarUsuario(Integer idUsuario) {
        Usuario u = idUsuario == null ? null : daoUsuario.find(idUsuario);
        if (u == null || !"Activo".equals(u.getEstado())) {
            throw new IllegalArgumentException("Inicia sesión con una cuenta activa para interactuar.");
        }
        return u;
    }

    private Notificacion validarPublicacionVisible(Integer idNotificacion, Usuario usuario) {
        Notificacion n = idNotificacion == null ? null : daoNotificacion.find(idNotificacion);
        if (n == null) {
            throw new IllegalArgumentException("La publicación ya no existe.");
        }
        String alcance = n.getAlcance() == null || n.getAlcance().trim().isEmpty()
                ? MNotificacion.ALCANCE_INDIVIDUAL : n.getAlcance().trim();
        if (MNotificacion.ALCANCE_TODOS.equals(alcance)) {
            return n;
        }
        if (MNotificacion.ALCANCE_INDIVIDUAL.equals(alcance)) {
            if (n.getIdUsuario() != null && usuario.getIdUsuario().equals(n.getIdUsuario().getIdUsuario())) {
                return n;
            }
            throw new IllegalArgumentException("No tienes acceso a esta publicación.");
        }
        if (MNotificacion.ALCANCE_CARRERA.equals(alcance)) {
            Egresado perfil = daoEgresado.consultarPorUsuario(usuario.getIdUsuario());
            String carrera = perfil != null && perfil.getCarrera() != null && !perfil.getCarrera().trim().isEmpty()
                    ? perfil.getCarrera().trim()
                    : (usuario.getCarrera() == null ? "" : usuario.getCarrera().trim());
            if (n.getCarrera() != null && n.getCarrera().trim().equals(carrera)) {
                return n;
            }
            if ("Administrador".equals(usuario.getRol()) || "Vinculación".equals(usuario.getRol())) {
                return n;
            }
        }
        throw new IllegalArgumentException("No tienes acceso a esta publicación.");
    }

    public void alternarReaccion(Integer idNotificacion, Integer idUsuario, String tipo) {
        String tipoValido = validarTipoReaccion(tipo);
        Usuario usuario = validarUsuario(idUsuario);
        Notificacion publicacion = validarPublicacionVisible(idNotificacion, usuario);
        ReaccionPublicacion existente = daoReaccion.buscarPorPublicacionYUsuario(
                publicacion.getIdNotificacion(), usuario.getIdUsuario());
        if (existente != null) {
            if (tipoValido.equals(existente.getTipo())) {
                daoReaccion.remove(existente);
            } else {
                existente.setTipo(tipoValido);
                existente.setFecha(new Date());
                daoReaccion.edit(existente);
            }
            return;
        }
        ReaccionPublicacion nueva = new ReaccionPublicacion();
        nueva.setIdNotificacion(publicacion);
        nueva.setIdUsuario(usuario);
        nueva.setTipo(tipoValido);
        nueva.setFecha(new Date());
        daoReaccion.create(nueva);
    }

    public void comentar(Integer idNotificacion, Integer idUsuario, String contenido) {
        String textoValido = validarComentario(contenido);
        Usuario usuario = validarUsuario(idUsuario);
        Notificacion publicacion = validarPublicacionVisible(idNotificacion, usuario);
        ComentarioPublicacion comentario = new ComentarioPublicacion();
        comentario.setIdNotificacion(publicacion);
        comentario.setIdUsuario(usuario);
        comentario.setContenido(textoValido);
        comentario.setFecha(new Date());
        daoComentario.create(comentario);
    }

    public void eliminarComentario(Integer idComentario, Integer idUsuario) {
        Usuario usuario = validarUsuario(idUsuario);
        ComentarioPublicacion existente = idComentario == null ? null : daoComentario.find(idComentario);
        if (existente == null) {
            throw new IllegalArgumentException("El comentario ya no existe.");
        }
        boolean esPropio = existente.getIdUsuario() != null
                && usuario.getIdUsuario().equals(existente.getIdUsuario().getIdUsuario());
        boolean esDirectivo = "Administrador".equals(usuario.getRol()) || "Vinculación".equals(usuario.getRol());
        if (!esPropio && !esDirectivo) {
            throw new IllegalArgumentException("Solo puedes eliminar tus propios comentarios.");
        }
        daoComentario.remove(existente);
    }

    public Map<Integer, List<ReaccionPublicacion>> consultarReaccionesPorPublicacion(Collection<Integer> ids) {
        Map<Integer, List<ReaccionPublicacion>> mapa = new HashMap<>();
        for (ReaccionPublicacion r : daoReaccion.consultarPorPublicaciones(ids)) {
            Integer id = r.getIdNotificacion().getIdNotificacion();
            mapa.computeIfAbsent(id, k -> new ArrayList<ReaccionPublicacion>()).add(r);
        }
        return mapa;
    }

    public Map<Integer, List<ComentarioPublicacion>> consultarComentariosPorPublicacion(Collection<Integer> ids) {
        Map<Integer, List<ComentarioPublicacion>> mapa = new HashMap<>();
        for (ComentarioPublicacion c : daoComentario.consultarPorPublicaciones(ids)) {
            Integer id = c.getIdNotificacion().getIdNotificacion();
            mapa.computeIfAbsent(id, k -> new ArrayList<ComentarioPublicacion>()).add(c);
        }
        return mapa;
    }

    public void alternarReaccionEvento(Integer idEvento, Integer idUsuario, String tipo) {
        String tipoValido = validarTipoReaccion(tipo);
        Usuario usuario = validarUsuario(idUsuario);
        Evento evento = idEvento == null ? null : daoEvento.find(idEvento);
        if (evento == null) {
            throw new IllegalArgumentException("El evento ya no existe.");
        }
        ReaccionEvento existente = daoReaccionEvento.buscarPorEventoYUsuario(evento.getIdEvento(), usuario.getIdUsuario());
        if (existente != null) {
            if (tipoValido.equals(existente.getTipo())) {
                daoReaccionEvento.remove(existente);
            } else {
                existente.setTipo(tipoValido);
                existente.setFecha(new Date());
                daoReaccionEvento.edit(existente);
            }
            return;
        }
        ReaccionEvento nueva = new ReaccionEvento();
        nueva.setIdEvento(evento);
        nueva.setIdUsuario(usuario);
        nueva.setTipo(tipoValido);
        nueva.setFecha(new Date());
        daoReaccionEvento.create(nueva);
    }

    public void comentarEvento(Integer idEvento, Integer idUsuario, String contenido) {
        String textoValido = validarComentario(contenido);
        Usuario usuario = validarUsuario(idUsuario);
        Evento evento = idEvento == null ? null : daoEvento.find(idEvento);
        if (evento == null) {
            throw new IllegalArgumentException("El evento ya no existe.");
        }
        ComentarioEvento comentario = new ComentarioEvento();
        comentario.setIdEvento(evento);
        comentario.setIdUsuario(usuario);
        comentario.setContenido(textoValido);
        comentario.setFecha(new Date());
        daoComentarioEvento.create(comentario);
    }

    public void eliminarComentarioEvento(Integer idComentarioEvento, Integer idUsuario) {
        Usuario usuario = validarUsuario(idUsuario);
        ComentarioEvento existente = idComentarioEvento == null ? null : daoComentarioEvento.find(idComentarioEvento);
        if (existente == null) {
            throw new IllegalArgumentException("El comentario ya no existe.");
        }
        boolean esPropio = existente.getIdUsuario() != null
                && usuario.getIdUsuario().equals(existente.getIdUsuario().getIdUsuario());
        boolean esDirectivo = "Administrador".equals(usuario.getRol()) || "Vinculación".equals(usuario.getRol());
        if (!esPropio && !esDirectivo) {
            throw new IllegalArgumentException("Solo puedes eliminar tus propios comentarios.");
        }
        daoComentarioEvento.remove(existente);
    }

    public Map<Integer, List<ReaccionEvento>> consultarReaccionesPorEvento(Collection<Integer> ids) {
        Map<Integer, List<ReaccionEvento>> mapa = new HashMap<>();
        for (ReaccionEvento r : daoReaccionEvento.consultarPorEventos(ids)) {
            Integer id = r.getIdEvento().getIdEvento();
            mapa.computeIfAbsent(id, k -> new ArrayList<ReaccionEvento>()).add(r);
        }
        return mapa;
    }

    public Map<Integer, List<ComentarioEvento>> consultarComentariosPorEvento(Collection<Integer> ids) {
        Map<Integer, List<ComentarioEvento>> mapa = new HashMap<>();
        for (ComentarioEvento c : daoComentarioEvento.consultarPorEventos(ids)) {
            Integer id = c.getIdEvento().getIdEvento();
            mapa.computeIfAbsent(id, k -> new ArrayList<ComentarioEvento>()).add(c);
        }
        return mapa;
    }
}
