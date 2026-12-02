package logneg;

import dao.*;
import modelo.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import javax.ejb.*;

@Stateless
@LocalBean
public class MVacante {

    public static final ZoneId ZONA_VIGENCIA = ZoneId.of("America/Mexico_City");
    public static final String MENSAJE_VIGENCIA = "La vigencia debe ser posterior a la fecha de hoy.";
    public static final List<String> MODALIDADES = Collections.unmodifiableList(
            Arrays.asList("Presencial", "Híbrida", "Remota"));
    public static final List<String> JORNADAS = Collections.unmodifiableList(
            Arrays.asList("Tiempo completo", "Medio tiempo", "Por horas"));
    @EJB
    private VacanteFacade dao;
    @EJB
    private PublicacionVacanteFacade publicaciones;
    @EJB
    private EmpresaFacade daoEmpresa;
    @EJB
    private UsuarioFacade daoUsuario;
    @EJB
    private MNotificacion notificaciones;

    public List<Vacante> consultar() {
        return dao.consultarConPublicaciones();
    }

    public List<Vacante> consultarVigentesPublicadas() {
        return dao.consultarVigentesPublicadas();
    }

    public List<Empresa> consultarEmpresa() {
        return daoEmpresa.findAll();
    }

    public List<String> sugerirPuestos() {
        return dao.sugerirPuestos();
    }

    public List<Usuario> consultarUsuario() {
        return daoUsuario.findAll();
    }
    private static final java.util.regex.Pattern SIMBOLOS_NO_PERMITIDOS
            = java.util.regex.Pattern.compile("[^\\p{L}\\p{M}\\p{Nd}\\p{Zs}\\t\\r\\n.,;:¿?¡!()/%+–—'’\\-]");

    // Se revisan palabras completas, incluso si aparecen entre comas o dentro de una frase.
    private static final java.util.regex.Pattern TEXTO_INCOMPRENSIBLE
            = java.util.regex.Pattern.compile(
                    "(?<![\\p{L}\\p{M}\\p{N}])"
                    + "(?:(?iu:(\\p{L})\\1{5,})|\\p{Ll}{10,}\\p{Lu}{5,}|"
                    + "(?i:[bcdfghjklmnñpqrstvwxyz]{10,}))"
                    + "(?![\\p{L}\\p{M}\\p{N}])");

    public void guardar(Vacante dato, Integer idEmpresa, Integer idUsuario) {
        validarTexto("Puesto", dato.getPuesto(), 255, true);
        validarTexto("Descripción", dato.getDescripcion(), 1000, true);
        validarTexto("Ubicación", dato.getUbicacion(), 255, true);
        validarTexto("Requisitos", dato.getRequisitos(), 255, dato.getIdVacante() == null);
        validarCaracteres("Descripción", dato.getDescripcion());
        validarCaracteres("Requisitos", dato.getRequisitos());
        validarCondicionesLaborales(dato);
        Empresa refidEmpresa = idEmpresa == null ? null : daoEmpresa.find(idEmpresa);
        if (refidEmpresa == null) {
            throw new IllegalArgumentException("Selecciona un registro existente para empresa.");
        }
        dato.setIdEmpresa(refidEmpresa);
        Usuario refidUsuario = idUsuario == null ? null : daoUsuario.find(idUsuario);
        if (refidUsuario == null) {
            throw new IllegalArgumentException("Selecciona un registro existente para responsable.");
        }
        dato.setIdUsuario(refidUsuario);
        if (dato.getVigencia() == null) {
            throw new IllegalArgumentException("La vigencia es obligatoria.");
        }
        if (!esVigenciaValida(dato.getVigencia())) {
            throw new IllegalArgumentException(MENSAJE_VIGENCIA);
        }
        if (dato.getIdVacante() == null) {
            dao.create(dato);
            PublicacionVacante publicacion = new PublicacionVacante();
            publicacion.setIdVacante(dato);
            publicacion.setFechaPublicacion(new Date());
            publicaciones.create(publicacion);
            Collection<PublicacionVacante> lista = dato.getPublicacionVacanteCollection();
            if (lista == null) {
                lista = new ArrayList<>();
                dato.setPublicacionVacanteCollection(lista);
            }
            lista.add(publicacion);
            if (notificaciones != null) {
                notificaciones.registrarAlertaVacante(dato);
            }
        } else {
            if (dao.find(dato.getIdVacante()) == null) {
                throw new IllegalArgumentException("El registro ya no existe.");
            }
            dao.edit(dato);
        }
    }

    public static void validarCondicionesLaborales(Vacante dato) {
        if (!MODALIDADES.contains(dato.getModalidad())) {
            throw new IllegalArgumentException("Selecciona una modalidad válida.");
        }
        if (!JORNADAS.contains(dato.getJornada())) {
            throw new IllegalArgumentException("Selecciona una jornada válida.");
        }
        BigDecimal salario = dato.getSalarioMensual();
        if (salario != null && (salario.signum() <= 0
                || salario.compareTo(new BigDecimal("9999999999.99")) > 0
                || salario.stripTrailingZeros().scale() > 2)) {
            throw new IllegalArgumentException("El salario mensual debe ser mayor que cero, con hasta dos decimales y no superar 9,999,999,999.99 MXN.");
        }
    }

    public static LocalDate primeraVigenciaPermitida() {
        return LocalDate.now(ZONA_VIGENCIA).plusDays(1);
    }

    public static boolean esVigenciaValida(Date fecha) {
        if (fecha == null) {
            return false;
        }
        LocalDate dia = Instant.ofEpochMilli(fecha.getTime()).atZone(ZONA_VIGENCIA).toLocalDate();
        return !dia.isBefore(primeraVigenciaPermitida());
    }

    private static void validarCaracteres(String campo, String texto) {
        if (texto != null && SIMBOLOS_NO_PERMITIDOS.matcher(texto).find()) {
            throw new IllegalArgumentException(campo
                    + ": usa letras, números y signos comunes de puntuación. Quita corchetes, etiquetas con # y otros símbolos especiales.");
        }
        if (texto != null && TEXTO_INCOMPRENSIBLE.matcher(texto).find()) {
            throw new IllegalArgumentException(campo
                    + ": escribe un texto comprensible relacionado con la vacante.");
        }
    }

    private void validarTexto(String campo, String texto, int maximo, boolean obligatorio) {
        if (obligatorio && (texto == null || texto.matches("(?U)\\s*"))) {
            throw new IllegalArgumentException("Completa el campo " + campo + ".");
        }
        if (texto != null && texto.length() > maximo) {
            throw new IllegalArgumentException(campo + " admite hasta " + maximo + " caracteres.");
        }
    }

    public void eliminar(Integer id) {
        Vacante existente = id == null ? null : dao.find(id);
        if (existente == null) {
            throw new IllegalArgumentException("El registro ya no existe.");
        }
        dao.remove(existente);
    }
}
