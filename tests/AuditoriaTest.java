import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import logneg.MAuditoria;
import modelo.Auditoria;
import modelo.Usuario;

/** Pruebas unitarias de HU 19: Historial de auditoría (construcción y filtrado). */
public class AuditoriaTest {

    private static int comprobaciones = 0;

    private static void asegurar(boolean condicion, String mensaje) {
        comprobaciones++;
        if (!condicion) {
            throw new AssertionError("Falló: " + mensaje);
        }
    }

    private static Usuario usuario(int id, String nombre, String rol) {
        Usuario u = new Usuario(id);
        u.setNombre(nombre);
        u.setRol(rol);
        return u;
    }

    private static Date fecha(int anio, int mes, int dia, int hora) {
        return Date.from(LocalDate.of(anio, mes, dia)
                .atTime(hora, 15)
                .atZone(MAuditoria.ZONA)
                .toInstant());
    }

    public static void main(String[] args) {
        Usuario admin = usuario(1, "Admin Principal", "Administrador");
        Usuario vinc = usuario(2, "Laura Vinculación", "Vinculación");

        Auditoria r1 = MAuditoria.construirRegistro(admin, admin.getNombre(), admin.getRol(),
                MAuditoria.CATEGORIA_VALIDACION, "Aprobación de registro", "Egresado", 10,
                "Se aprobó el registro de acceso de Ana Pérez.", fecha(2026, 11, 20, 9));
        Auditoria r2 = MAuditoria.construirRegistro(vinc, vinc.getNombre(), vinc.getRol(),
                MAuditoria.CATEGORIA_PUBLICACION, "Publicación de vacante", "Vacante", 22,
                "Se publicó la vacante «Desarrollador Java» en Empresa Ejemplo.", fecha(2026, 11, 25, 14));
        Auditoria r3 = MAuditoria.construirRegistro(admin, admin.getNombre(), admin.getRol(),
                MAuditoria.CATEGORIA_CAMBIO_ROL, "Cambio de rol de usuario", "Usuario", 5,
                "Se cambió el rol de Carlos López de «Egresado» a «Vinculación».", fecha(2026, 11, 29, 18));

        asegurar("Admin Principal".equals(r1.getNombreUsuario()), "Debe conservar nombre del usuario");
        asegurar("Administrador".equals(r1.getRolUsuario()), "Debe conservar rol del usuario");
        asegurar(MAuditoria.CATEGORIA_CAMBIO_ROL.equals(r3.getCategoria()), "Debe asignar categoría Cambio de rol");

        // Construcción con valores nulos/largos
        StringBuilder largo = new StringBuilder();
        for (int i = 0; i < 1200; i++) largo.append('x');
        Auditoria sanitizado = MAuditoria.construirRegistro(null, "  ", null, null, null, null, null,
                largo.toString(), null);
        asegurar("Sistema".equals(sanitizado.getNombreUsuario()), "Nombre vacío debe usar 'Sistema'");
        asegurar(sanitizado.getDetalle().length() == 1000, "Detalle largo debe recortarse a 1000 caracteres");
        asegurar(sanitizado.getFecha() != null, "Fecha nula debe inicializarse");

        List<Auditoria> todos = Arrays.asList(r3, r2, r1);

        // Sin filtros
        asegurar(MAuditoria.filtrar(todos, null, "", null, null, "").size() == 3,
                "Sin filtros debe devolver todos los registros");

        // Filtro por usuario
        List<Auditoria> deAdmin = MAuditoria.filtrar(todos, 1, "", null, null, "");
        asegurar(deAdmin.size() == 2, "Filtro por usuario admin debe devolver 2 registros");
        List<Auditoria> deVinc = MAuditoria.filtrar(todos, 2, "", null, null, "");
        asegurar(deVinc.size() == 1 && deVinc.get(0) == r2, "Filtro por usuario vinculación debe devolver 1 registro");

        // Filtro por categoría
        List<Auditoria> cambiosRol = MAuditoria.filtrar(todos, null, MAuditoria.CATEGORIA_CAMBIO_ROL, null, null, "");
        asegurar(cambiosRol.size() == 1 && cambiosRol.get(0) == r3, "Filtro por categoría Cambio de rol");

        // Filtro por rango de fechas (inclusivo en ambos extremos)
        List<Auditoria> rango = MAuditoria.filtrar(todos, null, "", fecha(2026, 11, 21, 0), fecha(2026, 11, 29, 0), "");
        asegurar(rango.size() == 2, "Rango 21..29 nov debe incluir 25 y 29 nov (inclusivo todo el día)");

        List<Auditoria> unDia = MAuditoria.filtrar(todos, null, "", fecha(2026, 11, 25, 0), fecha(2026, 11, 25, 0), "");
        asegurar(unDia.size() == 1 && unDia.get(0) == r2, "Filtro de un solo día debe coincidir con r2");

        // Filtro por texto (insensible a acentos y mayúsculas)
        List<Auditoria> porTexto = MAuditoria.filtrar(todos, null, "", null, null, "aprobacion");
        asegurar(porTexto.size() == 1 && porTexto.get(0) == r1, "Búsqueda sin acento debe encontrar 'Aprobación'");

        // Combinación usuario + texto
        List<Auditoria> combinado = MAuditoria.filtrar(todos, 1, MAuditoria.CATEGORIA_CAMBIO_ROL, null, null, "carlos");
        asegurar(combinado.size() == 1 && combinado.get(0) == r3, "Filtro combinado usuario + categoría + texto");

        System.out.println("Auditoría (HU 19): " + comprobaciones + " comprobaciones correctas.");
    }
}
