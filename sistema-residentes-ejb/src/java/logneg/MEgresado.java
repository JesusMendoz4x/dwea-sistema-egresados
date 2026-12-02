package logneg;

import dao.*;
import modelo.*;
import java.util.*;
import java.net.URI;
import javax.ejb.*;

@Stateless
@LocalBean
public class MEgresado {

    /**
     * Estados del perfil profesional dentro del flujo de validación (HU5).
     */
    public static final String VALIDACION_SIN_ENVIAR = "Sin enviar";
    public static final String VALIDACION_PENDIENTE = "Pendiente";
    public static final String VALIDACION_APROBADO = "Aprobado";
    public static final String VALIDACION_RECHAZADO = "Rechazado";
    public static final List<String> NIVELES_HABILIDAD = Collections.unmodifiableList(
            Arrays.asList("Básico", "Intermedio", "Avanzado"));

    @EJB
    private MCatalogo catalogos;
    @EJB
    private EgresadoFacade dao;
    @EJB
    private UsuarioFacade daoUsuario;
    @EJB
    private MUsuario mUsuario;

    public Egresado consultarPorUsuario(Integer idUsuario) {
        return idUsuario == null ? null : dao.consultarPorUsuario(idUsuario);
    }

    /**
     * Perfil con colecciones inicializadas para la vista de edición (HU4).
     */
    public Egresado consultarPerfilCompleto(Integer idUsuario) {
        return idUsuario == null ? null : dao.consultarPerfilCompleto(idUsuario);
    }

    public List<Egresado> consultar() {
        return dao.findAll();
    }

    public List<Usuario> consultarUsuario() {
        return daoUsuario.findAll();
    }

    public void guardar(Egresado dato, Integer idUsuario) {
        catalogos.validar("carreras", dato.getCarrera());
        if (dato.getCarrera() == null || dato.getCarrera().trim().isEmpty()) {
            throw new IllegalArgumentException("Carrera es obligatorio.");
        }
        Usuario refidUsuario = idUsuario == null ? null : daoUsuario.find(idUsuario);
        if (refidUsuario == null) {
            throw new IllegalArgumentException("Selecciona un registro existente para usuario.");
        }
        dato.setIdUsuario(refidUsuario);
        if (dato.getAñoEgreso() == null || dato.getAñoEgreso() < 1900 || dato.getAñoEgreso() > java.time.Year.now().getValue()) {
            throw new IllegalArgumentException("Año de egreso inválido.");
        }
        for (Egresado existente : dao.findAll()) {
            if (existente.getIdUsuario().equals(dato.getIdUsuario()) && !Objects.equals(existente.getIdEgresado(), dato.getIdEgresado())) {
                throw new IllegalArgumentException("El usuario ya tiene registro de egresado.");
            }
        }
        if (dato.getIdEgresado() == null) {
            dao.create(dato);
        } else {
            if (dao.find(dato.getIdEgresado()) == null) {
                throw new IllegalArgumentException("El registro ya no existe.");
            }
            dao.edit(dato);
        }
    }

    public void actualizar(Egresado dato, String estado) {
        if (dato.getIdEgresado() == null) {
            throw new IllegalArgumentException("Selecciona un egresado existente para editar.");
        }
        Egresado existente = dao.find(dato.getIdEgresado());
        if (existente == null) {
            throw new IllegalArgumentException("El registro ya no existe.");
        }
        catalogos.validar("carreras", dato.getCarrera());
        if (dato.getCarrera() == null || dato.getCarrera().trim().isEmpty()) {
            throw new IllegalArgumentException("Carrera es obligatorio.");
        }
        if (dato.getAñoEgreso() == null || dato.getAñoEgreso() < 1900 || dato.getAñoEgreso() > java.time.Year.now().getValue()) {
            throw new IllegalArgumentException("Año de egreso inválido.");
        }
        catalogos.validar("estadosUsuario", estado);

        existente.setCarrera(dato.getCarrera());
        existente.setAñoEgreso(dato.getAñoEgreso());
        dao.edit(existente);

        Usuario u = existente.getIdUsuario();
        if (u != null) {
            u.setEstado(estado);
            u.setCarrera(dato.getCarrera());
            u.setAñoEgreso(dato.getAñoEgreso());
            daoUsuario.edit(u);
        }
    }

    /**
     * Guarda el perfil profesional del egresado y lo deja pendiente de
     * validación (HU4/HU5). Cada edición vuelve a enviar el perfil a revisión
     * del directivo.
     */
    public void guardarPerfil(Integer idEgresado, String nombre, String telefono, String ciudad, String resumen,
            String carrera, Integer anio,
            List<FormacionAcademica> formaciones,
            List<ExperienciaLaboral> experiencias,
            List<Habilidad> habilidades,
            List<EnlacePortafolio> enlaces) {
        Egresado existente = idEgresado == null ? null : dao.find(idEgresado);
        if (existente == null) {
            throw new IllegalArgumentException("El registro ya no existe.");
        }
        Usuario usuario = existente.getIdUsuario();
        if (usuario == null || !"Egresado".equals(usuario.getRol())) {
            throw new IllegalArgumentException("El perfil solo puede editarse desde una cuenta de egresado.");
        }
        if (!"Activo".equals(usuario.getEstado())) {
            throw new IllegalArgumentException("Tu cuenta todavía no está aprobada por un directivo.");
        }

        String nombreLimpio = limpiar(nombre, 255, "Nombre", true);
        String telefonoLimpio = limpiar(telefono, 30, "Teléfono", true);
        if (!telefonoLimpio.matches("[0-9+()\\-\\s]{7,30}")) {
            throw new IllegalArgumentException("El teléfono solo admite números, espacios, +, - y paréntesis (7 a 30 caracteres).");
        }
        String ciudadLimpia = limpiar(ciudad, 120, "Ciudad", true);
        String resumenLimpio = limpiar(resumen, 1000, "Resumen profesional", false);
        String carreraLimpia = limpiar(carrera, 255, "Carrera", true);
        catalogos.validar("carreras", carreraLimpia);
        if (anio == null || anio < 1900 || anio > java.time.Year.now().getValue()) {
            throw new IllegalArgumentException("Año de egreso inválido.");
        }

        List<FormacionAcademica> formacionesNuevas = new ArrayList<>();
        if (formaciones != null) {
            for (FormacionAcademica f : formaciones) {
                if (f == null) {
                    continue;
                }
                FormacionAcademica nueva = new FormacionAcademica();
                nueva.setInstitucion(limpiar(f.getInstitucion(), 255, "Institución", true));
                nueva.setTitulo(limpiar(f.getTitulo(), 255, "Título", true));
                nueva.setArea(limpiar(f.getArea(), 255, "Área de estudio", false));
                validarFechas(f.getFechaInicio(), f.getFechaFin(), "la formación académica", false, false);
                nueva.setFechaInicio(f.getFechaInicio());
                nueva.setFechaFin(f.getFechaFin());
                nueva.setIdEgresado(existente);
                formacionesNuevas.add(nueva);
            }
        }

        List<ExperienciaLaboral> experienciasNuevas = new ArrayList<>();
        if (experiencias != null) {
            for (ExperienciaLaboral x : experiencias) {
                if (x == null) {
                    continue;
                }
                ExperienciaLaboral nueva = new ExperienciaLaboral();
                nueva.setEmpresa(limpiar(x.getEmpresa(), 255, "Empresa", true));
                nueva.setPuesto(limpiar(x.getPuesto(), 255, "Puesto", true));
                nueva.setDescripcion(limpiar(x.getDescripcion(), 1000, "Descripción del puesto", false));
                boolean actual = Boolean.TRUE.equals(x.getActual());
                validarFechas(x.getFechaInicio(), actual ? null : x.getFechaFin(),
                        "la experiencia laboral", false, !actual);
                nueva.setFechaInicio(x.getFechaInicio());
                nueva.setFechaFin(actual ? null : x.getFechaFin());
                nueva.setActual(actual);
                nueva.setIdEgresado(existente);
                experienciasNuevas.add(nueva);
            }
        }

        List<Habilidad> habilidadesNuevas = new ArrayList<>();
        if (habilidades != null) {
            for (Habilidad h : habilidades) {
                if (h == null) {
                    continue;
                }
                Habilidad nueva = new Habilidad();
                nueva.setNombre(limpiar(h.getNombre(), 120, "Habilidad", true));
                String nivel = limpiar(h.getNivel(), 30, "Nivel de habilidad", true);
                if (!NIVELES_HABILIDAD.contains(nivel)) {
                    throw new IllegalArgumentException("Selecciona un nivel de habilidad válido.");
                }
                nueva.setNivel(nivel);
                nueva.setIdEgresado(existente);
                habilidadesNuevas.add(nueva);
            }
        }

        List<EnlacePortafolio> enlacesNuevos = new ArrayList<>();
        if (enlaces != null) {
            for (EnlacePortafolio e : enlaces) {
                if (e == null) {
                    continue;
                }
                EnlacePortafolio nuevo = new EnlacePortafolio();
                nuevo.setNombre(limpiar(e.getNombre(), 120, "Nombre del enlace", true));
                String url = limpiar(e.getUrl(), 500, "URL del portafolio", true);
                if (!urlValida(url)) {
                    throw new IllegalArgumentException("La URL del portafolio debe iniciar con http:// o https:// y ser válida.");
                }
                nuevo.setUrl(url);
                nuevo.setIdEgresado(existente);
                enlacesNuevos.add(nuevo);
            }
        }

        existente.setTelefono(telefonoLimpio);
        existente.setCiudad(ciudadLimpia);
        existente.setResumen(resumenLimpio);
        existente.setCarrera(carreraLimpia);
        existente.setAñoEgreso(anio);
        existente.setEstadoValidacion(VALIDACION_PENDIENTE);
        existente.setComentarioValidacion(null);
        existente.setFechaEnvioValidacion(new Date());
        existente.setFechaValidacion(null);

        existente.getFormacionAcademicaCollection().clear();
        existente.getFormacionAcademicaCollection().addAll(formacionesNuevas);
        existente.getExperienciaLaboralCollection().clear();
        existente.getExperienciaLaboralCollection().addAll(experienciasNuevas);
        existente.getHabilidadCollection().clear();
        existente.getHabilidadCollection().addAll(habilidadesNuevas);
        existente.getEnlacePortafolioCollection().clear();
        existente.getEnlacePortafolioCollection().addAll(enlacesNuevos);

        dao.edit(existente);

        usuario.setNombre(nombreLimpio);
        usuario.setCarrera(carreraLimpia);
        usuario.setAñoEgreso(anio);
        daoUsuario.edit(usuario);
    }

    public void eliminar(Integer id) {
        Egresado existente = id == null ? null : dao.find(id);
        if (existente == null) {
            throw new IllegalArgumentException("El registro ya no existe.");
        }
        Usuario u = existente.getIdUsuario();
        if (u != null && u.getEgresadoCollection() != null) {
            u.getEgresadoCollection().remove(existente);
        }
        dao.remove(existente);
        if (u != null && u.getIdUsuario() != null) {
            mUsuario.eliminar(u.getIdUsuario());
        }
    }

    private static String limpiar(String valor, int maximo, String campo, boolean obligatorio) {
        String limpio = valor == null ? "" : valor.trim();
        if (obligatorio && limpio.isEmpty()) {
            throw new IllegalArgumentException(campo + " es obligatorio.");
        }
        if (limpio.length() > maximo) {
            throw new IllegalArgumentException(campo + " debe tener máximo " + maximo + " caracteres.");
        }
        return limpio.isEmpty() ? null : limpio;
    }

    private static void validarFechas(Date inicio, Date fin, String contexto, boolean permitirInicioFuturo, boolean exigirFin) {
        if (inicio == null) {
            throw new IllegalArgumentException("La fecha de inicio de " + contexto + " es obligatoria.");
        }
        if (!permitirInicioFuturo && inicio.after(new Date())) {
            throw new IllegalArgumentException("La fecha de inicio de " + contexto + " no puede ser futura.");
        }
        if (exigirFin && fin == null) {
            throw new IllegalArgumentException("La fecha de fin de " + contexto + " es obligatoria si no es tu actividad actual.");
        }
        if (fin != null && fin.before(inicio)) {
            throw new IllegalArgumentException("La fecha de fin de " + contexto + " no puede ser anterior al inicio.");
        }
    }

    public static boolean urlValida(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        try {
            URI uri = new URI(url.trim());
            String esquema = uri.getScheme();
            return ("http".equalsIgnoreCase(esquema) || "https".equalsIgnoreCase(esquema))
                    && uri.getHost() != null && !uri.getHost().isEmpty()
                    && uri.getUserInfo() == null;
        } catch (Exception ex) {
            return false;
        }
    }
}
