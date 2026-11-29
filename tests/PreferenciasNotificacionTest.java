import CDI.APortalComunicacion;
import java.util.*;
import logneg.MNotificacion;
import logneg.MPreferenciaNotificacion;
import modelo.Notificacion;
import modelo.PreferenciaNotificacion;

/** Verifica reglas de HU 13 (notificaciones con enlace directo) y HU 14 (preferencias por tipo). */
public class PreferenciasNotificacionTest {
    private static int comprobaciones;

    private static void verificar(boolean condicion, String mensaje) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static Notificacion notif(int id, String tipo, String enlace) {
        Notificacion n = new Notificacion(id);
        n.setTipo(tipo);
        n.setTitulo("Prueba " + tipo);
        n.setEnlaceDirecto(enlace);
        return n;
    }

    public static void main(String[] args) {
        Notificacion aviso = notif(1, MNotificacion.TIPO_AVISO, null);
        Notificacion vacante = notif(2, MNotificacion.TIPO_VACANTE, "/vistas/egresado/vacantes.xhtml");
        Notificacion evento = notif(3, MNotificacion.TIPO_EVENTO, "/vistas/egresado/noticias.xhtml");
        Notificacion mensaje = notif(4, MNotificacion.TIPO_MENSAJE, "/vistas/egresado/mensajeria.xhtml");
        List<Notificacion> todas = Arrays.asList(aviso, vacante, evento, mensaje);

        // 1. Preferencias por defecto permiten los 4 tipos
        PreferenciaNotificacion pref = new PreferenciaNotificacion();
        verificar(MPreferenciaNotificacion.filtrarPorPreferencias(todas, pref).size() == 4,
                "Por defecto deben mostrarse los 4 tipos de notificación");
        verificar(MNotificacion.contarNoLeidos(todas, Collections.<Integer>emptySet()) == 4,
                "Los 4 tipos de alerta deben contar como no leídos");

        // 2. Desactivar avisos (prueba de aceptación literal de HU 14)
        pref.setAvisos(false);
        List<Notificacion> sinAvisos = MPreferenciaNotificacion.filtrarPorPreferencias(todas, pref);
        verificar(sinAvisos.size() == 3 && !sinAvisos.contains(aviso),
                "Al desactivar avisos solo se ocultan los avisos y permanecen vacantes, eventos y mensajes");

        // 3. Desactivar vacantes y mensajes
        pref.setVacantes(false);
        pref.setMensajes(false);
        List<Notificacion> soloEventos = MPreferenciaNotificacion.filtrarPorPreferencias(todas, pref);
        verificar(soloEventos.size() == 1 && soloEventos.get(0).equals(evento),
                "Debe respetar cada bandera individualmente");

        // 4. Conteo de no leídos descontando los ya leídos
        verificar(MNotificacion.contarNoLeidos(todas, Arrays.asList(1, 3)) == 2,
                "Debe descontar las notificaciones ya marcadas como leídas");

        // 5. Seguridad de enlaceDirecto en APortalComunicacion
        APortalComunicacion portal = new APortalComunicacion();
        verificar("/vistas/egresado/vacantes.xhtml".equals(portal.enlaceSeguro(vacante)),
                "Debe aceptar enlace interno del portal de egresado");
        verificar("Ver vacantes".equals(portal.textoEnlace(vacante)), "Etiqueta de enlace para vacante");
        verificar("Abrir mensajes".equals(portal.textoEnlace(mensaje)), "Etiqueta de enlace para mensaje");
        Notificacion maliciosa = notif(9, MNotificacion.TIPO_AVISO, "https://externo.invalid/phish");
        verificar(portal.enlaceSeguro(maliciosa) == null, "Debe rechazar enlaces externos");
        Notificacion traversal = notif(10, MNotificacion.TIPO_AVISO, "/vistas/egresado/../dashboard.xhtml");
        verificar(portal.enlaceSeguro(traversal) == null, "Debe rechazar rutas con '..'");

        System.out.println(comprobaciones + " comprobaciones de HU 13 y HU 14 correctas");
    }
}
