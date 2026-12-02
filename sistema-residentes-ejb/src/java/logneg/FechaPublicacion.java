package logneg;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;

/**
 * Día local que se aplica a las fechas de publicación.
 */
public final class FechaPublicacion {

    public static final String MENSAJE = "Selecciona una fecha de hoy o posterior.";

    private FechaPublicacion() {
    }

    public static Date inicioDeHoy() {
        return Date.from(hoy().atStartOfDay(MVacante.ZONA_VIGENCIA).toInstant());
    }

    public static void validar(Date fecha) {
        if (fecha != null && Instant.ofEpochMilli(fecha.getTime())
                .atZone(MVacante.ZONA_VIGENCIA).toLocalDate().isBefore(hoy())) {
            throw new IllegalArgumentException(MENSAJE);
        }
    }

    private static LocalDate hoy() {
        return LocalDate.now(MVacante.ZONA_VIGENCIA);
    }
}
