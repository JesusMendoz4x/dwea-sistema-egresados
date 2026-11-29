package logneg;

import dao.*;
import modelo.*;
import java.util.*;
import javax.ejb.*;

@Stateless
@LocalBean
public class MNotificacion {
    public static final String ALCANCE_TODOS = "Todos";
    public static final String ALCANCE_CARRERA = "Carrera";
    public static final String ALCANCE_INDIVIDUAL = "Individual";
    public static final String TIPO_AVISO = "Aviso";
    public static final String TIPO_NOTICIA = "Noticia";
    public static final String TIPO_LOGRO = "Logro";
    public static final List<String> TIPOS = Collections.unmodifiableList(
            Arrays.asList(TIPO_AVISO, TIPO_NOTICIA, TIPO_LOGRO));
    public static final List<String> ALCANCES = Collections.unmodifiableList(
            Arrays.asList(ALCANCE_TODOS, ALCANCE_CARRERA, ALCANCE_INDIVIDUAL));

    @EJB private NotificacionFacade dao;
    @EJB private NotificacionLeidaFacade daoLeida;
    @EJB private UsuarioFacade daoUsuario;
    @EJB private EgresadoFacade daoEgresado;
    @EJB private MCatalogo catalogos;

    public List<Notificacion> consultar() {
        return dao.consultarTodasOrdenadas();
    }

    public List<Notificacion> consultarDestinatario(Integer idUsuario) {
        return dao.consultarDestinatario(idUsuario);
    }

    public List<Notificacion> consultarParaEgresado(Integer idUsuario) {
        if (idUsuario == null) {
            return Collections.emptyList();
        }
        return dao.consultarParaEgresado(idUsuario, resolverCarreraEgresado(idUsuario));
    }

    public List<Notificacion> consultarPublicacionesEgresado(Integer idUsuario) {
        if (idUsuario == null) {
            return Collections.emptyList();
        }
        return dao.consultarPublicacionesInstitucionales(idUsuario, resolverCarreraEgresado(idUsuario));
    }

    public Set<Integer> consultarAvisosLeidos(Integer idUsuario) {
        if (idUsuario == null || daoLeida == null) {
            return Collections.emptySet();
        }
        return daoLeida.consultarIdsLeidos(idUsuario);
    }

    public void marcarAvisosLeidos(Integer idUsuario) {
        if (idUsuario == null || daoLeida == null) {
            return;
        }
        List<Notificacion> avisos = consultarParaEgresado(idUsuario);
        if (avisos.isEmpty()) {
            return;
        }
        List<Integer> ids = new ArrayList<>(avisos.size());
        for (Notificacion aviso : avisos) {
            if (aviso.getIdNotificacion() != null) {
                ids.add(aviso.getIdNotificacion());
            }
        }
        daoLeida.marcarLeidas(idUsuario, ids);
    }

    public static boolean esAviso(Notificacion dato) {
        if (dato == null) {
            return false;
        }
        String tipo = dato.getTipo();
        return tipo == null || tipo.trim().isEmpty() || TIPO_AVISO.equals(tipo.trim());
    }

    public static boolean esPublicacionNoticias(Notificacion dato) {
        if (dato == null || dato.getTipo() == null) {
            return false;
        }
        String tipo = dato.getTipo().trim();
        return TIPO_NOTICIA.equals(tipo) || TIPO_LOGRO.equals(tipo);
    }

    public static int contarNoLeidos(Collection<Notificacion> avisos, Collection<Integer> idsLeidos) {
        if (avisos == null || avisos.isEmpty()) {
            return 0;
        }
        Set<Integer> leidos = idsLeidos == null ? Collections.<Integer>emptySet() : new HashSet<>(idsLeidos);
        int pendientes = 0;
        for (Notificacion aviso : avisos) {
            if (esAviso(aviso) && aviso.getIdNotificacion() != null && !leidos.contains(aviso.getIdNotificacion())) {
                pendientes++;
            }
        }
        return pendientes;
    }

    public static String textoDistintivo(int noLeidos) {
        if (noLeidos <= 0) {
            return "";
        }
        return noLeidos > 99 ? "99+" : String.valueOf(noLeidos);
    }

    public List<Usuario> consultarUsuario() {
        return daoUsuario.findAll();
    }

    private String resolverCarreraEgresado(Integer idUsuario) {
        Egresado perfil = daoEgresado.consultarPorUsuario(idUsuario);
        if (perfil != null && perfil.getCarrera() != null && !perfil.getCarrera().trim().isEmpty()) {
            return perfil.getCarrera().trim();
        }
        Usuario usuario = daoUsuario.find(idUsuario);
        if (usuario != null && usuario.getCarrera() != null && !usuario.getCarrera().trim().isEmpty()) {
            return usuario.getCarrera().trim();
        }
        return null;
    }

    public static void validarPublicacion(Notificacion dato, Integer idUsuario, Collection<String> carrerasValidas) {
        if (dato == null) {
            throw new IllegalArgumentException("Datos de publicación inválidos.");
        }
        String titulo = dato.getTitulo() == null ? "" : dato.getTitulo().trim();
        if (titulo.isEmpty() || titulo.length() > 255) {
            throw new IllegalArgumentException("Título es obligatorio y debe tener máximo 255 caracteres.");
        }
        dato.setTitulo(titulo);

        String cuerpo = dato.getCuerpo() == null ? "" : dato.getCuerpo().trim();
        if (cuerpo.isEmpty() || cuerpo.length() > 1000) {
            throw new IllegalArgumentException("Contenido es obligatorio y debe tener máximo 1000 caracteres.");
        }
        dato.setCuerpo(cuerpo);

        String tipo = dato.getTipo() == null || dato.getTipo().trim().isEmpty()
                ? "Aviso" : dato.getTipo().trim();
        if (!TIPOS.contains(tipo)) {
            throw new IllegalArgumentException("Selecciona un tipo válido (Aviso, Noticia o Logro).");
        }
        dato.setTipo(tipo);

        String alcance = dato.getAlcance() == null || dato.getAlcance().trim().isEmpty()
                ? ALCANCE_INDIVIDUAL : dato.getAlcance().trim();
        if (!ALCANCES.contains(alcance)) {
            throw new IllegalArgumentException("Selecciona un alcance válido (Todos, Carrera o Individual).");
        }
        dato.setAlcance(alcance);

        if (ALCANCE_INDIVIDUAL.equals(alcance)) {
            if (idUsuario == null) {
                throw new IllegalArgumentException("Selecciona un registro existente para destinatario.");
            }
            dato.setCarrera(null);
        } else if (ALCANCE_CARRERA.equals(alcance)) {
            String carrera = dato.getCarrera() == null ? "" : dato.getCarrera().trim();
            if (carrera.isEmpty() || carrerasValidas == null || !carrerasValidas.contains(carrera)) {
                throw new IllegalArgumentException("Selecciona una carrera válida.");
            }
            dato.setCarrera(carrera);
            dato.setIdUsuario(null);
        } else {
            dato.setCarrera(null);
            dato.setIdUsuario(null);
        }
    }

    public void guardar(Notificacion dato, Integer idUsuario) {
        List<String> carreras = ALCANCE_CARRERA.equals(dato == null ? null : dato.getAlcance())
                ? catalogos.consultar("carreras")
                : Collections.emptyList();
        validarPublicacion(dato, idUsuario, carreras);

        if (ALCANCE_INDIVIDUAL.equals(dato.getAlcance())) {
            Usuario refidUsuario = daoUsuario.find(idUsuario);
            if (refidUsuario == null) {
                throw new IllegalArgumentException("Selecciona un registro existente para destinatario.");
            }
            dato.setIdUsuario(refidUsuario);
        } else {
            dato.setIdUsuario(null);
        }

        if (dato.getFechaEmision() == null) {
            dato.setFechaEmision(new Date());
        }

        if (dato.getIdNotificacion() == null) {
            dao.create(dato);
        } else {
            if (dao.find(dato.getIdNotificacion()) == null) {
                throw new IllegalArgumentException("El registro ya no existe.");
            }
            dao.edit(dato);
        }
    }

    public void eliminar(Integer id) {
        Notificacion existente = id == null ? null : dao.find(id);
        if (existente == null) {
            throw new IllegalArgumentException("El registro ya no existe.");
        }
        if (daoLeida != null) {
            daoLeida.eliminarPorNotificacion(existente.getIdNotificacion());
        }
        dao.remove(existente);
    }
}
