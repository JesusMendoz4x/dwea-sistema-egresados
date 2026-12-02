package logneg;

import dao.CuentaAccesoFacade;
import dao.EgresadoFacade;
import dao.UsuarioFacade;
import java.time.Year;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import modelo.CuentaAcceso;
import modelo.Egresado;
import modelo.Usuario;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class MRegistroEgresado {

    private static final Pattern CORREO = Pattern.compile(
            "[^\\s@]+@[^\\s@]+\\.[^\\s@]+", Pattern.UNICODE_CHARACTER_CLASS);
    @EJB
    private UsuarioFacade usuarios;
    @EJB
    private EgresadoFacade egresados;
    @EJB
    private CuentaAccesoFacade cuentas;
    @EJB
    private MCatalogo catalogos;
    @EJB
    private MTokensAcceso tokens;

    private static boolean correoValido(String correo) {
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

    public boolean isDisponible() {
        return usuarios.tieneIndiceCorreoUnico() && tokens.isDisponible();
    }

    public void registrar(String nombre, String correo, String carrera, Integer anio,
            String clave, String confirmacion) throws RegistroEgresadoException {
        nombre = nombre == null ? "" : nombre.trim();
        correo = correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
        if (nombre.matches("(?U)\\s*") || nombre.length() > 255) {
            throw new RegistroEgresadoException("Escribe tu nombre, con un máximo de 255 caracteres.");
        }
        if (correo.length() > 255 || !correoValido(correo)) {
            throw new RegistroEgresadoException("Escribe un correo electrónico válido.");
        }
        if (anio == null || anio < 1900 || anio > Year.now(MVacante.ZONA_VIGENCIA).getValue()) {
            throw new RegistroEgresadoException("Selecciona un año de egreso válido, hasta el año actual.");
        }
        if (clave == null || clave.length() < 10 || clave.length() > 128) {
            throw new RegistroEgresadoException("La contraseña debe tener entre 10 y 128 caracteres.");
        }
        if (!clave.equals(confirmacion)) {
            throw new RegistroEgresadoException("Las contraseñas no coinciden.");
        }
        try {
            catalogos.validar("carreras", carrera);
        } catch (IllegalArgumentException ex) {
            throw new RegistroEgresadoException("Selecciona una carrera disponible.");
        }
        if (!isDisponible()) {
            throw new RegistroEgresadoException("El registro no está disponible en este momento. Contacta a administración.");
        }
        if (usuarios.existeCorreoNormalizado(correo)) {
            throw new RegistroEgresadoException("El correo ya está registrado. Inicia sesión con tu cuenta.");
        }

        // El cliente nunca proporciona el rol, estado ni identificadores de otra cuenta.
        // Queda Pendiente: primero confirma el código y después un directivo aprueba el registro.
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setRol("Egresado");
        usuario.setEstado("Pendiente");
        usuario.setCarrera(carrera);
        usuario.setAñoEgreso(anio);
        Egresado perfil = new Egresado();
        perfil.setIdUsuario(usuario);
        perfil.setCarrera(carrera);
        perfil.setAñoEgreso(anio);
        perfil.setEstadoValidacion(MEgresado.VALIDACION_SIN_ENVIAR);
        CuentaAcceso cuenta = new CuentaAcceso();
        cuenta.setUsuario(usuario);
        cuenta.setHashClave(MAcceso.hash(clave));
        cuenta.setCorreoConfirmado(false);
        try {
            usuarios.create(usuario);
            egresados.create(perfil);
            cuentas.create(cuenta);
            tokens.emitirConfirmacion(cuenta);
            usuarios.sincronizar();
        } catch (RuntimeException ex) {
            for (Throwable causa = ex; causa != null; causa = causa.getCause()) {
                if (causa.getMessage() != null && causa.getMessage().contains("uk_usuario_correo_normalizado")) {
                    throw new RegistroEgresadoException("El correo ya está registrado. Inicia sesión con tu cuenta.", ex);
                }
            }
            throw new RegistroEgresadoException("No se pudo crear la cuenta. Intenta de nuevo en unos minutos.", ex);
        }
    }
}
