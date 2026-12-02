package logneg;

import dao.EgresadoFacade;
import dao.UsuarioFacade;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.Egresado;
import modelo.Usuario;

/**
 * Validación de registros y perfiles de egresados por parte del directivo
 * (HU5).
 */
@Stateless
@LocalBean
public class MValidacionEgresado {

    @EJB
    private EgresadoFacade egresados;
    @EJB
    private UsuarioFacade usuarios;
    @EJB
    private MNotificacion notificaciones;
    @EJB
    private EnvioValidacion correo;

    public List<Egresado> pendientesRegistro() {
        return egresados.consultarPendientesRegistro();
    }

    public List<Egresado> pendientesPerfil() {
        return egresados.consultarPendientesValidacion();
    }

    public Egresado detalle(Integer idEgresado) {
        return idEgresado == null ? null : egresados.consultarDetalle(idEgresado);
    }

    public void aprobarRegistro(Integer idEgresado) {
        Egresado perfil = cargar(idEgresado);
        Usuario usuario = perfil.getIdUsuario();
        if (!"Pendiente".equals(usuario.getEstado())) {
            throw new IllegalArgumentException("Este registro ya fue revisado.");
        }
        usuario.setEstado("Activo");
        usuarios.edit(usuario);

        perfil.setEstadoValidacion(MEgresado.VALIDACION_SIN_ENVIAR);
        perfil.setComentarioValidacion(null);
        perfil.setFechaValidacion(new Date());
        egresados.edit(perfil);

        notificaciones.registrarValidacion(usuario, "Registro aprobado",
                "Tu registro fue aprobado. Ya puedes iniciar sesión y completar tu perfil profesional.",
                "/vistas/egresado/perfil.xhtml");
        correo.enviar(usuario.getCorreo(), "Registro aprobado",
                "Hola " + nombre(usuario) + ":\n\n"
                + "Tu registro en el sistema de egresados fue aprobado.\n"
                + "Ya puedes iniciar sesión y completar tu perfil profesional.");
    }

    public void rechazarRegistro(Integer idEgresado, String comentario) {
        Egresado perfil = cargar(idEgresado);
        Usuario usuario = perfil.getIdUsuario();
        if (!"Pendiente".equals(usuario.getEstado())) {
            throw new IllegalArgumentException("Este registro ya fue revisado.");
        }
        String motivo = comentarioValido(comentario);
        usuario.setEstado("Inactivo");
        usuarios.edit(usuario);

        perfil.setEstadoValidacion(MEgresado.VALIDACION_RECHAZADO);
        perfil.setComentarioValidacion(motivo);
        perfil.setFechaValidacion(new Date());
        egresados.edit(perfil);

        notificaciones.registrarValidacion(usuario, "Registro rechazado",
                "Tu registro no fue aprobado. Motivo: " + motivo,
                "/vistas/egresado/perfil.xhtml");
        correo.enviar(usuario.getCorreo(), "Registro rechazado",
                "Hola " + nombre(usuario) + ":\n\n"
                + "Tu registro en el sistema de egresados no fue aprobado.\n"
                + "Motivo: " + motivo + "\n\n"
                + "Si consideras que es un error, contacta a la coordinación de egresados.");
    }

    public void aprobarPerfil(Integer idEgresado) {
        Egresado perfil = cargar(idEgresado);
        exigirPerfilPendiente(perfil);
        perfil.setEstadoValidacion(MEgresado.VALIDACION_APROBADO);
        perfil.setComentarioValidacion(null);
        perfil.setFechaValidacion(new Date());
        egresados.edit(perfil);

        Usuario usuario = perfil.getIdUsuario();
        notificaciones.registrarValidacion(usuario, "Perfil profesional aprobado",
                "Un directivo aprobó la información de tu perfil profesional.",
                "/vistas/egresado/perfil.xhtml");
        correo.enviar(usuario.getCorreo(), "Perfil profesional aprobado",
                "Hola " + nombre(usuario) + ":\n\n"
                + "La información de tu perfil profesional fue aprobada.");
    }

    public void rechazarPerfil(Integer idEgresado, String comentario) {
        Egresado perfil = cargar(idEgresado);
        exigirPerfilPendiente(perfil);
        String motivo = comentarioValido(comentario);
        perfil.setEstadoValidacion(MEgresado.VALIDACION_RECHAZADO);
        perfil.setComentarioValidacion(motivo);
        perfil.setFechaValidacion(new Date());
        egresados.edit(perfil);

        Usuario usuario = perfil.getIdUsuario();
        notificaciones.registrarValidacion(usuario, "Perfil profesional rechazado",
                "Un directivo rechazó la información de tu perfil. Motivo: " + motivo,
                "/vistas/egresado/perfil.xhtml");
        correo.enviar(usuario.getCorreo(), "Perfil profesional rechazado",
                "Hola " + nombre(usuario) + ":\n\n"
                + "La información de tu perfil profesional fue rechazada.\n"
                + "Motivo: " + motivo + "\n\n"
                + "Puedes corregir los datos y volver a enviarlos a revisión.");
    }

    private Egresado cargar(Integer idEgresado) {
        Egresado perfil = idEgresado == null ? null : egresados.find(idEgresado);
        if (perfil == null) {
            throw new IllegalArgumentException("El registro ya no existe.");
        }
        return perfil;
    }

    private static void exigirPerfilPendiente(Egresado perfil) {
        if (!"Activo".equals(perfil.getIdUsuario().getEstado())) {
            throw new IllegalArgumentException("El registro del egresado no está activo.");
        }
        if (!MEgresado.VALIDACION_PENDIENTE.equals(perfil.getEstadoValidacion())) {
            throw new IllegalArgumentException("Este perfil no tiene una solicitud pendiente.");
        }
    }

    private static String comentarioValido(String comentario) {
        String motivo = comentario == null ? "" : comentario.trim();
        if (motivo.isEmpty()) {
            throw new IllegalArgumentException("Escribe el motivo del rechazo.");
        }
        if (motivo.length() > 1000) {
            throw new IllegalArgumentException("El comentario debe tener máximo 1000 caracteres.");
        }
        return motivo;
    }

    private static String nombre(Usuario usuario) {
        return usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()
                ? "egresado" : usuario.getNombre().trim();
    }
}
