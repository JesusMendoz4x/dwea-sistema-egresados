package logneg;

import java.io.IOException;
import java.io.Reader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;

/**
 * Lee la configuración del módulo EJB; conserva el archivo externo como
 * alternativa.
 */
final class ConfiguracionCorreo {

    private ConfiguracionCorreo() {
    }

    static Path ruta() {
        String configurada = System.getProperty("sistema.correo.config");
        return configurada == null || configurada.trim().isEmpty()
                ? Paths.get(System.getProperty("user.home"), ".config", "sistema-residentes", "correo.properties")
                : Paths.get(configurada);
    }

    static Session configurada() throws MessagingException {
        String externa = System.getProperty("sistema.correo.config");
        if (externa != null && !externa.trim().isEmpty()) {
            return cargar(ruta());
        }
        InputStream recurso = ConfiguracionCorreo.class.getResourceAsStream("/META-INF/correo.properties");
        if (recurso != null) {
            try (Reader lector = new InputStreamReader(recurso, StandardCharsets.UTF_8)) {
                Properties propiedades = new Properties();
                propiedades.load(lector);
                Session incluida = desdePropiedades(propiedades, true);
                if (incluida != null) {
                    return incluida;
                }
            } catch (IOException | IllegalArgumentException ex) {
                throw new MessagingException("No se pudo leer correo.properties del módulo EJB.");
            }
        }
        return cargar(ruta());
    }

    static Session cargar(Path ruta) throws MessagingException {
        Properties archivo = new Properties();
        if (Files.notExists(ruta)) {
            java.io.InputStream recurso = ConfiguracionCorreo.class.getClassLoader().getResourceAsStream("META-INF/correo.properties");
            if (recurso == null) {
                recurso = ConfiguracionCorreo.class.getClassLoader().getResourceAsStream("correo.properties");
            }
            if (recurso == null) {
                return null;
            }
            try (java.io.InputStream in = recurso; Reader lector = new java.io.InputStreamReader(in, StandardCharsets.UTF_8)) {
                archivo.load(lector);
            } catch (IOException | IllegalArgumentException ex) {
                throw new MessagingException("No se pudo leer el archivo de correo.");
            }
        } else {
            try (Reader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
                archivo.load(lector);
            } catch (IOException | IllegalArgumentException ex) {
                // No incluir la línea inválida ni el contenido del archivo en la excepción.
                throw new MessagingException("No se pudo leer el archivo local de correo.");
            }
        }
        return desdePropiedades(archivo, false);
    }

    static Session desdePropiedades(Properties archivo, boolean permitirVacio) throws MessagingException {
        final String usuario = archivo.getProperty("correo.usuario", "").trim().toLowerCase(Locale.ROOT);
        final String clave = archivo.getProperty("correo.clave", "").replace(" ", "");
        if (permitirVacio && usuario.isEmpty() && clave.isEmpty()) {
            return null;
        }
        if (!usuario.matches("[a-z0-9._%+-]+@gmail\\.com") || clave.isEmpty()) {
            throw new MessagingException("Completa correo.usuario y correo.clave en correo.properties.");
        }
        Properties smtp = new Properties();
        smtp.setProperty("mail.smtp.host", "smtp.gmail.com");
        smtp.setProperty("mail.smtp.port", "465");
        smtp.setProperty("mail.smtp.auth", "true");
        smtp.setProperty("mail.smtp.ssl.enable", "true");
        smtp.setProperty("mail.smtp.ssl.protocols", "TLSv1.2");
        smtp.setProperty("mail.smtp.ssl.checkserveridentity", "true");
        smtp.setProperty("mail.smtp.connectiontimeout", "10000");
        smtp.setProperty("mail.smtp.timeout", "10000");
        smtp.setProperty("mail.smtp.writetimeout", "10000");
        smtp.setProperty("mail.smtp.localhost", "localhost");
        smtp.setProperty("mail.smtp.user", usuario);
        smtp.setProperty("mail.from", usuario);
        smtp.setProperty("mail.debug", "false");
        return Session.getInstance(smtp, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(usuario, clave);
            }
        });
    }
}
