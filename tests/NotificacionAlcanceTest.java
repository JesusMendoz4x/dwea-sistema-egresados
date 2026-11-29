import CDI.ANotificacion;
import java.util.*;
import logneg.MNotificacion;
import modelo.Notificacion;
import modelo.Usuario;

/** Verifica reglas de validación y filtros de HU 9 (avisos y noticias por alcance) sin Payara ni MySQL. */
public class NotificacionAlcanceTest {
    private static int comprobaciones;
    private static final List<String> CARRERAS = Arrays.asList(
            "Ingeniería en Sistemas Computacionales",
            "Ingeniería Industrial",
            "Ingeniería Civil");

    private static void verificar(boolean condicion, String mensaje) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static void rechazar(Notificacion n, Integer idUsuario, String caso) {
        try {
            MNotificacion.validarPublicacion(n, idUsuario, CARRERAS);
        } catch (IllegalArgumentException esperado) {
            comprobaciones++;
            return;
        }
        throw new AssertionError("Debió rechazarse: " + caso);
    }

    private static Notificacion base(String tipo, String alcance) {
        Notificacion n = new Notificacion();
        n.setTitulo("Convocatoria institucional");
        n.setCuerpo("Detalles de la publicación institucional para egresados.");
        n.setTipo(tipo);
        n.setAlcance(alcance);
        return n;
    }

    public static void main(String[] args) {
        // 1. Publicación general (Todos) limpia usuario y carrera
        Notificacion general = base("Noticia", MNotificacion.ALCANCE_TODOS);
        general.setCarrera("Ingeniería Civil");
        general.setIdUsuario(new Usuario(1));
        MNotificacion.validarPublicacion(general, 1, CARRERAS);
        verificar(general.getIdUsuario() == null && general.getCarrera() == null,
                "Alcance Todos debe limpiar usuario y carrera");
        verificar("Noticia".equals(general.getTipo()), "Debe conservar tipo Noticia");

        // 2. Publicación por carrera válida
        Notificacion porCarrera = base("Logro", MNotificacion.ALCANCE_CARRERA);
        porCarrera.setCarrera("Ingeniería en Sistemas Computacionales");
        MNotificacion.validarPublicacion(porCarrera, 99, CARRERAS);
        verificar(porCarrera.getIdUsuario() == null, "Alcance Carrera no debe conservar usuario");
        verificar("Ingeniería en Sistemas Computacionales".equals(porCarrera.getCarrera()),
                "Debe conservar carrera válida");

        // 3. Publicación individual válida
        Notificacion individual = base("Aviso", MNotificacion.ALCANCE_INDIVIDUAL);
        individual.setCarrera("Ingeniería Civil");
        MNotificacion.validarPublicacion(individual, 7, CARRERAS);
        verificar(individual.getCarrera() == null, "Alcance Individual debe limpiar carrera");

        // 4. Valores por defecto (tipo=Aviso, alcance=Individual) para compatibilidad
        Notificacion legado = new Notificacion();
        legado.setTitulo("Aviso directo");
        legado.setCuerpo("Contenido breve");
        MNotificacion.validarPublicacion(legado, 5, CARRERAS);
        verificar("Aviso".equals(legado.getTipo()) && MNotificacion.ALCANCE_INDIVIDUAL.equals(legado.getAlcance()),
                "Debe aplicar valores por defecto para registros sin tipo o alcance");

        // 5. Rechazos de validación
        Notificacion sinTitulo = base("Aviso", MNotificacion.ALCANCE_TODOS);
        sinTitulo.setTitulo("   ");
        rechazar(sinTitulo, null, "título vacío");

        Notificacion sinCuerpo = base("Aviso", MNotificacion.ALCANCE_TODOS);
        sinCuerpo.setCuerpo("");
        rechazar(sinCuerpo, null, "contenido vacío");

        Notificacion cuerpoLargo = base("Noticia", MNotificacion.ALCANCE_TODOS);
        char[] chars = new char[1001];
        Arrays.fill(chars, 'a');
        cuerpoLargo.setCuerpo(new String(chars));
        rechazar(cuerpoLargo, null, "contenido mayor a 1000 caracteres");

        rechazar(base("TipoInvalido", MNotificacion.ALCANCE_TODOS), null, "tipo desconocido");
        rechazar(base("Aviso", "Global"), null, "alcance desconocido");
        rechazar(base("Aviso", MNotificacion.ALCANCE_INDIVIDUAL), null, "individual sin destinatario");

        Notificacion carreraInvalida = base("Aviso", MNotificacion.ALCANCE_CARRERA);
        carreraInvalida.setCarrera("Carrera inexistente");
        rechazar(carreraInvalida, null, "carrera fuera de catálogo");

        // 6. Filtros y etiquetas en ANotificacion
        Usuario u = new Usuario(10, "Ana Pérez", "ana@example.com");
        individual.setIdUsuario(u);
        List<Notificacion> lista = Arrays.asList(general, porCarrera, individual);

        verificar(ANotificacion.filtrar(lista, "", "", "", "").size() == 3, "Sin filtros devuelve todo");
        verificar(ANotificacion.filtrar(lista, "Carrera", "", "", "").size() == 1, "Filtra por alcance Carrera");
        verificar(ANotificacion.filtrar(lista, "Individual", "", "", "").size() == 1, "Filtra por alcance Individual");
        verificar(ANotificacion.filtrar(lista, "", "Noticia", "", "").size() == 1, "Filtra por tipo Noticia");
        verificar(ANotificacion.filtrar(lista, "", "", "Ingeniería en Sistemas Computacionales", "").size() == 1,
                "Filtra por carrera específica");
        verificar(ANotificacion.filtrar(lista, "", "", "", "ana pérez").size() == 1,
                "Filtra por nombre de destinatario");
        verificar("Todos los egresados".equals(ANotificacion.etiquetaDestinatario(general)),
                "Etiqueta para Todos");
        verificar("Ingeniería en Sistemas Computacionales".equals(ANotificacion.etiquetaDestinatario(porCarrera)),
                "Etiqueta para Carrera");
        verificar("Ana Pérez".equals(ANotificacion.etiquetaDestinatario(individual)),
                "Etiqueta para Individual");

        // 7. Separación campana (Aviso) vs Noticias (Noticia/Logro) y distintivo de no leídos
        general.setIdNotificacion(1);
        porCarrera.setIdNotificacion(2);
        individual.setIdNotificacion(3);
        Notificacion avisoGeneral = base("Aviso", MNotificacion.ALCANCE_TODOS);
        avisoGeneral.setIdNotificacion(4);
        Notificacion sinTipo = new Notificacion(5);

        verificar(MNotificacion.esAviso(individual), "Tipo Aviso debe ir en la campana");
        verificar(MNotificacion.esAviso(sinTipo), "Registros legados sin tipo deben tratarse como Aviso");
        verificar(!MNotificacion.esAviso(general) && !MNotificacion.esAviso(porCarrera),
                "Noticia y Logro no deben ir en la campana");
        verificar(MNotificacion.esPublicacionNoticias(general) && MNotificacion.esPublicacionNoticias(porCarrera),
                "Noticia y Logro deben ir en el apartado Noticias");
        verificar(!MNotificacion.esPublicacionNoticias(individual),
                "Aviso no debe aparecer en el apartado Noticias");

        List<Notificacion> mezcla = Arrays.asList(general, porCarrera, individual, avisoGeneral, sinTipo);
        verificar(MNotificacion.contarNoLeidos(mezcla, Collections.<Integer>emptySet()) == 3,
                "Cuenta solo los avisos no leídos (ignora Noticia y Logro)");
        verificar(MNotificacion.contarNoLeidos(mezcla, Arrays.asList(3, 5)) == 1,
                "Descuenta los avisos ya marcados como leídos");
        verificar(MNotificacion.contarNoLeidos(mezcla, Arrays.asList(3, 4, 5)) == 0,
                "Devuelve 0 cuando todos los avisos fueron leídos");
        verificar("".equals(MNotificacion.textoDistintivo(0)), "Sin pendientes no muestra distintivo");
        verificar("2".equals(MNotificacion.textoDistintivo(2)), "Muestra cantidad exacta hasta 99");
        verificar("99+".equals(MNotificacion.textoDistintivo(120)), "Limita distintivo visual a 99+");

        System.out.println(comprobaciones + " comprobaciones de HU 9 (avisos y noticias) correctas");
    }
}
