package CDI;

import java.io.Serializable;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import logneg.ContactoChat;
import logneg.MMensaje;
import modelo.Conversacion;
import modelo.Mensaje;
import modelo.Usuario;

@Named("aChat")
@ViewScoped
public class AChat implements Serializable {
    private static final long serialVersionUID = 1L;
    @EJB private MMensaje servicio;
    private List<Conversacion> conversaciones = Collections.emptyList();
    private List<Mensaje> mensajes = Collections.emptyList();
    private Map<Integer, Long> noLeidosPorConversacion = Collections.emptyMap();
    private Conversacion seleccionada;
    private String contenido;
    private String busqueda;

    private boolean vistaContactos;
    private boolean enHilo;
    private List<ContactoChat> contactos = Collections.emptyList();
    private String filtroContactoNombre = "";
    private String filtroContactoCarrera = "";
    private String filtroContactoAnio = "";

    private Usuario usuario() {
        return (Usuario) FacesContext.getCurrentInstance().getExternalContext()
                .getSessionMap().get("usuarioPanel");
    }

    private boolean permitido() {
        FacesContext contexto = FacesContext.getCurrentInstance();
        if (contexto == null || contexto.getViewRoot() == null) {
            return false;
        }
        String vista = contexto.getViewRoot().getViewId();
        if ("/vistas/egresado/mensajeria.xhtml".equals(vista)
                || "/vistas/egresado/chat-panel.xhtml".equals(vista)) {
            Usuario actual = usuario();
            return actual != null && "Egresado".equals(actual.getRol());
        }
        return AccesoVista.permitir("/vistas/comunicacion/mensajeria.xhtml", false);
    }

    private void error(Exception ex) {
        java.util.logging.Logger.getLogger(getClass().getName()).log(
                java.util.logging.Level.WARNING, "No se pudo completar la operación de chat", ex);
        Throwable causa = ex;
        while (causa.getCause() != null) causa = causa.getCause();
        FacesContext contexto = FacesContext.getCurrentInstance();
        contexto.validationFailed();
        contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                causa instanceof IllegalArgumentException ? causa.getMessage()
                : "No se pudo actualizar el chat. Intenta nuevamente.", null));
    }

    private boolean esPanelCompacto() {
        FacesContext contexto = FacesContext.getCurrentInstance();
        return contexto != null && contexto.getViewRoot() != null
                && "/vistas/egresado/chat-panel.xhtml".equals(contexto.getViewRoot().getViewId());
    }

    @PostConstruct
    public void cargar() {
        if (!permitido()) return;
        try {
            Map<String, String> params = FacesContext.getCurrentInstance()
                    .getExternalContext().getRequestParameterMap();
            String contactoParam = params.get("contacto");
            String contextoParam = params.get("contexto");
            if (contactoParam != null && !contactoParam.trim().isEmpty()) {
                try {
                    Integer idContacto = Integer.valueOf(contactoParam.trim());
                    seleccionada = servicio.abrirOCrearConversacion(usuario().getIdUsuario(), idContacto);
                    enHilo = true;
                    vistaContactos = false;
                    if (contextoParam != null && !contextoParam.trim().isEmpty()) {
                        String borrador = contextoParam.trim();
                        contenido = borrador.length() > 1000 ? borrador.substring(0, 1000) : borrador;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            recargar();
        } catch (Exception ex) { error(ex); }
    }

    private void recargar() {
        Integer idUsuario = usuario().getIdUsuario();
        Integer id = seleccionada == null ? null : seleccionada.getIdConversacion();
        conversaciones = servicio.consultarConversacionesUsuario(idUsuario);
        seleccionada = null;
        for (Conversacion c : conversaciones) {
            if (c.getIdConversacion().equals(id)) { seleccionada = c; break; }
        }
        if (!esPanelCompacto() && id == null && !conversaciones.isEmpty()) seleccionada = conversaciones.get(0);
        if (id != null && seleccionada == null) {
            contenido = null;
            enHilo = false;
            FacesContext.getCurrentInstance().getPartialViewContext().getRenderIds()
                    .add("gestionChat:compositor");
        }
        if (seleccionada != null) {
            servicio.marcarConversacionLeida(seleccionada.getIdConversacion(), idUsuario);
            mensajes = servicio.consultarMensajesConversacion(seleccionada.getIdConversacion(), idUsuario);
        } else {
            mensajes = Collections.emptyList();
        }
        noLeidosPorConversacion = servicio.contarNoLeidosPorConversacion(idUsuario);
    }

    public void actualizar() {
        if (!permitido()) return;
        try { recargar(); } catch (Exception ex) { error(ex); }
    }

    public void mostrarConversaciones() {
        vistaContactos = false;
    }

    public void mostrarContactos() {
        if (!permitido()) return;
        try {
            contactos = servicio.consultarDirectorioContactos(usuario().getIdUsuario());
            vistaContactos = true;
        } catch (Exception ex) { error(ex); }
    }

    public void limpiarFiltrosContacto() {
        filtroContactoNombre = "";
        filtroContactoCarrera = "";
        filtroContactoAnio = "";
    }

    public void volverALista() {
        enHilo = false;
        vistaContactos = false;
    }

    public void abrirChatCon(Integer idContacto) {
        if (!permitido()) return;
        try {
            Conversacion conv = servicio.abrirOCrearConversacion(usuario().getIdUsuario(), idContacto);
            seleccionada = conv;
            vistaContactos = false;
            enHilo = true;
            contenido = null;
            recargar();
        } catch (Exception ex) { error(ex); }
    }

    public void seleccionar(Conversacion conversacion) {
        if (!permitido()) return;
        try {
            Integer idUsuario = usuario().getIdUsuario();
            servicio.marcarConversacionLeida(conversacion.getIdConversacion(), idUsuario);
            List<Mensaje> historial = servicio.consultarMensajesConversacion(
                    conversacion.getIdConversacion(), idUsuario);
            if (seleccionada == null || !seleccionada.getIdConversacion().equals(conversacion.getIdConversacion())) {
                contenido = null;
            }
            seleccionada = conversacion;
            enHilo = true;
            mensajes = historial;
            noLeidosPorConversacion = servicio.contarNoLeidosPorConversacion(idUsuario);
        } catch (Exception ex) { error(ex); }
    }

    public void enviar() {
        if (!permitido()) return;
        try {
            servicio.enviarMensaje(contenido, seleccionada == null ? null : seleccionada.getIdConversacion(),
                    usuario().getIdUsuario());
        } catch (Exception ex) { error(ex); return; }
        contenido = null;
        try { recargar(); } catch (Exception ex) { error(ex); }
    }

    private static String normalizar(String texto) {
        if (texto == null) return "";
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .trim().toLowerCase(Locale.ROOT);
    }

    public static List<ContactoChat> filtrarContactos(List<ContactoChat> origen, String nombre,
                                                      String carrera, String anio) {
        if (origen == null || origen.isEmpty()) return Collections.emptyList();
        String nom = normalizar(nombre);
        String car = carrera == null ? "" : carrera.trim();
        String an = anio == null ? "" : anio.trim();
        List<ContactoChat> resultado = new ArrayList<>();
        for (ContactoChat c : origen) {
            if (!car.isEmpty()) {
                if (c.getCarrera() == null || !car.equals(c.getCarrera())) continue;
            }
            if (!an.isEmpty()) {
                if (c.getAnioEgreso() == null || !an.equals(String.valueOf(c.getAnioEgreso()))) continue;
            }
            if (!nom.isEmpty()) {
                String texto = normalizar((c.getNombre() == null ? "" : c.getNombre()) + " "
                        + (c.getCorreo() == null ? "" : c.getCorreo()) + " "
                        + (c.getCarrera() == null ? "" : c.getCarrera()));
                if (!texto.contains(nom)) continue;
            }
            resultado.add(c);
        }
        return resultado;
    }

    public List<ContactoChat> getContactosFiltrados() {
        return filtrarContactos(contactos, filtroContactoNombre, filtroContactoCarrera, filtroContactoAnio);
    }

    public List<String> getAniosDisponibles() {
        TreeSet<Integer> anios = new TreeSet<>(Collections.reverseOrder());
        for (ContactoChat c : contactos) {
            if (c.getAnioEgreso() != null) anios.add(c.getAnioEgreso());
        }
        List<String> salida = new ArrayList<>(anios.size());
        for (Integer a : anios) salida.add(String.valueOf(a));
        return salida;
    }

    public boolean isHayFiltrosContacto() {
        return (filtroContactoNombre != null && !filtroContactoNombre.trim().isEmpty())
                || (filtroContactoCarrera != null && !filtroContactoCarrera.trim().isEmpty())
                || (filtroContactoAnio != null && !filtroContactoAnio.trim().isEmpty());
    }

    public boolean isEsDirectivo() {
        Usuario u = usuario();
        return u != null && ("Administrador".equals(u.getRol()) || "Vinculación".equals(u.getRol()));
    }

    public long noLeidosDe(Conversacion conversacion) {
        if (conversacion == null || conversacion.getIdConversacion() == null) return 0L;
        Long valor = noLeidosPorConversacion.get(conversacion.getIdConversacion());
        return valor == null ? 0L : valor;
    }

    public boolean esPropio(Mensaje mensaje) {
        return mensaje.getIdUsuario() != null
                && usuario().getIdUsuario().equals(mensaje.getIdUsuario().getIdUsuario());
    }

    private Usuario otroUsuario(Conversacion conversacion) {
        return usuario().getIdUsuario().equals(conversacion.getIdUsuario1().getIdUsuario())
                ? conversacion.getIdUsuario2() : conversacion.getIdUsuario1();
    }

    public String destinatario(Conversacion conversacion) {
        return otroUsuario(conversacion).getNombre();
    }

    public String rolDestinatario(Conversacion conversacion) {
        String rol = otroUsuario(conversacion).getRol();
        return rol == null ? "" : rol;
    }

    public String iniciales(Conversacion conversacion) {
        return inicialesTexto(destinatario(conversacion));
    }

    public String inicialesTexto(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) return "?";
        String[] partes = nombre.trim().split("\\s+");
        String letras = partes[0].substring(0, 1);
        if (partes.length > 1) letras += partes[partes.length - 1].substring(0, 1);
        return letras.toUpperCase(Locale.ROOT);
    }

    public boolean estaSeleccionada(Conversacion conversacion) {
        return seleccionada != null && seleccionada.getIdConversacion().equals(conversacion.getIdConversacion());
    }

    public List<Conversacion> getConversacionesFiltradas() {
        if (busqueda == null || busqueda.trim().isEmpty()) return conversaciones;
        String texto = normalizar(busqueda);
        List<Conversacion> filtradas = new ArrayList<>();
        for (Conversacion c : conversaciones) {
            if (normalizar(destinatario(c) + " " + rolDestinatario(c)).contains(texto)) filtradas.add(c);
        }
        return filtradas;
    }

    public boolean isPuedeEnviar() { return seleccionada != null && "Abierta".equals(seleccionada.getEstadoConversacion()); }
    public List<Conversacion> getConversaciones() { return conversaciones; }
    public List<Mensaje> getMensajes() { return mensajes; }
    public Conversacion getSeleccionada() { return seleccionada; }
    public String getContenido() { return contenido; }
    public void setContenido(String valor) { contenido = valor; }
    public String getBusqueda() { return busqueda; }
    public void setBusqueda(String valor) { busqueda = valor; }
    public boolean isVistaContactos() { return vistaContactos; }
    public boolean isEnHilo() { return enHilo; }
    public String getFiltroContactoNombre() { return filtroContactoNombre; }
    public void setFiltroContactoNombre(String valor) { filtroContactoNombre = valor == null ? "" : valor; }
    public String getFiltroContactoCarrera() { return filtroContactoCarrera; }
    public void setFiltroContactoCarrera(String valor) { filtroContactoCarrera = valor == null ? "" : valor; }
    public String getFiltroContactoAnio() { return filtroContactoAnio; }
    public void setFiltroContactoAnio(String valor) { filtroContactoAnio = valor == null ? "" : valor.trim(); }
}
