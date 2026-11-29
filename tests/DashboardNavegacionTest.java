import CDI.ADashboard;
import java.util.Date;

/** Verifica la selección y los límites del dashboard sin JSF ni acceso a la base. */
public class DashboardNavegacionTest {
    private static int comprobaciones;
    private static void verificar(boolean condicion, String mensaje) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(mensaje);
    }
    public static void main(String[] args) {
        ADashboard dashboard = new ADashboard();
        verificar("resumen".equals(dashboard.getTarjetaActual()), "Abre solo el resumen");
        verificar(dashboard.getTotalTarjetas() == 1 && !dashboard.isMostrarFechas(), "El resumen no usa el rango");
        verificar(!dashboard.isHayAnterior() && !dashboard.isHaySiguiente(), "Una consulta no permite navegar");
        dashboard.setConsulta("todos");
        dashboard.cambiarConsulta();
        verificar(dashboard.getTotalTarjetas() == 5 && dashboard.getNumeroTarjeta() == 1, "Todos incluye cinco tarjetas");
        dashboard.anteriorTarjeta();
        verificar(dashboard.getNumeroTarjeta() == 1, "No retrocede antes del inicio");
        Date fechaPendiente = new Date();
        dashboard.setDesde(fechaPendiente);
        String[] esperadas = {"publicaciones", "alcance", "modalidades", "detalle"};
        for (String esperada : esperadas) {
            dashboard.siguienteTarjeta();
            verificar(esperada.equals(dashboard.getTarjetaActual()), "Orden de tarjeta: " + esperada);
        }
        verificar(!dashboard.isHaySiguiente() && dashboard.isHayAnterior(), "Deshabilita avanzar al final");
        dashboard.siguienteTarjeta();
        verificar(dashboard.getNumeroTarjeta() == 5, "No sale del límite superior");
        dashboard.anteriorTarjeta();
        verificar("modalidades".equals(dashboard.getTarjetaActual()) && !dashboard.isMostrarFechas(), "Modalidades no filtra totales por fecha");
        verificar("anterior".equals(dashboard.getDireccionTarjeta()), "La transición responde a la dirección");
        verificar(fechaPendiente.equals(dashboard.getDesde()), "Navegar no cambia el rango ni exige validarlo");
        dashboard.setConsulta("alcance");
        dashboard.cambiarConsulta();
        verificar("alcance".equals(dashboard.getTarjetaActual()) && dashboard.isMostrarFechas(), "Selección directa de una consulta temporal");
        verificar(dashboard.getTotalTarjetas() == 1 && !dashboard.isHaySiguiente(), "Una consulta filtra el resto");
        dashboard.setConsulta("todos");
        dashboard.cambiarConsulta();
        verificar(dashboard.getNumeroTarjeta() == 1 && "resumen".equals(dashboard.getTarjetaActual()), "Cambiar selección reinicia el recorrido");
        try {
            dashboard.setConsulta("consulta-inexistente");
            throw new AssertionError("Debió rechazar una selección desconocida");
        } catch (IllegalArgumentException esperado) { comprobaciones++; }
        System.out.println(comprobaciones + " comprobaciones de navegación correctas");
    }
}
