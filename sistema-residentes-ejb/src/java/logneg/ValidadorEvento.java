package logneg;

import java.util.Date;

public final class ValidadorEvento {
    private ValidadorEvento() {
    }

    public static String validarTitulo(String valor) {
        return ValidadorFormulario.textoObligatorio(valor, "Título", 255);
    }

    public static void validarDescripcion(String valor) {
        ValidadorFormulario.validarLongitud(valor, "Descripción", 1000);
    }

    public static String validarSede(String valor) {
        return ValidadorFormulario.textoObligatorio(valor, "Sede", 255);
    }

    public static void validarFecha(Date valor) {
        if (valor == null) throw new IllegalArgumentException("Selecciona la fecha y hora del evento.");
        FechaPublicacion.validar(valor);
    }
}
