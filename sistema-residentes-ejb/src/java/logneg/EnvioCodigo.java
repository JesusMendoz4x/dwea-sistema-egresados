package logneg;

import java.util.logging.Logger;
import javax.ejb.*;

@Stateless
public class EnvioCodigo {
    @EJB private MCorreo correo;
    @Asynchronous
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public void enviar(CorreoCodigo evento) {
        boolean confirmar = MTokensAcceso.CONFIRMAR.equals(evento.getTipo());
        String asunto = confirmar ? "Confirma tu cuenta de egresado" : "Recuperación de contraseña";
        String mensaje = (confirmar ? "Para confirmar tu correo" : "Para cambiar tu contraseña")
                + ", ingresa este código en el sistema: " + evento.getCodigo()
                + "\n\nEl código vence en 10 minutos y solo puede utilizarse una vez."
                + "\nSi no solicitaste esta operación, ignora este mensaje.";
        try { correo.enviar(evento.getCorreo(), asunto, mensaje); }
        catch (Exception ex) {
            // Evita imprimir destinatario, contraseña SMTP, mensaje o código en logs.
            Logger.getLogger(getClass().getName()).warning("No se pudo enviar un código de acceso (" + ex.getClass().getSimpleName() + ": " + ex.getMessage() + "). Revisa la configuración SMTP y solicita un reenvío.");
        }
    }
}
