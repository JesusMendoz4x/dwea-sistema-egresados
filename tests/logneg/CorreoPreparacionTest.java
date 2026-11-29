package logneg;

import java.util.Properties;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.internet.MimeMessage;

/** Solo prepara mensajes en memoria; no realiza conexiones ni envía correo. */
public class CorreoPreparacionTest {
    private static int comprobaciones;
    private static void verificar(boolean condicion, String motivo) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(motivo);
    }
    public static void main(String[] args) throws Exception {
        Properties propiedades = new Properties();
        propiedades.setProperty("mail.from", "sistema@example.com");
        Session sesion = Session.getInstance(propiedades);
        MimeMessage mensaje = MCorreo.preparar(sesion, "egresado@example.com", "Confirmación de cuenta", "Hola, José. Confirma tu registro.");
        verificar("sistema@example.com".equals(mensaje.getFrom()[0].toString()), "Usa el remitente de Payara");
        verificar(mensaje.getRecipients(Message.RecipientType.TO).length == 1, "Envía a un único destinatario");
        verificar("egresado@example.com".equals(mensaje.getRecipients(Message.RecipientType.TO)[0].toString()), "Conserva el destinatario indicado");
        verificar("Confirmación de cuenta".equals(mensaje.getSubject()), "Preserva el asunto con acentos");
        verificar("Hola, José. Confirma tu registro.".equals(mensaje.getContent()), "Preserva el contenido Unicode");
        verificar(mensaje.getSentDate() != null, "Incluye la fecha");
        try {
            MCorreo.preparar(sesion, "egresado@example.com", "Asunto\r\nBcc: otro@example.com", "Texto");
            throw new AssertionError("Debió rechazar cabeceras inyectadas");
        } catch (MessagingException esperado) { comprobaciones++; }
        try {
            MCorreo.preparar(Session.getInstance(new Properties()), "egresado@example.com", "Asunto", "Texto");
            throw new AssertionError("Debió exigir remitente configurado");
        } catch (MessagingException esperado) { comprobaciones++; }
        try {
            MCorreo.preparar(sesion, "sin-arroba", "Asunto", "Texto");
            throw new AssertionError("Debió rechazar un destinatario inválido");
        } catch (MessagingException esperado) { comprobaciones++; }
        System.out.println(comprobaciones + " comprobaciones de preparación de correo correctas; ningún envío realizado");
    }
}
