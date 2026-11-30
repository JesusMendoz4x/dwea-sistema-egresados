package CDI;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import logneg.MComentarioVacante;
import modelo.ComentarioVacante;
import logneg.ContactoChat;
import logneg.MMensaje;
import logneg.MVacante;
import modelo.PublicacionVacante;
import modelo.Usuario;
import modelo.Vacante;

@Named("aPortalEgresado")
@RequestScoped
public class APortalEgresado {
    @EJB
    private MVacante servicio;
    @EJB
    private MMensaje mensajeria;
    @EJB
    private MComentarioVacante comentarios;
    private Map<Integer, List<ComentarioVacante>> comentariosPorVacante;
    private final Map<Integer, String> borradores = new HashMap<>();
    private String errorComentario;
    private List<Integer> vacantesConMeGusta;

    public boolean leGusta(Integer idVacante) {
        if (vacantesConMeGusta == null) {
            Usuario usuario = AccesoVista.usuarioActual();
            vacantesConMeGusta = Collections.emptyList();
            if (usuario != null && "Egresado".equals(usuario.getRol())) {
                try {
                    vacantesConMeGusta = comentarios.consultarMeGusta(usuario.getIdUsuario());
                } catch (RuntimeException ex) {
                    Logger.getLogger(getClass().getName()).log(Level.WARNING, "No se pudieron cargar los Me gusta", ex);
                }
            }
        }
        return vacantesConMeGusta.contains(idVacante);
    }

    public void guardarMeGusta() {
        FacesContext contexto = FacesContext.getCurrentInstance();
        Map<String, String> parametros = contexto.getExternalContext().getRequestParameterMap();
        Usuario usuario = AccesoVista.usuarioActual();
        try {
            Integer vacante = Integer.valueOf(parametros.get("vacanteMeGusta"));
            boolean activo = "true".equals(parametros.get("activarMeGusta"));
            comentarios.guardarMeGusta(vacante, usuario == null ? null : usuario.getIdUsuario(), activo);
            org.primefaces.context.RequestContext.getCurrentInstance().addCallbackParam("meGustaGuardado", true);
        } catch (RuntimeException ex) {
            Logger.getLogger(getClass().getName()).log(Level.WARNING, "No se pudo guardar el Me gusta", ex);
            contexto.validationFailed();
        }
    }

    public List<ComentarioVacante> comentariosDe(Integer idVacante) {
        if (comentariosPorVacante == null) {
            cargarComentarios();
        }
        return comentariosPorVacante.getOrDefault(idVacante, Collections.emptyList());
    }

    private void cargarComentarios() {
        comentariosPorVacante = new HashMap<>();
        try {
            List<Integer> ids = vacantes.stream().map(Vacante::getIdVacante).collect(Collectors.toList());
            for (ComentarioVacante comentario : comentarios.consultar(ids)) {
                comentariosPorVacante.computeIfAbsent(comentario.getIdVacante(), id -> new ArrayList<>())
                        .add(comentario);
            }
        } catch (RuntimeException ex) {
            errorComentario = "No se pudieron cargar los comentarios.";
            Logger.getLogger(getClass().getName()).log(Level.WARNING, errorComentario, ex);
        }
    }

    public void comentar(Integer idVacante) {
        FacesContext contexto = FacesContext.getCurrentInstance();
        Usuario usuario = AccesoVista.usuarioActual();
        try {
            comentarios.comentar(idVacante, usuario == null ? null : usuario.getIdUsuario(),
                    borradores.get(idVacante));
            borradores.remove(idVacante);
            comentariosPorVacante = null;
        } catch (RuntimeException ex) {
            Throwable causa = ex;
            while (causa.getCause() != null) causa = causa.getCause();
            String mensaje = causa instanceof IllegalArgumentException ? causa.getMessage()
                    : "No se pudo publicar el comentario. Intenta de nuevo.";
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, mensaje, null));
        }
    }

    public Map<Integer, String> getBorradores() { return borradores; }
    public String getErrorComentario() { return errorComentario; }

    private List<Vacante> vacantes = Collections.emptyList();
    private ContactoChat contactoVinculacion;
    private boolean error;

    @PostConstruct
    public void cargar() {
        try {
            vacantes = servicio.consultarVigentesPublicadas();
        } catch (RuntimeException ex) {
            error = true;
            Logger.getLogger(getClass().getName()).log(Level.WARNING,
                    "No se pudieron consultar las vacantes vigentes", ex);
        }
        try {
            if (mensajeria != null) {
                contactoVinculacion = mensajeria.obtenerContactoVinculacionPrincipal();
            }
        } catch (RuntimeException ex) {
            Logger.getLogger(getClass().getName()).log(Level.WARNING,
                    "No se pudo consultar el contacto de Vinculación", ex);
        }
    }

    public List<Vacante> getVacantes() {
        return vacantes;
    }

    public Date fechaPublicacion(Vacante vacante) {
        return vacante.getPublicacionVacanteCollection().stream()
                .map(PublicacionVacante::getFechaPublicacion)
                .filter(Objects::nonNull)
                .min(Date::compareTo)
                .orElse(null);
    }

    public String fondoVacante(Integer idVacante) {
        int fondo = idVacante == null ? 2 : 2 + Math.floorMod(idVacante - 1, 5);
        return "fondo" + fondo + ".webp";
    }

    public List<String> listarRequisitos(String requisitos) {
        if (requisitos == null) {
            return Collections.emptyList();
        }
        return Arrays.stream(requisitos.split(","))
                .map(String::trim)
                .filter(requisito -> !requisito.isEmpty())
                .collect(Collectors.toList());
    }

    public boolean cierraPronto(Date vigencia) {
        if (vigencia == null) {
            return false;
        }
        LocalDate hoy = LocalDate.now(MVacante.ZONA_VIGENCIA);
        LocalDate cierre = Instant.ofEpochMilli(vigencia.getTime())
                .atZone(MVacante.ZONA_VIGENCIA).toLocalDate();
        return !cierre.isBefore(hoy) && !cierre.isAfter(hoy.plusDays(7));
    }

    public TimeZone getZonaHoraria() {
        return TimeZone.getDefault();
    }

    public boolean isError() {
        return error;
    }

    public String publicadoPor(Vacante vacante) {
        if (vacante != null && vacante.getIdUsuario() != null) {
            Usuario autor = vacante.getIdUsuario();
            String nombre = autor.getNombre() == null ? "" : autor.getNombre().trim();
            String rol = autor.getRol() == null ? "" : autor.getRol().trim();
            if (!nombre.isEmpty() && !rol.isEmpty()) {
                return nombre + " (" + rol + ")";
            }
            if (!nombre.isEmpty()) {
                return nombre;
            }
        }
        return contactoVinculacion != null
                ? contactoVinculacion.getNombre() + " (Vinculación)"
                : "Área de Vinculación";
    }

    public Integer idContactoPrivado(Vacante vacante) {
        if (vacante != null && vacante.getIdUsuario() != null) {
            Usuario autor = vacante.getIdUsuario();
            if ("Vinculación".equals(autor.getRol()) && "Activo".equals(autor.getEstado())) {
                return autor.getIdUsuario();
            }
        }
        return contactoVinculacion == null ? null : contactoVinculacion.getIdUsuario();
    }

    public String contextoMensajePrivado(Vacante vacante) {
        String puesto = vacante != null && vacante.getPuesto() != null ? vacante.getPuesto().trim() : "esta vacante";
        String empresa = vacante != null && vacante.getIdEmpresa() != null && vacante.getIdEmpresa().getNombre() != null
                ? " (" + vacante.getIdEmpresa().getNombre().trim() + ")" : "";
        return "Hola, tengo una consulta sobre la vacante «" + puesto + "»" + empresa + ": ";
    }
}
