package logneg;

import dao.EgresadoFacade;
import dao.UsuarioFacade;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import modelo.*;

/**
 * Pruebas de las reglas de HU4 (perfil editable) y HU5 (validación del directivo)
 * sin base de datos ni contenedor EJB.
 */
public class PerfilValidacionTest {
    private static int comprobaciones;

    static void verificar(boolean condicion, String mensaje) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(mensaje);
    }

    static void inyectar(Object objeto, String nombre, Object valor) throws Exception {
        Field campo = objeto.getClass().getDeclaredField(nombre);
        campo.setAccessible(true);
        campo.set(objeto, valor);
    }

    interface Operacion { void ejecutar(); }

    static void rechazar(Operacion accion, String fragmento) {
        try {
            accion.ejecutar();
            throw new AssertionError("La operación debía rechazarse");
        } catch (IllegalArgumentException esperado) {
            comprobaciones++;
            if (fragmento != null) {
                verificar(esperado.getMessage() != null && esperado.getMessage().contains(fragmento),
                        "Mensaje inesperado: " + esperado.getMessage());
            }
        }
    }

    static Date fecha(int anio, int mes, int dia) {
        return Date.from(LocalDate.of(anio, mes, dia).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    static class Egresados extends EgresadoFacade {
        Egresado perfil;
        @Override public Egresado find(Object id) {
            return perfil != null && perfil.getIdEgresado().equals(id) ? perfil : null;
        }
        @Override public void edit(Egresado dato) { perfil = dato; }
    }

    static class Usuarios extends UsuarioFacade {
        Usuario editado;
        @Override public void edit(Usuario usuario) { editado = usuario; }
    }

    static class Catalogos extends MCatalogo {
        @Override public void validar(String categoria, String valor) {
            if ("carreras".equals(categoria) && !"Sistemas".equals(valor)) {
                throw new IllegalArgumentException("Selecciona una carrera disponible.");
            }
        }
    }

    static class Notificaciones extends MNotificacion {
        String titulo;
        String cuerpo;
        Usuario destinatario;
        @Override public void registrarValidacion(Usuario destinatario, String titulo, String cuerpo, String enlace) {
            this.destinatario = destinatario;
            this.titulo = titulo;
            this.cuerpo = cuerpo;
        }
    }

    static class Correos extends EnvioValidacion {
        String asunto;
        String destinatario;
        @Override public void enviar(String destinatario, String asunto, String texto) {
            this.destinatario = destinatario;
            this.asunto = asunto;
        }
    }

    static class Caso {
        final MEgresado servicio = new MEgresado();
        final Egresados dao = new Egresados();
        final Usuarios usuarios = new Usuarios();
        final Egresado perfil = new Egresado();
        final Usuario usuario = new Usuario();

        Caso() throws Exception {
            usuario.setIdUsuario(5);
            usuario.setNombre("Ana");
            usuario.setCorreo("ana@example.com");
            usuario.setRol("Egresado");
            usuario.setEstado("Activo");
            perfil.setIdEgresado(9);
            perfil.setIdUsuario(usuario);
            perfil.setCarrera("Sistemas");
            perfil.setAñoEgreso(2020);
            perfil.setFormacionAcademicaCollection(new ArrayList<FormacionAcademica>());
            perfil.setExperienciaLaboralCollection(new ArrayList<ExperienciaLaboral>());
            perfil.setHabilidadCollection(new ArrayList<Habilidad>());
            perfil.setEnlacePortafolioCollection(new ArrayList<EnlacePortafolio>());
            dao.perfil = perfil;
            inyectar(servicio, "dao", dao);
            inyectar(servicio, "daoUsuario", usuarios);
            inyectar(servicio, "catalogos", new Catalogos());
        }

        void guardar(List<FormacionAcademica> formaciones, List<ExperienciaLaboral> experiencias,
                     List<Habilidad> habilidades, List<EnlacePortafolio> enlaces) {
            servicio.guardarPerfil(9, "Ana Porras", "555 123 4567", "Ciudad de México", "Resumen profesional",
                    "Sistemas", 2020, formaciones, experiencias, habilidades, enlaces);
        }
    }

    static FormacionAcademica formacion(String institucion, Date inicio, Date fin) {
        FormacionAcademica f = new FormacionAcademica();
        f.setInstitucion(institucion);
        f.setTitulo("Ingeniería");
        f.setArea("Software");
        f.setFechaInicio(inicio);
        f.setFechaFin(fin);
        return f;
    }

    static ExperienciaLaboral experiencia(String empresa, Date inicio, Date fin, boolean actual) {
        ExperienciaLaboral x = new ExperienciaLaboral();
        x.setEmpresa(empresa);
        x.setPuesto("Desarrolladora");
        x.setDescripcion("Desarrollo de sistemas");
        x.setFechaInicio(inicio);
        x.setFechaFin(fin);
        x.setActual(actual);
        return x;
    }

    static Habilidad habilidad(String nombre, String nivel) {
        Habilidad h = new Habilidad();
        h.setNombre(nombre);
        h.setNivel(nivel);
        return h;
    }

    static EnlacePortafolio enlace(String nombre, String url) {
        EnlacePortafolio e = new EnlacePortafolio();
        e.setNombre(nombre);
        e.setUrl(url);
        return e;
    }

    static class CasoValidacion {
        final MValidacionEgresado servicio = new MValidacionEgresado();
        final Egresados dao = new Egresados();
        final Usuarios usuarios = new Usuarios();
        final Notificaciones notificaciones = new Notificaciones();
        final Correos correos = new Correos();
        final Egresado perfil = new Egresado();
        final Usuario usuario = new Usuario();

        CasoValidacion(String estado, String estadoValidacion) throws Exception {
            usuario.setIdUsuario(5);
            usuario.setNombre("Ana");
            usuario.setCorreo("ana@example.com");
            usuario.setRol("Egresado");
            usuario.setEstado(estado);
            perfil.setIdEgresado(9);
            perfil.setIdUsuario(usuario);
            perfil.setEstadoValidacion(estadoValidacion);
            dao.perfil = perfil;
            inyectar(servicio, "egresados", dao);
            inyectar(servicio, "usuarios", usuarios);
            inyectar(servicio, "notificaciones", notificaciones);
            inyectar(servicio, "correo", correos);
        }
    }

    public static void main(String[] args) throws Exception {
        boolean actualEsEscribible = false;
        for (PropertyDescriptor propiedad : Introspector.getBeanInfo(ExperienciaLaboral.class).getPropertyDescriptors()) {
            if ("actual".equals(propiedad.getName())) {
                actualEsEscribible = propiedad.getWriteMethod() != null;
                break;
            }
        }
        verificar(actualEsEscribible, "JSF puede actualizar el estado de empleo actual");

        Caso valido = new Caso();
        valido.guardar(
                list(formacion("Tecnológico", fecha(2015, 8, 1), fecha(2019, 12, 15))),
                list(experiencia("Acme", fecha(2020, 1, 1), null, true)),
                list(habilidad("Java", "Avanzado")),
                list(enlace("GitHub", "https://github.com/ana")));
        verificar(MEgresado.VALIDACION_PENDIENTE.equals(valido.perfil.getEstadoValidacion()),
                "Guardar el perfil lo deja pendiente de validación");
        verificar(valido.perfil.getComentarioValidacion() == null && valido.perfil.getFechaEnvioValidacion() != null,
                "El envío limpia comentarios previos y registra la fecha");
        verificar(valido.perfil.getFormacionAcademicaCollection().size() == 1
                        && valido.perfil.getExperienciaLaboralCollection().size() == 1
                        && valido.perfil.getHabilidadCollection().size() == 1
                        && valido.perfil.getEnlacePortafolioCollection().size() == 1,
                "Persiste las cuatro secciones del perfil");
        verificar("555 123 4567".equals(valido.perfil.getTelefono())
                        && "Ciudad de México".equals(valido.perfil.getCiudad())
                        && "Resumen profesional".equals(valido.perfil.getResumen()),
                "Persiste los datos personales");
        verificar("Ana Porras".equals(valido.usuario.getNombre()),
                "Actualiza el nombre personal de la cuenta");
        verificar(valido.usuarios.editado == valido.usuario
                        && "Sistemas".equals(valido.usuario.getCarrera())
                        && Integer.valueOf(2020).equals(valido.usuario.getAñoEgreso()),
                "Sincroniza los datos académicos con la cuenta");

        Caso telefono = new Caso();
        rechazar(() -> telefono.servicio.guardarPerfil(9, "Ana", "abc", "Ciudad", null, "Sistemas", 2020,
                null, null, null, null), "solo admite");

        Caso nombre = new Caso();
        rechazar(() -> nombre.servicio.guardarPerfil(9, " ", "555 123 4567", "Ciudad", null,
                "Sistemas", 2020, null, null, null, null), "Nombre");

        Caso url = new Caso();
        rechazar(() -> url.guardar(null, null, null,
                list(enlace("Portafolio", "javascript:alert(1)"))), "URL");
        rechazar(() -> url.guardar(null, null, null,
                list(enlace("Portafolio", "ftp://example.com/ana"))), "URL");

        Caso fechas = new Caso();
        rechazar(() -> fechas.guardar(list(formacion("Tecnológico", fecha(2020, 1, 1), fecha(2019, 1, 1))),
                null, null, null), "no puede ser anterior");
        rechazar(() -> fechas.guardar(null,
                list(experiencia("Acme", fecha(2020, 1, 1), fecha(2019, 1, 1), false)),
                null, null), "no puede ser anterior");
        rechazar(() -> fechas.guardar(list(formacion("Tecnológico", fecha(2999, 1, 1), null)),
                null, null, null), "no puede ser futura");
        rechazar(() -> fechas.guardar(null,
                list(experiencia("Acme", fecha(2020, 1, 1), null, false)),
                null, null), "es obligatoria");

        Caso obligatorios = new Caso();
        rechazar(() -> obligatorios.guardar(list(formacion("   ", fecha(2015, 1, 1), null)),
                null, null, null), "Institución");
        rechazar(() -> obligatorios.guardar(null, null, list(habilidad("Java", "Experto")), null),
                "nivel de habilidad");

        Caso inactivo = new Caso();
        inactivo.usuario.setEstado("Pendiente");
        rechazar(() -> inactivo.guardar(null, null, null, null), "no está aprobada");

        verificar(MEgresado.urlValida("https://portafolio.example.com/ana"), "Acepta URL https válida");
        verificar(MEgresado.urlValida("http://example.com"), "Acepta URL http válida");
        verificar(!MEgresado.urlValida("example.com"), "Rechaza URL sin esquema");
        verificar(!MEgresado.urlValida("https://usuario:clave@example.com"), "Rechaza URL con credenciales");

        CasoValidacion aprobar = new CasoValidacion("Pendiente", MEgresado.VALIDACION_SIN_ENVIAR);
        aprobar.servicio.aprobarRegistro(9);
        verificar("Activo".equals(aprobar.usuario.getEstado()), "Aprobar el registro activa la cuenta");
        verificar(aprobar.notificaciones.destinatario == aprobar.usuario
                        && "Registro aprobado".equals(aprobar.notificaciones.titulo)
                        && "Registro aprobado".equals(aprobar.correos.asunto),
                "Aprobar notifica por campana y correo");

        CasoValidacion rechazo = new CasoValidacion("Pendiente", MEgresado.VALIDACION_SIN_ENVIAR);
        rechazar(() -> rechazo.servicio.rechazarRegistro(9, "   "), "motivo");
        rechazo.servicio.rechazarRegistro(9, "  Datos incompletos  ");
        verificar("Inactivo".equals(rechazo.usuario.getEstado()), "Rechazar el registro desactiva la cuenta");
        verificar(MEgresado.VALIDACION_RECHAZADO.equals(rechazo.perfil.getEstadoValidacion())
                        && "Datos incompletos".equals(rechazo.perfil.getComentarioValidacion()),
                "Rechazar guarda el estado y el comentario");
        verificar("Registro rechazado".equals(rechazo.notificaciones.titulo)
                        && rechazo.notificaciones.cuerpo.contains("Datos incompletos")
                        && "Registro rechazado".equals(rechazo.correos.asunto),
                "Rechazar notifica el motivo por campana y correo");

        CasoValidacion repetido = new CasoValidacion("Activo", MEgresado.VALIDACION_SIN_ENVIAR);
        rechazar(() -> repetido.servicio.aprobarRegistro(9), "ya fue revisado");

        CasoValidacion perfilAprobado = new CasoValidacion("Activo", MEgresado.VALIDACION_PENDIENTE);
        perfilAprobado.servicio.aprobarPerfil(9);
        verificar(MEgresado.VALIDACION_APROBADO.equals(perfilAprobado.perfil.getEstadoValidacion())
                        && "Perfil profesional aprobado".equals(perfilAprobado.notificaciones.titulo),
                "Aprobar el perfil cambia el estado y notifica");

        CasoValidacion perfilRechazado = new CasoValidacion("Activo", MEgresado.VALIDACION_PENDIENTE);
        rechazar(() -> perfilRechazado.servicio.rechazarPerfil(9, ""), "motivo");
        perfilRechazado.servicio.rechazarPerfil(9, "Corrige las fechas");
        verificar(MEgresado.VALIDACION_RECHAZADO.equals(perfilRechazado.perfil.getEstadoValidacion())
                        && "Corrige las fechas".equals(perfilRechazado.perfil.getComentarioValidacion())
                        && "Perfil profesional rechazado".equals(perfilRechazado.notificaciones.titulo),
                "Rechazar el perfil guarda el motivo y notifica");

        CasoValidacion sinPendiente = new CasoValidacion("Activo", MEgresado.VALIDACION_APROBADO);
        rechazar(() -> sinPendiente.servicio.aprobarPerfil(9), "solicitud pendiente");

        System.out.println(comprobaciones + " comprobaciones de HU4 y HU5 correctas");
    }

    private static <T> List<T> list(T valor) {
        List<T> lista = new ArrayList<>();
        lista.add(valor);
        return lista;
    }
}
