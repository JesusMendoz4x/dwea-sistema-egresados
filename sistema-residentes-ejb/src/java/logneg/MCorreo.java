package logneg;

import java.util.Date;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.naming.InitialContext;
import javax.naming.NamingException;

/**
 * Transporte de correo. Credenciales desde correo.properties o recurso JavaMail
 * de Payara.
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class MCorreo {

    public static final String RECURSO = "mail/Egresados";

    private Session sesion() throws NamingException, MessagingException {
        Session local = ConfiguracionCorreo.configurada();
        if (local != null) {
            return local;
        }
        // La búsqueda diferida permite desplegar la aplicación antes de configurar SMTP.
        InitialContext contexto = new InitialContext();
        try {
            return (Session) contexto.lookup(RECURSO);
        } finally {
            contexto.close();
        }
    }

    public void enviar(String destinatario, String asunto, String texto)
            throws MessagingException, NamingException {
        Session correo = sesion();
        MimeMessage mensaje = preparar(correo, destinatario, asunto, texto);
        Transport.send(mensaje);
    }

    static MimeMessage preparar(Session correo, String destinatario, String asunto, String texto)
            throws MessagingException {
        if (asunto == null || asunto.indexOf('\r') >= 0 || asunto.indexOf('\n') >= 0) {
            throw new MessagingException("El asunto del correo no es válido.");
        }
        String remitente = correo.getProperty("mail.from");
        if (remitente == null || remitente.trim().isEmpty()) {
            throw new MessagingException("Configura el remitente en correo.properties o en mail/Egresados de Payara.");
        }
        InternetAddress origen = new InternetAddress(remitente, true);
        origen.validate();
        InternetAddress destino = new InternetAddress(destinatario, true);
        destino.validate();
        MimeMessage mensaje = new MimeMessage(correo);
        mensaje.setFrom(origen);
        mensaje.setRecipient(Message.RecipientType.TO, destino);
        mensaje.setSubject(asunto, "UTF-8");
        mensaje.setText(texto == null ? "" : texto, "UTF-8");
        mensaje.setSentDate(new Date());
        return mensaje;
    }
}
