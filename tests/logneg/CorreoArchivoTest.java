package logneg;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;

/** Usa credenciales ficticias en archivos temporales; no realiza conexiones. */
public class CorreoArchivoTest {
    private static int comprobaciones;
    private static void verificar(boolean condicion, String mensaje) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(mensaje);
    }
    public static void main(String[] args) throws Exception {
        Path carpeta = Files.createTempDirectory("correo-config-prueba-");
        Path archivo = carpeta.resolve("correo.properties");
        try {
            verificar(ConfiguracionCorreo.cargar(archivo) == null, "Un archivo ausente permite la alternativa JNDI");
            Files.write(archivo, "correo.usuario=PRUEBA@GMAIL.COM\ncorreo.clave=abcd efgh ijkl mnop\n".getBytes(StandardCharsets.UTF_8));
            Session sesion = ConfiguracionCorreo.cargar(archivo);
            verificar("prueba@gmail.com".equals(sesion.getProperty("mail.from")), "Normaliza el remitente");
            verificar("smtp.gmail.com".equals(sesion.getProperty("mail.smtp.host")), "Usa el host Gmail");
            verificar("587".equals(sesion.getProperty("mail.smtp.port")), "Usa el puerto STARTTLS");
            verificar("true".equals(sesion.getProperty("mail.smtp.starttls.required")), "Exige TLS");
            verificar("true".equals(sesion.getProperty("mail.smtp.ssl.checkserveridentity")), "Verifica el certificado del servidor");
            verificar(sesion.getProperty("correo.clave") == null && sesion.getProperty("mail.smtp.password") == null,
                    "La clave se mantiene en el autenticador, fuera de las propiedades compartidas de la sesión");
            PasswordAuthentication credencial = sesion.requestPasswordAuthentication(null, 587, "smtp", null, "prueba@gmail.com");
            verificar("abcdefghijklmnop".equals(credencial.getPassword()), "Acepta los espacios de agrupación de la clave de aplicación");
            Files.write(archivo, "correo.usuario=\ncorreo.clave=\n".getBytes(StandardCharsets.UTF_8));
            try { ConfiguracionCorreo.cargar(archivo); throw new AssertionError("Debió rechazar archivo incompleto"); }
            catch (MessagingException esperado) { comprobaciones++; }
            Files.write(archivo, "correo.usuario=prueba@gmail.com\ncorreo.clave=\\uZZZZ\n".getBytes(StandardCharsets.UTF_8));
            try { ConfiguracionCorreo.cargar(archivo); throw new AssertionError("Debió rechazar un archivo inválido"); }
            catch (MessagingException esperado) {
                verificar(!esperado.getMessage().contains("ZZZZ") && esperado.getCause() == null,
                        "Un error de lectura no revela el contenido del archivo privado");
            }
            java.util.Properties vacias = new java.util.Properties();
            verificar(ConfiguracionCorreo.desdePropiedades(vacias, true) == null,
                    "El archivo vacío del EJB permite mantener la configuración privada anterior");
            vacias.setProperty("correo.usuario", "ejemplo@gmail.com");
            try { ConfiguracionCorreo.desdePropiedades(vacias, true); throw new AssertionError("Debió rechazar archivo del EJB incompleto"); }
            catch (MessagingException esperado) { comprobaciones++; }
            vacias.setProperty("correo.clave", "abcd efgh ijkl mnop");
            verificar("ejemplo@gmail.com".equals(ConfiguracionCorreo.desdePropiedades(vacias, true).getProperty("mail.from")),
                    "Acepta la configuración completa compartible en el módulo EJB");
            System.out.println(comprobaciones + " comprobaciones de configuración local correctas; ningún envío realizado");
        } finally { Files.deleteIfExists(archivo); Files.deleteIfExists(carpeta); }
    }
}
