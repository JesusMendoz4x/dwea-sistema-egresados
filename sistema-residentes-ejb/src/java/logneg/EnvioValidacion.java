package logneg;

import java.util.logging.Logger;
import javax.ejb.Asynchronous;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

/**
 * Envía en segundo plano los correos del resultado de validación (HU5).
 */
@Stateless
public class EnvioValidacion {

    @EJB
    private MCorreo correo;

    @Asynchronous
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public void enviar(String destinatario, String asunto, String texto) {
        try {
            correo.enviar(destinatario, asunto, texto);
        } catch (Exception ex) {
            // No registrar el destinatario ni el contenido del mensaje.
            Logger.getLogger(getClass().getName()).warning(
                    "No se pudo enviar el aviso de validación ("
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage() + ").");
        }
    }
}
