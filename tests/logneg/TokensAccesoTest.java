package logneg;

import dao.CuentaAccesoFacade;
import dao.TokenAccesoFacade;
import java.lang.reflect.*;
import java.time.*;
import java.util.*;
import javax.enterprise.event.Event;
import javax.ejb.ApplicationException;
import modelo.*;

/** Prueba los flujos sin SMTP ni BD. Los bloqueos y commits reales requieren Payara/MySQL. */
public class TokensAccesoTest {
    private static int comprobaciones;
    static void verificar(boolean valor, String mensaje) {
        comprobaciones++; if (!valor) throw new AssertionError(mensaje);
    }
    static void inyectar(Object objeto, String nombre, Object valor) throws Exception {
        Field campo = objeto.getClass().getDeclaredField(nombre); campo.setAccessible(true); campo.set(objeto, valor);
    }
    interface Operacion { void ejecutar() throws Exception; }
    static void rechazar(Operacion accion) throws Exception {
        try { accion.ejecutar(); throw new AssertionError("La operación debía rechazarse"); }
        catch (TokenAccesoException esperado) { comprobaciones++; }
    }
    static class Cuentas extends CuentaAccesoFacade {
        final CuentaAcceso cuenta;
        Cuentas(CuentaAcceso cuenta) { this.cuenta = cuenta; }
        @Override public CuentaAcceso porCorreo(String correo, boolean bloquear) {
            return cuenta.getUsuario().getCorreo().equals(correo) ? cuenta : null;
        }
        @Override public CuentaAcceso porUsuario(Integer id) { return cuenta.getUsuario().getIdUsuario().equals(id) ? cuenta : null; }
        @Override public boolean sesionVigente(Integer id, long version, String rol) {
            return cuenta.getUsuario().getIdUsuario().equals(id) && cuenta.getVersionSesion() == version
                    && cuenta.isCorreoConfirmado() && "Activo".equals(cuenta.getUsuario().getEstado())
                    && rol.equals(cuenta.getUsuario().getRol());
        }
        @Override public List<CuentaAcceso> findAll() { return Collections.singletonList(cuenta); }
    }
    static class Tokens extends TokenAccesoFacade {
        final Map<String, TokenAcceso> datos = new HashMap<>();
        @Override public boolean esquemaDisponible() { return true; }
        @Override public TokenAcceso buscar(Integer id, String tipo) { return datos.get(id + ":" + tipo); }
        @Override public void create(TokenAcceso t) { datos.put(t.getCuenta().getIdCuentaAcceso() + ":" + t.getTipo(), t); }
    }
    static class Caso {
        final MTokensAcceso servicio = new MTokensAcceso();
        final CuentaAcceso cuenta = new CuentaAcceso();
        final Tokens tokens = new Tokens();
        final List<CorreoCodigo> envios = new ArrayList<>();
        final Cuentas cuentas;
        final Instant inicio = Instant.parse("2026-01-01T12:00:00Z");
        Caso(boolean confirmado) throws Exception {
            Usuario u = new Usuario(); u.setIdUsuario(1); u.setCorreo("ana@example.com"); u.setRol("Egresado"); u.setEstado("Activo");
            cuenta.setIdCuentaAcceso(10); cuenta.setUsuario(u); cuenta.setCorreoConfirmado(confirmado);
            cuenta.setHashClave(MAcceso.hash("Clave anterior 123"));
            cuentas = new Cuentas(cuenta);
            inyectar(servicio, "cuentas", cuentas); inyectar(servicio, "tokens", tokens);
            Event<CorreoCodigo> eventos = (Event<CorreoCodigo>) Proxy.newProxyInstance(Event.class.getClassLoader(), new Class<?>[]{Event.class},
                    (p, metodo, args) -> { if ("fire".equals(metodo.getName())) envios.add((CorreoCodigo) args[0]); return null; });
            inyectar(servicio, "eventos", eventos); avanzar(0);
        }
        void avanzar(long segundos) throws Exception { inyectar(servicio, "reloj", Clock.fixed(inicio.plusSeconds(segundos), ZoneOffset.UTC)); }
        String codigo() { return envios.get(envios.size() - 1).getCodigo(); }
        void solicitar(String tipo) throws Exception { servicio.solicitar(" ANA@example.com ", tipo); }
    }
    public static void main(String[] args) throws Exception {
        Caso alta = new Caso(false);
        alta.servicio.emitirConfirmacion(alta.cuenta);
        String codigo = alta.codigo();
        TokenAcceso registro = alta.tokens.buscar(10, MTokensAcceso.CONFIRMAR);
        verificar(codigo.matches("[0-9]{8}"), "Genera ocho dígitos");
        verificar(!registro.getHashCodigo().equals(codigo) && registro.getHashCodigo().length() == 64, "No persiste el código original");
        verificar(CodigoAcceso.coincide(codigo, registro.getSal(), registro.getHashCodigo()), "El hash con sal valida el código");
        verificar(registro.getVence().getTime() - registro.getCreado().getTime() == 600000, "Caduca a los diez minutos");
        MAcceso acceso = new MAcceso(); inyectar(acceso, "cuentas", alta.cuentas);
        verificar(acceso.autenticar("ana@example.com", "Clave anterior 123") == null, "No permite acceso sin confirmar");
        alta.servicio.confirmar("ana@example.com", codigo);
        verificar(alta.cuenta.isCorreoConfirmado() && registro.isUsado(), "Confirma y consume de forma conjunta");
        verificar(acceso.autenticar("ana@example.com", "Clave anterior 123") != null, "Permite entrar después de confirmar");
        verificar("Activo".equals(alta.cuenta.getUsuario().getEstado()), "La confirmación no cambia el estado de la cuenta");
        Caso pendienteAprobacion = new Caso(false);
        pendienteAprobacion.cuenta.getUsuario().setEstado("Pendiente");
        pendienteAprobacion.servicio.emitirConfirmacion(pendienteAprobacion.cuenta);
        pendienteAprobacion.servicio.confirmar("ana@example.com", pendienteAprobacion.codigo());
        MAcceso accesoPendiente = new MAcceso(); inyectar(accesoPendiente, "cuentas", pendienteAprobacion.cuentas);
        verificar(accesoPendiente.autenticar("ana@example.com", "Clave anterior 123") == null,
                "Una cuenta confirmada pero pendiente de aprobación no puede entrar");
        verificar(accesoPendiente.autenticarCredenciales("ana@example.com", "Clave anterior 123") != null,
                "Las credenciales se reconocen para explicar el estado pendiente");
        pendienteAprobacion.cuenta.getUsuario().setEstado("Activo");
        verificar(accesoPendiente.autenticar("ana@example.com", "Clave anterior 123") != null,
                "El acceso se habilita cuando el directivo aprueba el registro");
        rechazar(() -> alta.servicio.confirmar("ana@example.com", codigo));
        Caso vencido = new Caso(false); vencido.solicitar(MTokensAcceso.CONFIRMAR); vencido.avanzar(600);
        rechazar(() -> vencido.servicio.confirmar("ana@example.com", vencido.codigo()));
        Caso limites = new Caso(false); limites.solicitar(MTokensAcceso.CONFIRMAR);
        TokenAcceso t = limites.tokens.buscar(10, MTokensAcceso.CONFIRMAR);
        String incorrecto = "00000000".equals(limites.codigo()) ? "00000001" : "00000000";
        for (int i=0; i<5; i++) rechazar(() -> limites.servicio.confirmar("ana@example.com", incorrecto));
        verificar(t.getIntentos() == 5, "Conserva cinco intentos fallidos");
        rechazar(() -> limites.servicio.confirmar("ana@example.com", limites.codigo()));
        verificar(!TokenAccesoException.class.getAnnotation(ApplicationException.class).rollback(), "Los fallos no revierten el contador");
        Caso reenvio = new Caso(false); reenvio.solicitar(MTokensAcceso.CONFIRMAR);
        String salAnterior = reenvio.tokens.buscar(10, MTokensAcceso.CONFIRMAR).getSal();
        reenvio.solicitar(MTokensAcceso.CONFIRMAR);
        verificar(reenvio.envios.size() == 1, "No envía antes de un minuto");
        reenvio.avanzar(60); reenvio.solicitar(MTokensAcceso.CONFIRMAR);
        verificar(reenvio.envios.size() == 2 && !salAnterior.equals(reenvio.tokens.buscar(10, MTokensAcceso.CONFIRMAR).getSal()), "Renueva el secreto al reenviar");
        for (int i=2;i<8;i++) { reenvio.avanzar(i*60); reenvio.solicitar(MTokensAcceso.CONFIRMAR); }
        verificar(reenvio.envios.size() == 5, "Máximo cinco envíos por hora y propósito");
        reenvio.avanzar(3600); reenvio.solicitar(MTokensAcceso.CONFIRMAR);
        verificar(reenvio.envios.size() == 6, "El límite se reinicia después de una hora");
        Caso recuperar = new Caso(true); recuperar.solicitar(MTokensAcceso.RECUPERAR);
        String recuperarCodigo = recuperar.codigo();
        rechazar(() -> recuperar.servicio.confirmar("ana@example.com", recuperarCodigo));
        rechazar(() -> recuperar.servicio.recuperar("otra@example.com", recuperarCodigo, "Clave nueva 123", "Clave nueva 123"));
        rechazar(() -> recuperar.servicio.recuperar("ana@example.com", recuperarCodigo, "corta", "corta"));
        rechazar(() -> recuperar.servicio.recuperar("ana@example.com", recuperarCodigo, "Clave nueva 123", "distinta"));
        MAcceso sesion = new MAcceso(); inyectar(sesion, "cuentas", recuperar.cuentas);
        AccesoAutenticado autenticado = sesion.autenticarSesion("ana@example.com", "Clave anterior 123");
        recuperar.servicio.recuperar("ana@example.com", recuperarCodigo, "Clave nueva 123", "Clave nueva 123");
        verificar(MAcceso.verificar("Clave nueva 123", recuperar.cuenta.getHashClave()), "La nueva contraseña es utilizable");
        verificar(!MAcceso.verificar("Clave anterior 123", recuperar.cuenta.getHashClave()), "La contraseña anterior deja de funcionar");
        verificar(!sesion.sesionVigente(1, autenticado.getVersion(), "Egresado"), "Revoca sesiones anteriores");
        verificar(sesion.sesionVigente(1, recuperar.cuenta.getVersionSesion(), "Egresado"), "Una nueva sesión puede entrar");
        rechazar(() -> recuperar.servicio.recuperar("ana@example.com", recuperarCodigo, "Otra clave 123", "Otra clave 123"));
        Caso pendiente = new Caso(false); pendiente.solicitar(MTokensAcceso.RECUPERAR);
        pendiente.servicio.recuperar("ana@example.com", pendiente.codigo(), "Nueva clave 123", "Nueva clave 123");
        verificar(pendiente.cuenta.isCorreoConfirmado(), "La recuperación acredita el correo y permite recuperar un alta pendiente");
        Caso cambiado = new Caso(true); cambiado.solicitar(MTokensAcceso.RECUPERAR);
        cambiado.cuenta.getUsuario().setCorreo("nuevo@example.com");
        rechazar(() -> cambiado.servicio.recuperar("nuevo@example.com", cambiado.codigo(), "Nueva clave 123", "Nueva clave 123"));
        Caso version = new Caso(true); version.solicitar(MTokensAcceso.RECUPERAR);
        version.cuenta.setVersionSesion(1);
        rechazar(() -> version.servicio.recuperar("ana@example.com", version.codigo(), "Nueva clave 123", "Nueva clave 123"));
        int antes = recuperar.envios.size(); recuperar.servicio.solicitar("noexiste@example.com", MTokensAcceso.RECUPERAR);
        verificar(recuperar.envios.size() == antes, "No envía para cuentas inexistentes");
        recuperar.cuenta.getUsuario().setEstado("Inactivo"); recuperar.avanzar(120); recuperar.solicitar(MTokensAcceso.RECUPERAR);
        verificar(recuperar.envios.size() == antes, "No recupera ni activa cuentas deshabilitadas");
        LimiteSolicitudesAcceso limite = new LimiteSolicitudesAcceso();
        for(int i=0;i<30;i++) verificar(limite.permitir("prueba"), "Permite solicitudes dentro del límite");
        verificar(!limite.permitir("prueba") && limite.permitir("otro-origen"), "Limita por origen sin bloquear otros");
        System.out.println(comprobaciones + " comprobaciones de tokens correctas; ningún correo enviado");
    }
}
