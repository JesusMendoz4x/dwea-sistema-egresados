import java.time.LocalDate;
import logneg.MVacante;
import logneg.PeriodoDashboard;

/** Pruebas de rangos y agregación sin Payara ni MySQL. */
public class DashboardPeriodoTest {
    static int comprobaciones;
    static void verificar(boolean condicion, String mensaje) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(mensaje);
    }
    static void rechazar(LocalDate desde, LocalDate hasta) {
        try { new PeriodoDashboard(desde, hasta); }
        catch (IllegalArgumentException esperado) { comprobaciones++; return; }
        throw new AssertionError("El rango debía rechazarse");
    }
    public static void main(String[] args) {
        LocalDate inicio = LocalDate.of(2024, 2, 28), fin = LocalDate.of(2024, 3, 1);
        PeriodoDashboard diario = new PeriodoDashboard(inicio, fin);
        verificar(diario.getPublicaciones().size() == 3, "Debe incluir el 29 de febrero y ambos extremos");
        verificar(diario.getTotalPublicadas() == 0, "Un rango vacío de datos empieza en cero");
        diario.agregarPublicacion(inicio);
        diario.agregarPublicacion(fin);
        diario.agregarPublicacion(fin);
        diario.agregarPublicacion(inicio.minusDays(1));
        diario.agregarPublicacion(fin.plusDays(1));
        verificar(diario.getTotalPublicadas() == 3, "Cuenta ambos extremos y excluye fechas externas");
        verificar(diario.getPublicaciones().get(inicio.plusDays(1)) == 0, "Conserva días sin actividad");
        PeriodoDashboard unDia = new PeriodoDashboard(fin, fin);
        verificar(unDia.getPublicaciones().size() == 1, "Un día es un periodo válido");
        PeriodoDashboard mensual = new PeriodoDashboard(LocalDate.of(2023, 12, 20), LocalDate.of(2024, 3, 5));
        verificar(mensual.isMensual(), "Agrupa periodos largos por mes");
        verificar(mensual.getPublicaciones().size() == 4, "Incluye meses parciales y cambio de año");
        mensual.agregarPublicacion(LocalDate.of(2023, 12, 20));
        mensual.agregarPublicacion(LocalDate.of(2024, 3, 5));
        verificar(mensual.getTotalPublicadas() == 2, "No pierde los extremos en agrupación mensual");
        mensual.agregarAlcance(LocalDate.of(2024, 3, 2), 4);
        mensual.agregarAlcance(LocalDate.of(2024, 2, 2), 4);
        mensual.setEgresadosAlcanzados(6);
        verificar(mensual.getAlcance().get(LocalDate.of(2024, 3, 1)) == 4, "Agrupa alcance por mes");
        verificar(mensual.getEgresadosAlcanzados() == 6, "El alcance total es independiente de la suma de intervalos");
        verificar(!new PeriodoDashboard(fin.minusDays(61), fin).isMensual(), "62 días usan intervalos diarios");
        verificar(new PeriodoDashboard(fin.minusDays(62), fin).isMensual(), "63 días usan intervalos mensuales");
        verificar(diario.getVisualizacionesPorPeriodo().get(inicio.plusDays(1)) == 0,
                "Completa con cero las visualizaciones de días sin actividad");
        diario.agregarVisualizaciones(fin, 9);
        verificar(diario.getVisualizacionesPorPeriodo().get(fin) == 9,
                "Las visualizaciones conservan su propio valor, distinto de publicaciones y alcance");
        mensual.agregarVisualizaciones(LocalDate.of(2024, 3, 2), 25);
        verificar(mensual.getVisualizacionesPorPeriodo().get(LocalDate.of(2024, 3, 1)) == 25,
                "Asigna el conteo de visualizaciones al intervalo mensual correcto");
        verificar(mensual.getAlcance().get(LocalDate.of(2024, 3, 1)) == 4,
                "Agregar visualizaciones no altera los egresados únicos");
        rechazar(null, fin);
        rechazar(inicio, null);
        rechazar(fin, inicio);
        rechazar(inicio, LocalDate.now(MVacante.ZONA_VIGENCIA).plusDays(1));
        rechazar(LocalDate.of(2000, 1, 1), LocalDate.of(2010, 1, 1));
        System.out.println(comprobaciones + " comprobaciones correctas");
    }
}
