package logneg;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;
import modelo.Vacante;

public final class ValidadorVacante {
    public static final ZoneId ZONA_VIGENCIA = ZoneId.of("America/Mexico_City");
    public static final String MENSAJE_VIGENCIA = "La vigencia debe ser posterior a la fecha de hoy.";
    public static final List<String> MODALIDADES = Collections.unmodifiableList(
            Arrays.asList("Presencial", "Híbrida", "Remota"));
    public static final List<String> JORNADAS = Collections.unmodifiableList(
            Arrays.asList("Tiempo completo", "Medio tiempo", "Por horas"));

    private static final Pattern SIMBOLOS_NO_PERMITIDOS
            = Pattern.compile("[^\\p{L}\\p{M}\\p{Nd}\\p{Zs}\\t\\r\\n.,;:¿?¡!()/%+–—'’\\-]");

    // Se revisan palabras completas, incluso si aparecen entre comas o dentro de una frase.
    private static final Pattern TEXTO_INCOMPRENSIBLE
            = Pattern.compile(
                    "(?<![\\p{L}\\p{M}\\p{N}])"
                    + "(?:(?iu:(\\p{L})\\1{5,})|\\p{Ll}{10,}\\p{Lu}{5,}|"
                    + "(?i:[bcdfghjklmnñpqrstvwxyz]{10,}))"
                    + "(?![\\p{L}\\p{M}\\p{N}])");

    private ValidadorVacante() {
    }

    public static void validarCampos(Vacante dato) {
        validarPuesto(dato.getPuesto());
        validarDescripcion(dato.getDescripcion());
        validarTexto("Ubicación", dato.getUbicacion(), 255, true);
        validarRequisitos(dato.getRequisitos(), dato.getIdVacante() == null);
        validarCondicionesLaborales(dato);
        validarVigencia(dato.getVigencia());
    }

    public static void validarVigencia(Date fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La vigencia es obligatoria.");
        }
        if (!esVigenciaValida(fecha)) {
            throw new IllegalArgumentException(MENSAJE_VIGENCIA);
        }
    }

    public static void validarCondicionesLaborales(Vacante dato) {
        if (!MODALIDADES.contains(dato.getModalidad())) {
            throw new IllegalArgumentException("Selecciona una modalidad válida.");
        }
        if (!JORNADAS.contains(dato.getJornada())) {
            throw new IllegalArgumentException("Selecciona una jornada válida.");
        }
        validarSalario(dato.getSalarioMensual());
    }

    public static void validarSalario(BigDecimal salario) {
        if (salario != null && (salario.signum() <= 0
                || salario.compareTo(new BigDecimal("9999999999.99")) > 0
                || salario.stripTrailingZeros().scale() > 2)) {
            throw new IllegalArgumentException("El salario mensual debe ser mayor que cero, con hasta dos decimales y no superar 9,999,999,999.99 MXN.");
        }
    }

    public static LocalDate primeraVigenciaPermitida() {
        return LocalDate.now(ZONA_VIGENCIA).plusDays(1);
    }

    public static boolean esVigenciaValida(Date fecha) {
        if (fecha == null) {
            return false;
        }
        LocalDate dia = Instant.ofEpochMilli(fecha.getTime()).atZone(ZONA_VIGENCIA).toLocalDate();
        return !dia.isBefore(primeraVigenciaPermitida());
    }

    public static void validarPuesto(String puesto) {
        validarTexto("Puesto", puesto, 255, true);
        if (!puesto.matches("[\\p{L}\\p{M} ]+") || !puesto.matches(".*\\p{L}.*")) {
            throw new IllegalArgumentException("Puesto: escribe solo letras y espacios. Puedes usar acentos.");
        }
    }

    public static void validarDescripcion(String descripcion) {
        validarTexto("Descripción", descripcion, 1000, true);
        validarCaracteres("Descripción", descripcion);
    }

    public static void validarRequisitos(String requisitos, boolean obligatorio) {
        validarTexto("Requisitos", requisitos, 255, obligatorio);
        validarCaracteres("Requisitos", requisitos);
    }

    private static void validarCaracteres(String campo, String texto) {
        if (texto != null && SIMBOLOS_NO_PERMITIDOS.matcher(texto).find()) {
            throw new IllegalArgumentException(campo
                    + ": usa letras, números y signos comunes de puntuación. Quita corchetes, etiquetas con # y otros símbolos especiales.");
        }
        if (texto != null && TEXTO_INCOMPRENSIBLE.matcher(texto).find()) {
            throw new IllegalArgumentException(campo
                    + ": escribe un texto comprensible relacionado con la vacante.");
        }
    }

    private static void validarTexto(String campo, String texto, int maximo, boolean obligatorio) {
        if (obligatorio && (texto == null || texto.matches("(?U)\\s*"))) {
            throw new IllegalArgumentException("Completa el campo " + campo + ".");
        }
        if (texto != null && texto.length() > maximo) {
            throw new IllegalArgumentException(campo + " admite hasta " + maximo + " caracteres.");
        }
    }

}
