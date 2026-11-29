package logneg;

import dao.PreferenciaNotificacionFacade;
import dao.UsuarioFacade;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.Notificacion;
import modelo.PreferenciaNotificacion;
import modelo.Usuario;

/** Servicio de configuración y evaluación de preferencias de notificación (HU 14). */
@Stateless
@LocalBean
public class MPreferenciaNotificacion {

    @EJB private PreferenciaNotificacionFacade dao;
    @EJB private UsuarioFacade daoUsuario;

    public PreferenciaNotificacion consultarParaUsuario(Integer idUsuario) {
        PreferenciaNotificacion existente = dao == null ? null : dao.buscarPorUsuario(idUsuario);
        if (existente != null) {
            return existente;
        }
        return new PreferenciaNotificacion();
    }

    public boolean permiteParaUsuario(Integer idUsuario, String tipo) {
        if (idUsuario == null) {
            return true;
        }
        return permiteTipo(consultarParaUsuario(idUsuario), tipo);
    }

    public PreferenciaNotificacion guardar(Integer idUsuario, boolean avisos, boolean vacantes,
                                           boolean eventos, boolean mensajes) {
        if (idUsuario == null) {
            throw new IllegalArgumentException("Inicia sesión para guardar tus preferencias.");
        }
        if (dao == null || !dao.tablaDisponible()) {
            throw new IllegalStateException("La tabla PreferenciaNotificacion aún no está disponible.");
        }
        Usuario usuario = daoUsuario.find(idUsuario);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario inexistente.");
        }
        PreferenciaNotificacion pref = dao.buscarPorUsuario(idUsuario);
        if (pref == null) {
            pref = new PreferenciaNotificacion();
            pref.setIdUsuario(usuario);
            pref.setAvisos(avisos);
            pref.setVacantes(vacantes);
            pref.setEventos(eventos);
            pref.setMensajes(mensajes);
            dao.create(pref);
            return pref;
        }
        pref.setAvisos(avisos);
        pref.setVacantes(vacantes);
        pref.setEventos(eventos);
        pref.setMensajes(mensajes);
        dao.edit(pref);
        return pref;
    }

    public static boolean permiteTipo(PreferenciaNotificacion pref, String tipo) {
        if (pref == null) {
            return true;
        }
        String t = tipo == null ? "" : tipo.trim();
        if (t.isEmpty() || MNotificacion.TIPO_AVISO.equals(t)) {
            return pref.isAvisos();
        }
        if (MNotificacion.TIPO_VACANTE.equals(t)) {
            return pref.isVacantes();
        }
        if (MNotificacion.TIPO_EVENTO.equals(t)) {
            return pref.isEventos();
        }
        if (MNotificacion.TIPO_MENSAJE.equals(t)) {
            return pref.isMensajes();
        }
        return true;
    }

    public static List<Notificacion> filtrarPorPreferencias(List<Notificacion> origen, PreferenciaNotificacion pref) {
        if (origen == null || origen.isEmpty()) {
            return Collections.emptyList();
        }
        if (pref == null) {
            return new ArrayList<>(origen);
        }
        List<Notificacion> resultado = new ArrayList<>();
        for (Notificacion n : origen) {
            if (permiteTipo(pref, n == null ? null : n.getTipo())) {
                resultado.add(n);
            }
        }
        return resultado;
    }
}
