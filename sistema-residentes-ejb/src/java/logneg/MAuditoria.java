package logneg;

import dao.AuditoriaFacade;
import dao.UsuarioFacade;
import java.text.Normalizer;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.Auditoria;
import modelo.Usuario;

/** Servicio de registro y consulta del historial de auditoría (HU 19). */
@Stateless
@LocalBean
public class MAuditoria {

    public static final String CATEGORIA_VALIDACION = "Validación";
    public static final String CATEGORIA_PUBLICACION = "Publicación";
    public static final String CATEGORIA_CAMBIO_ROL = "Cambio de rol";
    public static final String CATEGORIA_USUARIO = "Usuario";
    public static final String CATEGORIA_EMPRESA = "Empresa";

    public static final List<String> CATEGORIAS = Collections.unmodifiableList(Arrays.asList(
            CATEGORIA_VALIDACION,
            CATEGORIA_PUBLICACION,
            CATEGORIA_CAMBIO_ROL,
            CATEGORIA_USUARIO,
            CATEGORIA_EMPRESA
    ));

    public static final ZoneId ZONA = ZoneId.of("America/Mexico_City");
    private static final Logger LOGGER = Logger.getLogger(MAuditoria.class.getName());

    @EJB
    private AuditoriaFacade dao;
    @EJB
    private UsuarioFacade daoUsuario;

    public void registrar(Usuario actor, String categoria, String accion,
                          String entidad, Integer idEntidad, String detalle) {
        if (dao == null) {
            return;
        }
        try {
            Usuario gestionado = null;
            if (actor != null && actor.getIdUsuario() != null && daoUsuario != null) {
                gestionado = daoUsuario.find(actor.getIdUsuario());
            }
            Usuario fuente = gestionado != null ? gestionado : actor;
            String nombre = fuente != null && fuente.getNombre() != null && !fuente.getNombre().trim().isEmpty()
                    ? fuente.getNombre().trim() : "Sistema";
            String rol = fuente != null && fuente.getRol() != null && !fuente.getRol().trim().isEmpty()
                    ? fuente.getRol().trim() : "Sistema";

            Auditoria registro = construirRegistro(gestionado, nombre, rol, categoria, accion,
                    entidad, idEntidad, detalle, new Date());
            dao.create(registro);
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo registrar el evento de auditoría: " + accion, ex);
        }
    }

    public static Auditoria construirRegistro(Usuario usuario, String nombreUsuario, String rolUsuario,
                                              String categoria, String accion, String entidad,
                                              Integer idEntidad, String detalle, Date fecha) {
        Auditoria a = new Auditoria();
        a.setIdUsuario(usuario);
        a.setNombreUsuario(recortar(textoNoVacio(nombreUsuario, "Sistema"), 255));
        a.setRolUsuario(recortar(textoNoVacio(rolUsuario, "Sistema"), 50));
        a.setCategoria(recortar(textoNoVacio(categoria, CATEGORIA_USUARIO), 40));
        a.setAccion(recortar(textoNoVacio(accion, "Operación registrada"), 120));
        a.setEntidad(recortar(textoNoVacio(entidad, "Sistema"), 60));
        a.setIdEntidad(idEntidad);
        a.setDetalle(recortar(textoNoVacio(detalle, "Sin detalle adicional."), 1000));
        a.setFecha(fecha == null ? new Date() : fecha);
        return a;
    }

    public List<Auditoria> consultarRecientes() {
        return dao == null ? Collections.<Auditoria>emptyList() : dao.consultarRecientes();
    }

    public List<Usuario> consultarUsuarios() {
        if (daoUsuario == null) {
            return Collections.emptyList();
        }
        List<Usuario> todos = new ArrayList<>(daoUsuario.findAll());
        todos.sort(Comparator.comparing(
                u -> u.getNombre() == null ? "" : u.getNombre().toLowerCase(Locale.ROOT)));
        return todos;
    }

    public static List<Auditoria> filtrar(List<Auditoria> origen, Integer idUsuario,
                                          String categoria, Date fechaDesde, Date fechaHasta,
                                          String texto) {
        if (origen == null || origen.isEmpty()) {
            return Collections.emptyList();
        }
        String cat = categoria == null ? "" : categoria.trim();
        String txt = normalizar(texto);
        LocalDate desde = aFechaLocal(fechaDesde);
        LocalDate hasta = aFechaLocal(fechaHasta);

        List<Auditoria> resultado = new ArrayList<>();
        for (Auditoria a : origen) {
            if (a == null) {
                continue;
            }
            if (idUsuario != null) {
                if (a.getIdUsuario() == null || !idUsuario.equals(a.getIdUsuario().getIdUsuario())) {
                    continue;
                }
            }
            if (!cat.isEmpty() && !cat.equals(a.getCategoria())) {
                continue;
            }
            if (desde != null || hasta != null) {
                LocalDate fechaReg = aFechaLocal(a.getFecha());
                if (fechaReg == null) {
                    continue;
                }
                if (desde != null && fechaReg.isBefore(desde)) {
                    continue;
                }
                if (hasta != null && fechaReg.isAfter(hasta)) {
                    continue;
                }
            }
            if (!txt.isEmpty()) {
                String combinado = normalizar(
                        (a.getNombreUsuario() == null ? "" : a.getNombreUsuario()) + " "
                        + (a.getRolUsuario() == null ? "" : a.getRolUsuario()) + " "
                        + (a.getCategoria() == null ? "" : a.getCategoria()) + " "
                        + (a.getAccion() == null ? "" : a.getAccion()) + " "
                        + (a.getEntidad() == null ? "" : a.getEntidad()) + " "
                        + (a.getDetalle() == null ? "" : a.getDetalle())
                );
                if (!combinado.contains(txt)) {
                    continue;
                }
            }
            resultado.add(a);
        }
        return resultado;
    }

    private static LocalDate aFechaLocal(Date fecha) {
        if (fecha == null) {
            return null;
        }
        return Instant.ofEpochMilli(fecha.getTime()).atZone(ZONA).toLocalDate();
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    private static String textoNoVacio(String valor, String respaldo) {
        return valor == null || valor.trim().isEmpty() ? respaldo : valor.trim();
    }

    private static String recortar(String texto, int max) {
        if (texto == null || texto.length() <= max) {
            return texto;
        }
        return texto.substring(0, max);
    }
}
