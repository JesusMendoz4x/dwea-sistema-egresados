package logneg;

import dao.CuentaAccesoFacade;
import dao.TokenAccesoFacade;
import java.time.Clock;
import java.util.Date;
import java.util.Locale;
import javax.ejb.*;
import javax.enterprise.event.Event;
import javax.inject.Inject;
import modelo.CuentaAcceso;
import modelo.TokenAcceso;

@Stateless
public class MTokensAcceso {

    public static final String CONFIRMAR = "CONFIRMAR_CORREO";
    public static final String RECUPERAR = "RECUPERAR_CLAVE";
    private static final long MINUTO = 60000L;
    @EJB
    private CuentaAccesoFacade cuentas;
    @EJB
    private TokenAccesoFacade tokens;
    @Inject
    private Event<CorreoCodigo> eventos;
    private Clock reloj = Clock.systemUTC();

    public boolean isDisponible() {
        return tokens.esquemaDisponible();
    }

    public void emitirConfirmacion(CuentaAcceso cuenta) {
        emitir(cuenta, CONFIRMAR);
    }

    public void solicitar(String correo, String tipo) throws TokenAccesoException {
        validarTipo(tipo);
        if (!isDisponible()) {
            throw new TokenAccesoException("El servicio no está disponible en este momento.");
        }
        CuentaAcceso cuenta = cuentas.porCorreo(normalizar(correo), true);
        if (!permitida(cuenta, tipo)) {
            return;
        }
        emitir(cuenta, tipo);
    }

    private boolean permitida(CuentaAcceso cuenta, String tipo) {
        if (cuenta == null) {
            return false;
        }
        String estado = cuenta.getUsuario().getEstado();
        // Pendiente cubre el alta hasta que un directivo la apruebe; el resto de flujos exige Activo.
        if (!"Activo".equals(estado) && !"Pendiente".equals(estado)) {
            return false;
        }
        return CONFIRMAR.equals(tipo)
                ? !cuenta.isCorreoConfirmado() && "Egresado".equals(cuenta.getUsuario().getRol())
                : true;
    }

    private void emitir(CuentaAcceso cuenta, String tipo) {
        Date ahora = Date.from(reloj.instant());
        TokenAcceso token = tokens.buscar(cuenta.getIdCuentaAcceso(), tipo);
        boolean nuevo = token == null;
        if (nuevo) {
            token = new TokenAcceso();
            token.setCuenta(cuenta);
            token.setTipo(tipo);
            token.setVentanaInicio(ahora);
        } else if (ahora.getTime() - token.getCreado().getTime() < MINUTO) {
            return;
        }
        if (ahora.getTime() - token.getVentanaInicio().getTime() >= 60 * MINUTO) {
            token.setVentanaInicio(ahora);
            token.setEnvios(0);
        }
        if (token.getEnvios() >= 5) {
            return;
        }
        String codigo = CodigoAcceso.generar();
        token.setCorreoDestino(normalizar(cuenta.getUsuario().getCorreo()));
        token.setVersionCuenta(cuenta.getVersionSesion());
        token.setSal(CodigoAcceso.sal());
        token.setHashCodigo(CodigoAcceso.hash(codigo, token.getSal()));
        token.setCreado(ahora);
        token.setVence(new Date(ahora.getTime() + 10 * MINUTO));
        token.setUsado(false);
        token.setIntentos(0);
        token.setEnvios(token.getEnvios() + 1);
        if (nuevo) {
            tokens.create(token);
        }
        eventos.fire(new CorreoCodigo(cuenta.getUsuario().getCorreo(), codigo, tipo));
    }

    public void confirmar(String correo, String codigo) throws TokenAccesoException {
        CuentaAcceso cuenta = cuentas.porCorreo(normalizar(correo), true);
        TokenAcceso token = validar(cuenta, CONFIRMAR, codigo);
        // La cuenta queda Pendiente: un directivo debe aprobar el registro antes del primer acceso.
        cuenta.setCorreoConfirmado(true);
        token.setUsado(true);
    }

    public void recuperar(String correo, String codigo, String clave, String confirmacion) throws TokenAccesoException {
        if (clave == null || clave.length() < 10 || clave.length() > 128) {
            throw new TokenAccesoException("La contraseña debe tener entre 10 y 128 caracteres.");
        }
        if (!clave.equals(confirmacion)) {
            throw new TokenAccesoException("Las contraseñas no coinciden.");
        }
        CuentaAcceso cuenta = cuentas.porCorreo(normalizar(correo), true);
        TokenAcceso token = validar(cuenta, RECUPERAR, codigo);
        cuenta.setHashClave(MAcceso.hash(clave));
        cuenta.setCorreoConfirmado(true);
        cuenta.setVersionSesion(cuenta.getVersionSesion() + 1);
        token.setUsado(true);
    }

    private TokenAcceso validar(CuentaAcceso cuenta, String tipo, String codigo) throws TokenAccesoException {
        String error = "Código inválido, vencido o sin intentos disponibles. Solicita uno nuevo.";
        if (!permitida(cuenta, tipo)) {
            throw new TokenAccesoException(error);
        }
        TokenAcceso token = tokens.buscar(cuenta.getIdCuentaAcceso(), tipo);
        if (token == null || token.isUsado() || token.getVersionCuenta() != cuenta.getVersionSesion()
                || !normalizar(cuenta.getUsuario().getCorreo()).equals(token.getCorreoDestino()) || !token.getVence().after(Date.from(reloj.instant())) || token.getIntentos() >= 5) {
            throw new TokenAccesoException(error);
        }
        token.setIntentos(token.getIntentos() + 1);
        if (!CodigoAcceso.coincide(codigo, token.getSal(), token.getHashCodigo())) {
            throw new TokenAccesoException(error);
        }
        return token;
    }

    private void validarTipo(String tipo) throws TokenAccesoException {
        if (!CONFIRMAR.equals(tipo) && !RECUPERAR.equals(tipo)) {
            throw new TokenAccesoException("Operación no válida.");
        }
    }

    private String normalizar(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
    }
}
