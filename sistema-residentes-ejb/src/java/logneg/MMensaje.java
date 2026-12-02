package logneg;

import dao.*;
import modelo.*;
import java.util.*;
import javax.ejb.*;

@Stateless
@LocalBean
public class MMensaje {

    @EJB
    private MensajeFacade dao;
    @EJB
    private ConversacionFacade daoConversacion;
    @EJB
    private UsuarioFacade daoUsuario;
    @EJB
    private EgresadoFacade daoEgresado;
    @EJB
    private MNotificacion notificaciones;

    public List<Mensaje> consultar() {
        return dao.findAll();
    }

    public List<Conversacion> consultarConversacion() {
        return daoConversacion.findAll();
    }

    public List<Usuario> consultarUsuario() {
        return daoUsuario.findAll();
    }

    public void guardar(Mensaje dato, Integer idConversacion, Integer idUsuario) {
        if (dato.getContenido() == null || dato.getContenido().trim().isEmpty()) {
            throw new IllegalArgumentException("Mensaje es obligatorio.");
        }
        Conversacion refidConversacion = idConversacion == null ? null : daoConversacion.find(idConversacion);
        if (refidConversacion == null) {
            throw new IllegalArgumentException("Selecciona un registro existente para conversación.");
        }
        dato.setIdConversacion(refidConversacion);
        Usuario refidUsuario = idUsuario == null ? null : daoUsuario.find(idUsuario);
        if (refidUsuario == null) {
            throw new IllegalArgumentException("Selecciona un registro existente para remitente.");
        }
        dato.setIdUsuario(refidUsuario);
        Conversacion c = dato.getIdConversacion();
        if (!dato.getIdUsuario().equals(c.getIdUsuario1()) && !dato.getIdUsuario().equals(c.getIdUsuario2())) {
            throw new IllegalArgumentException("El remitente debe participar en la conversación.");
        }
        if (dato.getIdMensaje() == null) {
            dato.setFechaHoraEnvio(new Date());
            dato.setLeido(false);
        }
        c.setFechaUltimActividad(new Date());
        daoConversacion.edit(c);
        if (dato.getIdMensaje() == null) {
            dao.create(dato);
            if (notificaciones != null) {
                notificaciones.registrarAlertaMensaje(c, refidUsuario, dato.getContenido());
            }
        } else {
            if (dao.find(dato.getIdMensaje()) == null) {
                throw new IllegalArgumentException("El registro ya no existe.");
            }
            dao.edit(dato);
        }
    }

    public void eliminar(Integer id) {
        Mensaje existente = id == null ? null : dao.find(id);
        if (existente == null) {
            throw new IllegalArgumentException("El registro ya no existe.");
        }
        dao.remove(existente);
    }

    public List<Conversacion> consultarConversacionesUsuario(Integer usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Inicia sesión para consultar tus conversaciones.");
        }
        return daoConversacion.consultarPorUsuario(usuario);
    }

    private Conversacion conversacionPermitida(Integer idConversacion, Integer usuario) {
        Conversacion c = idConversacion == null ? null : daoConversacion.find(idConversacion);
        if (c == null || usuario == null || (!usuario.equals(c.getIdUsuario1().getIdUsuario())
                && !usuario.equals(c.getIdUsuario2().getIdUsuario()))) {
            throw new IllegalArgumentException("La conversación no está disponible para tu usuario.");
        }
        return c;
    }

    public List<Mensaje> consultarMensajesConversacion(Integer conversacion, Integer usuario) {
        conversacionPermitida(conversacion, usuario);
        return dao.consultarPorConversacion(conversacion);
    }

    public void enviarMensaje(String contenido, Integer conversacion, Integer usuario) {
        Conversacion c = conversacionPermitida(conversacion, usuario);
        if (!"Abierta".equals(c.getEstadoConversacion())) {
            throw new IllegalArgumentException("Esta conversación está cerrada y no admite nuevos mensajes.");
        }
        if (contenido == null || contenido.trim().isEmpty() || contenido.trim().length() > 1000) {
            throw new IllegalArgumentException("Escribe un mensaje de entre 1 y 1000 caracteres.");
        }
        Mensaje mensaje = new Mensaje();
        mensaje.setContenido(contenido.trim());
        guardar(mensaje, conversacion, usuario);
    }

    public ContactoChat obtenerContactoVinculacionPrincipal() {
        List<Usuario> vinculacion = daoUsuario.consultarContactosChat(-1, true);
        if (vinculacion == null || vinculacion.isEmpty()) {
            return null;
        }
        Usuario u = vinculacion.get(0);
        return new ContactoChat(u.getIdUsuario(), u.getNombre(), u.getCorreo(), u.getRol(), null, null);
    }

    public List<ContactoChat> consultarDirectorioContactos(Integer idUsuario) {
        if (idUsuario == null) {
            throw new IllegalArgumentException("Inicia sesión para consultar contactos.");
        }
        Usuario actual = daoUsuario.find(idUsuario);
        if (actual == null) {
            return Collections.emptyList();
        }
        boolean esEgresado = "Egresado".equals(actual.getRol());
        List<Usuario> usuarios = daoUsuario.consultarContactosChat(idUsuario, esEgresado);
        Map<Integer, Egresado> perfilesPorUsuario = new HashMap<>();
        if (!esEgresado && daoEgresado != null) {
            for (Egresado e : daoEgresado.findAll()) {
                if (e.getIdUsuario() != null && e.getIdUsuario().getIdUsuario() != null) {
                    perfilesPorUsuario.putIfAbsent(e.getIdUsuario().getIdUsuario(), e);
                }
            }
        }
        List<ContactoChat> resultado = new ArrayList<>(usuarios.size());
        for (Usuario u : usuarios) {
            Egresado perfil = perfilesPorUsuario.get(u.getIdUsuario());
            String carrera = perfil != null && perfil.getCarrera() != null && !perfil.getCarrera().trim().isEmpty()
                    ? perfil.getCarrera().trim()
                    : (u.getCarrera() == null ? null : u.getCarrera().trim());
            Integer anio = perfil != null && perfil.getAñoEgreso() != null
                    ? perfil.getAñoEgreso()
                    : u.getAñoEgreso();
            resultado.add(new ContactoChat(u.getIdUsuario(), u.getNombre(), u.getCorreo(), u.getRol(), carrera, anio));
        }
        return resultado;
    }

    public Conversacion abrirOCrearConversacion(Integer idSolicitante, Integer idDestinatario) {
        if (idSolicitante == null) {
            throw new IllegalArgumentException("Inicia sesión para iniciar una conversación.");
        }
        if (idDestinatario == null) {
            throw new IllegalArgumentException("Selecciona un contacto válido.");
        }
        if (idSolicitante.equals(idDestinatario)) {
            throw new IllegalArgumentException("Selecciona a una persona distinta a tu cuenta.");
        }
        Usuario solicitante = daoUsuario.find(idSolicitante);
        Usuario destinatario = daoUsuario.find(idDestinatario);
        if (solicitante == null || !"Activo".equals(solicitante.getEstado())) {
            throw new IllegalArgumentException("Tu cuenta no está activa para conversar.");
        }
        if (destinatario == null || !"Activo".equals(destinatario.getEstado())) {
            throw new IllegalArgumentException("El contacto seleccionado no está disponible.");
        }
        if ("Egresado".equals(solicitante.getRol()) && !"Vinculación".equals(destinatario.getRol())) {
            throw new IllegalArgumentException("Solo puedes comunicarte con el área de Vinculación.");
        }
        Conversacion existente = daoConversacion.buscarEntreUsuarios(idSolicitante, idDestinatario);
        if (existente != null) {
            if (!"Abierta".equals(existente.getEstadoConversacion())) {
                existente.setEstadoConversacion("Abierta");
                daoConversacion.edit(existente);
            }
            return existente;
        }
        Date ahora = new Date();
        Conversacion nueva = new Conversacion();
        nueva.setIdUsuario1(solicitante);
        nueva.setIdUsuario2(destinatario);
        nueva.setAsunto("Chat directo");
        nueva.setEstadoConversacion("Abierta");
        nueva.setFechaCreacion(ahora);
        nueva.setFechaUltimActividad(ahora);
        daoConversacion.create(nueva);
        return nueva;
    }

    public void marcarConversacionLeida(Integer idConversacion, Integer idUsuario) {
        if (idConversacion == null || idUsuario == null) {
            return;
        }
        conversacionPermitida(idConversacion, idUsuario);
        dao.marcarLeidosEnConversacion(idConversacion, idUsuario);
    }

    public List<Mensaje> consultarNoLeidosDeEgresados(Integer usuario) {
        return dao.consultarNoLeidosDeEgresados(usuario);
    }

    public long contarNoLeidosDeEgresados(Integer usuario) {
        return dao.contarNoLeidosDeEgresados(usuario);
    }

    public Map<Integer, Long> contarNoLeidosPorConversacion(Integer idUsuario) {
        if (idUsuario == null) {
            return Collections.emptyMap();
        }
        return dao.contarNoLeidosPorConversacion(idUsuario);
    }
}
