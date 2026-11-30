import dao.CuentaAccesoFacade;
import dao.EgresadoFacade;
import dao.UsuarioFacade;
import java.lang.reflect.Field;
import java.time.Year;
import javax.ejb.ApplicationException;
import logneg.*;
import modelo.*;

/** Pruebas del servicio con DAO aislados; no simula el rollback del contenedor EJB. */
public class RegistroEgresadoTest {
    private static int comprobaciones;
    static void verificar(boolean condicion, String mensaje) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(mensaje);
    }
    static void inyectar(Object objeto, String nombre, Object valor) throws Exception {
        Field campo = objeto.getClass().getDeclaredField(nombre);
        campo.setAccessible(true); campo.set(objeto, valor);
    }
    static class Usuarios extends UsuarioFacade {
        Usuario creado;
        boolean duplicado;
        boolean habilitado = true;
        boolean colision;
        @Override public boolean tieneIndiceCorreoUnico() { return habilitado; }
        @Override public boolean existeCorreoNormalizado(String correo) { return duplicado; }
        @Override public void create(Usuario usuario) { usuario.setIdUsuario(17); creado = usuario; }
        @Override public void sincronizar() {
            if (colision) throw new IllegalStateException("Duplicate entry: uk_usuario_correo_normalizado");
        }
    }
    static class Egresados extends EgresadoFacade {
        Egresado creado;
        @Override public void create(Egresado perfil) { creado = perfil; }
    }
    static class Cuentas extends CuentaAccesoFacade {
        CuentaAcceso creada;
        @Override public void create(CuentaAcceso cuenta) { creada = cuenta; }
    }
    static class Catalogos extends MCatalogo {
        @Override public void validar(String categoria, String carrera) {
            if (!"carreras".equals(categoria) || !"Sistemas".equals(carrera)) throw new IllegalArgumentException();
        }
    }
    static class Tokens extends MTokensAcceso {
        CuentaAcceso pendiente;
        @Override public boolean isDisponible() { return true; }
        @Override public void emitirConfirmacion(CuentaAcceso cuenta) { pendiente = cuenta; }
    }
    static class Caso {
        final MRegistroEgresado servicio = new MRegistroEgresado();
        final Usuarios usuarios = new Usuarios();
        final Egresados egresados = new Egresados();
        final Cuentas cuentas = new Cuentas();
        final Tokens tokens = new Tokens();
        Caso() throws Exception {
            inyectar(servicio, "usuarios", usuarios);
            inyectar(servicio, "egresados", egresados);
            inyectar(servicio, "cuentas", cuentas);
            inyectar(servicio, "catalogos", new Catalogos());
            inyectar(servicio, "tokens", tokens);
        }
    }
    static void rechazar(String nombre, String correo, String carrera, Integer anio, String clave, String repetir) throws Exception {
        Caso caso = new Caso();
        try {
            caso.servicio.registrar(nombre, correo, carrera, anio, clave, repetir);
            throw new AssertionError("Debió rechazar un registro inválido");
        } catch (RegistroEgresadoException esperado) {
            verificar(caso.usuarios.creado == null && caso.egresados.creado == null && caso.cuentas.creada == null,
                    "Los datos inválidos se rechazan antes de escribir");
        }
    }
    public static void main(String[] args) throws Exception {
        String clave = "Mi clave de ejemplo 123";
        Caso caso = new Caso();
        caso.servicio.registrar("  Ana López  ", "  ANA@EXAMPLE.COM  ", "Sistemas", 2025, clave, clave);
        verificar("Ana López".equals(caso.usuarios.creado.getNombre()), "Limpia el nombre");
        verificar("ana@example.com".equals(caso.usuarios.creado.getCorreo()), "Normaliza el correo");
        verificar("Egresado".equals(caso.usuarios.creado.getRol()) && "Pendiente".equals(caso.usuarios.creado.getEstado()), "Rol y estado controlados por Java");
        verificar(caso.egresados.creado.getIdUsuario() == caso.usuarios.creado && caso.cuentas.creada.getUsuario() == caso.usuarios.creado, "Los tres registros pertenecen a la misma cuenta");
        verificar("Sistemas".equals(caso.egresados.creado.getCarrera()) && caso.egresados.creado.getAñoEgreso() == 2025, "Conserva los datos académicos");
        verificar(!caso.cuentas.creada.isCorreoConfirmado() && caso.tokens.pendiente == caso.cuentas.creada,
                "La cuenta requiere confirmar el código antes de ingresar");
        verificar(!clave.equals(caso.cuentas.creada.getHashClave()) && MAcceso.verificar(clave, caso.cuentas.creada.getHashClave()), "Guarda un hash compatible con el login");
        verificar(!MAcceso.verificar("otra clave", caso.cuentas.creada.getHashClave()), "El hash rechaza otra contraseña");
        rechazar(" ", "ana@example.com", "Sistemas", 2025, clave, clave);
        rechazar("Ana", "ana@example", "Sistemas", 2025, clave, clave);
        rechazar("Ana", "Ana<ana@example.com>", "Sistemas", 2025, clave, clave);
        rechazar("Ana", "ana..lopez@example.com", "Sistemas", 2025, clave, clave);
        rechazar("Ana", "ana@example..com", "Sistemas", 2025, clave, clave);
        rechazar("Ana", "ana @example.com", "Sistemas", 2025, clave, clave);
        rechazar("Ana", "ana@example.com", "Carrera alterada", 2025, clave, clave);
        rechazar("Ana", "ana@example.com", "Sistemas", null, clave, clave);
        rechazar("Ana", "ana@example.com", "Sistemas", 1899, clave, clave);
        rechazar("Ana", "ana@example.com", "Sistemas", Year.now(MVacante.ZONA_VIGENCIA).getValue() + 1, clave, clave);
        rechazar("Ana", "ana@example.com", "Sistemas", 2025, "123", "123");
        rechazar("Ana", "ana@example.com", "Sistemas", 2025, clave, "no coincide");
        Caso duplicado = new Caso(); duplicado.usuarios.duplicado = true;
        try { duplicado.servicio.registrar("Ana", "ana@example.com", "Sistemas", 2025, clave, clave); throw new AssertionError(); }
        catch (RegistroEgresadoException esperado) { verificar(duplicado.usuarios.creado == null, "Un correo existente no crea cuentas parciales"); }
        Caso sinMigracion = new Caso(); sinMigracion.usuarios.habilitado = false;
        try { sinMigracion.servicio.registrar("Ana", "ana@example.com", "Sistemas", 2025, clave, clave); throw new AssertionError(); }
        catch (RegistroEgresadoException esperado) { verificar(sinMigracion.usuarios.creado == null, "Sin índice único no se habilita el registro público"); }
        Caso colision = new Caso(); colision.usuarios.colision = true;
        try { colision.servicio.registrar("Ana", "ana@example.com", "Sistemas", 2025, clave, clave); throw new AssertionError(); }
        catch (RegistroEgresadoException esperado) { verificar(esperado.getMessage().contains("correo ya está registrado"), "Una colisión concurrente tiene mensaje de duplicado"); }
        verificar(RegistroEgresadoException.class.getAnnotation(ApplicationException.class).rollback(), "EJB configurado para revertir una creación incompleta");
        System.out.println(comprobaciones + " comprobaciones de registro correctas");
    }
}
