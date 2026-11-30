package CDI;

import logneg.MAuditoria;
import logneg.MNotificacion;
import modelo.*;
import java.util.*;
import java.io.Serializable;
import javax.annotation.PostConstruct;
import javax.ejb.*;
import javax.faces.view.ViewScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;

@Named("aNotificacion")
@ViewScoped
public class ANotificacion implements Serializable {
    private static final long serialVersionUID = 1L;
    @EJB private MNotificacion servicio;
    @EJB private MAuditoria auditoria;
    private Notificacion actual = crearNueva();
    private List<Notificacion> registros = Collections.emptyList();
    private Integer idUsuario;
    private List<Usuario> opcionesUsuario = Collections.emptyList();
    private String filtroAlcance = "";
    private String filtroTipo = "";
    private String filtroCarrera = "";
    private String filtroTexto = "";

    private static Notificacion crearNueva() {
        Notificacion n = new Notificacion();
        n.setTipo("Aviso");
        n.setAlcance(MNotificacion.ALCANCE_TODOS);
        n.setFechaEmision(new Date());
        return n;
    }

    private void error(Exception ex) {
        java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.WARNING, "Operación fallida", ex);
        Throwable causa = ex;
        while (causa.getCause() != null) causa = causa.getCause();
        String mensaje = causa instanceof IllegalArgumentException ? causa.getMessage() : "No se pudo completar la operación. Revisa los datos y la conexión a la base de datos.";
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, mensaje, null));
    }

    @PostConstruct
    public void cargar() {
        if (!AccesoVista.permitir("/vistas/comunicacion/avisos.xhtml", false)) return;
        try {
            registros = servicio.consultar();
            opcionesUsuario = servicio.consultarUsuario();
        } catch (Exception ex) {
            error(ex);
        }
    }

    public void nuevo() {
        if (!AccesoVista.permitir("/vistas/comunicacion/avisos.xhtml", false)) return;
        actual = crearNueva();
        idUsuario = null;
    }

    public void cambiarAlcance() {
        if (!MNotificacion.ALCANCE_INDIVIDUAL.equals(actual.getAlcance())) {
            idUsuario = null;
        }
        if (!MNotificacion.ALCANCE_CARRERA.equals(actual.getAlcance())) {
            actual.setCarrera(null);
        }
    }

    public void limpiarFiltros() {
        filtroAlcance = "";
        filtroTipo = "";
        filtroCarrera = "";
        filtroTexto = "";
    }

    public void editar(Notificacion dato) {
        if (!AccesoVista.permitir("/vistas/comunicacion/avisos.xhtml", false)) return;
        actual = new Notificacion();
        actual.setIdNotificacion(dato.getIdNotificacion());
        actual.setTitulo(dato.getTitulo());
        actual.setTipo(dato.getTipo() == null || dato.getTipo().trim().isEmpty() ? "Aviso" : dato.getTipo());
        actual.setCuerpo(dato.getCuerpo());
        actual.setAlcance(alcanceEfectivo(dato));
        actual.setCarrera(dato.getCarrera());
        actual.setEnlaceDirecto(dato.getEnlaceDirecto());
        actual.setFechaEmision(dato.getFechaEmision());
        actual.setIdUsuario(dato.getIdUsuario());
        idUsuario = dato.getIdUsuario() == null ? null : dato.getIdUsuario().getIdUsuario();
    }

    public void guardar() {
        if (!AccesoVista.permitir("/vistas/comunicacion/avisos.xhtml", false)) return;
        try {
            boolean esNueva = actual.getIdNotificacion() == null;
            String tipo = actual.getTipo() == null || actual.getTipo().trim().isEmpty() ? "Aviso" : actual.getTipo();
            String titulo = actual.getTitulo();
            String alcance = etiquetaAlcance(actual);
            servicio.guardar(actual, idUsuario);
            Integer idGuardado = actual.getIdNotificacion();
            if (auditoria != null) {
                auditoria.registrar(AccesoVista.usuarioActual(), MAuditoria.CATEGORIA_PUBLICACION,
                        (esNueva ? "Publicación de " : "Edición de ") + tipo.toLowerCase(Locale.ROOT),
                        "Notificacion", idGuardado,
                        (esNueva ? "Se publicó " : "Se editó ") + tipo + " «" + titulo
                                + "» con alcance: " + alcance + ".");
            }
            nuevo();
            cargar();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Publicación guardada."));
        } catch (Exception ex) {
            error(ex);
        }
    }

    public void eliminar(Notificacion dato) {
        if (!AccesoVista.permitir("/vistas/comunicacion/avisos.xhtml", false)) return;
        try {
            Integer idElim = dato.getIdNotificacion();
            String tipo = dato.getTipo() == null || dato.getTipo().trim().isEmpty() ? "Aviso" : dato.getTipo();
            String titulo = dato.getTitulo();
            servicio.eliminar(idElim);
            if (auditoria != null) {
                auditoria.registrar(AccesoVista.usuarioActual(), MAuditoria.CATEGORIA_PUBLICACION,
                        "Eliminación de " + tipo.toLowerCase(Locale.ROOT),
                        "Notificacion", idElim,
                        "Se eliminó " + tipo + " «" + titulo + "».");
            }
            nuevo();
            cargar();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Publicación eliminada."));
        } catch (Exception ex) {
            error(ex);
        }
    }

    public static String alcanceEfectivo(Notificacion dato) {
        if (dato == null || dato.getAlcance() == null || dato.getAlcance().trim().isEmpty()) {
            return MNotificacion.ALCANCE_INDIVIDUAL;
        }
        return dato.getAlcance();
    }

    public static String etiquetaAlcance(Notificacion dato) {
        String alcance = alcanceEfectivo(dato);
        if (MNotificacion.ALCANCE_TODOS.equals(alcance)) return "Todos los egresados";
        if (MNotificacion.ALCANCE_CARRERA.equals(alcance)) return "Por carrera";
        return "Individual";
    }

    public static String etiquetaDestinatario(Notificacion dato) {
        String alcance = alcanceEfectivo(dato);
        if (MNotificacion.ALCANCE_TODOS.equals(alcance)) return "Todos los egresados";
        if (MNotificacion.ALCANCE_CARRERA.equals(alcance)) {
            return dato.getCarrera() == null ? "Sin carrera" : dato.getCarrera();
        }
        return dato != null && dato.getIdUsuario() != null ? dato.getIdUsuario().getNombre() : "Sin destinatario";
    }

    public List<Notificacion> getRegistrosFiltrados() {
        return filtrar(registros, filtroAlcance, filtroTipo, filtroCarrera, filtroTexto);
    }

    public static List<Notificacion> filtrar(List<Notificacion> origen, String alcance,
                                             String tipo, String carrera, String texto) {
        if (origen == null || origen.isEmpty()) return Collections.emptyList();
        String alc = alcance == null ? "" : alcance.trim();
        String tip = tipo == null ? "" : tipo.trim();
        String car = carrera == null ? "" : carrera.trim();
        String txt = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        List<Notificacion> resultado = new ArrayList<>();
        for (Notificacion n : origen) {
            String nAlcance = alcanceEfectivo(n);
            String nTipo = n.getTipo() == null || n.getTipo().trim().isEmpty() ? "Aviso" : n.getTipo();
            if (!alc.isEmpty() && !alc.equals(nAlcance)) continue;
            if (!tip.isEmpty() && !tip.equals(nTipo)) continue;
            if (!car.isEmpty()) {
                if (!MNotificacion.ALCANCE_CARRERA.equals(nAlcance) || !car.equals(n.getCarrera())) continue;
            }
            if (!txt.isEmpty()) {
                String combinado = ((n.getTitulo() == null ? "" : n.getTitulo()) + " "
                        + (n.getCuerpo() == null ? "" : n.getCuerpo()) + " "
                        + etiquetaDestinatario(n)).toLowerCase(Locale.ROOT);
                if (!combinado.contains(txt)) continue;
            }
            resultado.add(n);
        }
        return resultado;
    }

    public List<String> getTipos() { return MNotificacion.TIPOS; }
    public List<String> getAlcances() { return MNotificacion.ALCANCES; }
    public boolean isAlcanceIndividual() { return MNotificacion.ALCANCE_INDIVIDUAL.equals(actual.getAlcance()); }
    public boolean isAlcanceCarrera() { return MNotificacion.ALCANCE_CARRERA.equals(actual.getAlcance()); }
    public boolean isAlcanceTodos() { return MNotificacion.ALCANCE_TODOS.equals(actual.getAlcance()); }

    public Notificacion getActual() { return actual; }
    public List<Notificacion> getRegistros() { return registros; }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer value) { idUsuario = value; }
    public List<Usuario> getOpcionesUsuario() { return opcionesUsuario; }
    public String getFiltroAlcance() { return filtroAlcance; }
    public void setFiltroAlcance(String value) { filtroAlcance = value; }
    public String getFiltroTipo() { return filtroTipo; }
    public void setFiltroTipo(String value) { filtroTipo = value; }
    public String getFiltroCarrera() { return filtroCarrera; }
    public void setFiltroCarrera(String value) { filtroCarrera = value; }
    public String getFiltroTexto() { return filtroTexto; }
    public void setFiltroTexto(String value) { filtroTexto = value; }
}
