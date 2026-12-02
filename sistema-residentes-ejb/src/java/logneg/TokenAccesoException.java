package logneg;

import javax.ejb.ApplicationException;

/**
 * Los intentos fallidos deben conservarse en la base, no deshacerse por
 * rollback.
 */
@ApplicationException(rollback = false)
public class TokenAccesoException extends Exception {

    private static final long serialVersionUID = 1L;

    public TokenAccesoException(String mensaje) {
        super(mensaje);
    }
}
