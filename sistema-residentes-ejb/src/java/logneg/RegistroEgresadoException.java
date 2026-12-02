package logneg;

import javax.ejb.ApplicationException;

/**
 * Los errores del registro revierten también las escrituras ya realizadas.
 */
@ApplicationException(rollback = true)
public class RegistroEgresadoException extends Exception {

    private static final long serialVersionUID = 1L;

    public RegistroEgresadoException(String mensaje) {
        super(mensaje);
    }

    public RegistroEgresadoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
