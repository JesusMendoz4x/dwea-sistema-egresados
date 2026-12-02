package logneg;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Datos por día o por mes; independiente de JSF y de PrimeFaces.
 */
public class PeriodoDashboard implements Serializable {

    private static final long serialVersionUID = 1L;
    private final LocalDate inicio;
    private final LocalDate fin;
    private final boolean mensual;
    private final Map<LocalDate, Long> publicaciones = new LinkedHashMap<>();
    private final Map<LocalDate, Long> alcance = new LinkedHashMap<>();
    private final Map<LocalDate, Long> visualizacionesPorPeriodo = new LinkedHashMap<>();
    private long egresadosAlcanzados;
    private long visualizaciones;

    public PeriodoDashboard(LocalDate inicio, LocalDate fin) {
        validar(inicio, fin);
        this.inicio = inicio;
        this.fin = fin;
        mensual = ChronoUnit.DAYS.between(inicio, fin) > 61;
        for (LocalDate fecha = clave(inicio); !fecha.isAfter(fin);
                fecha = mensual ? fecha.plusMonths(1) : fecha.plusDays(1)) {
            publicaciones.put(fecha, 0L);
            alcance.put(fecha, 0L);
            visualizacionesPorPeriodo.put(fecha, 0L);
        }
    }

    public static void validar(LocalDate inicio, LocalDate fin) {
        if (inicio == null || fin == null) {
            throw new IllegalArgumentException("Selecciona ambas fechas.");
        }
        if (inicio.isAfter(fin)) {
            throw new IllegalArgumentException("La fecha inicial debe ser anterior o igual a la final.");
        }
        validarFechaHastaHoy(fin, "Fecha final");
        if (ChronoUnit.YEARS.between(inicio, fin) >= 10) {
            throw new IllegalArgumentException("Selecciona un periodo menor a diez años.");
        }
    }

    public static void validarFechaHastaHoy(LocalDate fecha, String campo) {
        if (fecha.isAfter(LocalDate.now(MVacante.ZONA_VIGENCIA))) {
            throw new IllegalArgumentException(campo + ": selecciona hoy o una fecha anterior.");
        }
    }

    public LocalDate clave(LocalDate fecha) {
        return mensual ? fecha.withDayOfMonth(1) : fecha;
    }

    public void agregarPublicacion(LocalDate fecha) {
        if (!fecha.isBefore(inicio) && !fecha.isAfter(fin)) {
            publicaciones.merge(clave(fecha), 1L, Long::sum);
        }
    }

    public void agregarAlcance(LocalDate fecha, long usuarios) {
        if (alcance.containsKey(clave(fecha))) {
            alcance.put(clave(fecha), usuarios);
        }
    }

    public void agregarVisualizaciones(LocalDate fecha, long cantidad) {
        if (visualizacionesPorPeriodo.containsKey(clave(fecha))) {
            visualizacionesPorPeriodo.put(clave(fecha), cantidad);
        }
    }

    public Map<LocalDate, Long> getVisualizacionesPorPeriodo() {
        return Collections.unmodifiableMap(visualizacionesPorPeriodo);
    }

    public long getTotalPublicadas() {
        return publicaciones.values().stream().mapToLong(Long::longValue).sum();
    }

    public Map<LocalDate, Long> getPublicaciones() {
        return Collections.unmodifiableMap(publicaciones);
    }

    public Map<LocalDate, Long> getAlcance() {
        return Collections.unmodifiableMap(alcance);
    }

    public boolean isMensual() {
        return mensual;
    }

    public long getEgresadosAlcanzados() {
        return egresadosAlcanzados;
    }

    public void setEgresadosAlcanzados(long valor) {
        egresadosAlcanzados = valor;
    }

    public long getVisualizaciones() {
        return visualizaciones;
    }

    public void setVisualizaciones(long valor) {
        visualizaciones = valor;
    }
}
