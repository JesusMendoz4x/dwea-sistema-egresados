package logneg;

import java.util.regex.Pattern;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;

/** Reglas de texto compartidas por los formularios y los servicios. */
public final class ValidadorFormulario {
    private static final Pattern CORREO = Pattern.compile(
            "[^\\s@]+@[^\\s@]+\\.[^\\s@]+", Pattern.UNICODE_CHARACTER_CLASS);

    private ValidadorFormulario() {
    }

    public static void validarLongitud(String valor, String campo, int maximo) {
        if (valor != null && valor.length() > maximo) {
            throw new IllegalArgumentException(campo + ": escribe hasta " + maximo + " caracteres.");
        }
    }

    public static String textoObligatorio(String valor, String campo, int maximo) {
        if (valor == null || valor.matches("(?U)\\s*")) {
            throw new IllegalArgumentException(campo + ": escribe un valor que no sea solo espacios.");
        }
        validarLongitud(valor, campo, maximo);
        return valor.trim();
    }

    public static void validarCorreo(String correo) {
        if (correo != null && !correo.trim().isEmpty()
                && !correoValido(correo.trim())) {
            throw new IllegalArgumentException("Escribe un correo electrónico válido, por ejemplo nombre@ejemplo.com.");
        }
    }

    static boolean correoValido(String correo) {
        if (!CORREO.matcher(correo).matches()) {
            return false;
        }
        try {
            InternetAddress direccion = new InternetAddress(correo, true);
            direccion.validate();
            return correo.equals(direccion.getAddress()) && direccion.getPersonal() == null;
        } catch (AddressException ex) {
            return false;
        }
    }

}
