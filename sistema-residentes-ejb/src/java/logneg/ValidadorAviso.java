package logneg;

import java.util.Date;

public final class ValidadorAviso {
    private ValidadorAviso() {
    }

    public static String validarTitulo(String valor) {
        return ValidadorFormulario.textoObligatorio(valor, "Título", 255);
    }

    public static String validarContenido(String valor) {
        return ValidadorFormulario.textoObligatorio(valor, "Contenido", 1000);
    }

    public static void validarFecha(Date valor) {
        FechaPublicacion.validar(valor);
    }
}
