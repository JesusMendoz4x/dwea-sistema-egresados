import java.util.*;
import logneg.MInteraccionPublicacion;
import logneg.MNotificacion;
import modelo.Evento;
import modelo.Notificacion;

/** Verifica reglas de HU 10 (reacciones y comentarios) y HU 11 (búsqueda por relevancia) sin Payara ni MySQL. */
public class InteraccionPublicacionTest {
    private static int comprobaciones;

    private static void verificar(boolean condicion, String mensaje) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static Notificacion pub(int id, String tipo, String titulo, String cuerpo, long tiempo) {
        Notificacion n = new Notificacion(id);
        n.setTipo(tipo);
        n.setAlcance(MNotificacion.ALCANCE_TODOS);
        n.setTitulo(titulo);
        n.setCuerpo(cuerpo);
        n.setFechaEmision(new Date(tiempo));
        return n;
    }

    public static void main(String[] args) {
        // 1. Validación de tipos de reacción (HU 10)
        for (String tipo : MInteraccionPublicacion.REACCIONES) {
            verificar(tipo.equals(MInteraccionPublicacion.validarTipoReaccion(" " + tipo + " ")),
                    "Debe aceptar reacción válida: " + tipo);
        }
        try {
            MInteraccionPublicacion.validarTipoReaccion("Invalida");
            throw new AssertionError("Debió rechazar reacción desconocida");
        } catch (IllegalArgumentException esperado) { comprobaciones++; }

        // 2. Validación de comentarios (HU 10)
        verificar("Excelente noticia".equals(MInteraccionPublicacion.validarComentario("  Excelente noticia  ")),
                "Debe recortar espacios del comentario");
        try {
            MInteraccionPublicacion.validarComentario("   ");
            throw new AssertionError("Debió rechazar comentario vacío");
        } catch (IllegalArgumentException esperado) { comprobaciones++; }
        char[] largo = new char[501];
        Arrays.fill(largo, 'x');
        try {
            MInteraccionPublicacion.validarComentario(new String(largo));
            throw new AssertionError("Debió rechazar comentario > 500 caracteres");
        } catch (IllegalArgumentException esperado) { comprobaciones++; }

        // 3. Búsqueda por palabras clave sin acentos y orden por relevancia (HU 11)
        Notificacion enCuerpo = pub(1, "Noticia", "Boletín semestral",
                "Conoce las becas de posgrado para egresados en tecnología.", 2000L);
        Notificacion enTitulo = pub(2, "Aviso", "Becas de posgrado 2026",
                "Consulta los requisitos y fechas en vinculación.", 1000L);
        Notificacion logro = pub(3, "Logro", "Premio nacional de innovación",
                "Egresados del ITO obtienen primer lugar nacional.", 3000L);

        List<Notificacion> lista = Arrays.asList(enCuerpo, enTitulo, logro);

        List<Notificacion> resBecas = MInteraccionPublicacion.buscarPorRelevancia(lista, "becas posgrado", "");
        verificar(resBecas.size() == 2, "Debe encontrar 2 publicaciones con 'becas posgrado'");
        verificar(resBecas.get(0).getIdNotificacion().equals(2),
                "Coincidencia exacta en título debe aparecer primero por relevancia");

        List<Notificacion> resAcento = MInteraccionPublicacion.buscarPorRelevancia(lista, "tecnologia", "");
        verificar(resAcento.size() == 1 && resAcento.get(0).getIdNotificacion().equals(1),
                "Debe ignorar acentos al buscar");

        List<Notificacion> resTipo = MInteraccionPublicacion.buscarPorRelevancia(lista, "", "Logro");
        verificar(resTipo.size() == 1 && resTipo.get(0).getIdNotificacion().equals(3),
                "Debe filtrar por tipo Logro");

        List<Notificacion> resVacio = MInteraccionPublicacion.buscarPorRelevancia(lista, "palabra_que_no_existe", "");
        verificar(resVacio.isEmpty(), "Sin coincidencias debe devolver lista vacía");

        // 4. Búsqueda en eventos próximos (HU 11)
        Evento ev1 = new Evento();
        ev1.setIdEvento(1);
        ev1.setTitulo("Feria de empleo 2026");
        ev1.setTipo("Feria de empleo");
        ev1.setSede("Auditorio ITO");
        ev1.setDescripcion("Empresas regionales contratando.");
        ev1.setFecha(new Date(5000L));

        Evento ev2 = new Evento();
        ev2.setIdEvento(2);
        ev2.setTitulo("Taller de currículum");
        ev2.setTipo("Taller");
        ev2.setSede("Sala B");
        ev2.setDescripcion("Prepárate para la feria de empleo.");
        ev2.setFecha(new Date(4000L));

        List<Evento> evRes = MInteraccionPublicacion.buscarEventosPorRelevancia(
                Arrays.asList(ev2, ev1), "feria empleo");
        verificar(evRes.size() == 2 && evRes.get(0).getIdEvento().equals(1),
                "El evento con coincidencia en el título debe rankear primero");

        System.out.println(comprobaciones + " comprobaciones de HU 10 y HU 11 correctas");
    }
}
