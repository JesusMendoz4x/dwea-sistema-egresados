package CDI;
import logneg.MAuditoria;
import logneg.MCatalogo;
import logneg.MUsuario;
import modelo.*;
import java.util.*;
import java.io.Serializable;
import javax.annotation.PostConstruct;
import javax.ejb.*;
import javax.faces.view.ViewScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;
@Named("aUsuario")
@ViewScoped
public class AUsuario implements Serializable {
    private static final long serialVersionUID = 1L;
    @EJB private MUsuario servicio;
    @EJB private MCatalogo catalogos;
    @EJB private MAuditoria auditoria;
    private String clave;
    private String nuevaCarrera;
    private String rolOriginal;
    private String estadoOriginal;
    public String getClave(){return clave;}public void setClave(String valor){clave=valor;}
    public String getNuevaCarrera(){return nuevaCarrera;}public void setNuevaCarrera(String valor){nuevaCarrera=valor;}
    private Usuario actual = new Usuario();
    private List<Usuario> registros = Collections.emptyList();
    private void error(Exception ex) {
        java.util.logging.Logger.getLogger(getClass().getName()).log(java.util.logging.Level.WARNING, "Operación fallida", ex);
        Throwable causa = ex;
        while (causa.getCause() != null) causa = causa.getCause();
        String mensaje = causa instanceof IllegalArgumentException ? causa.getMessage() : "No se pudo completar la operación. Revisa los datos y la conexión a la base de datos.";
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, mensaje, null));
    }
    @PostConstruct public void cargar() {
        if (!AccesoVista.permitir("/vistas/administracion/usuarios.xhtml", true)) return;

        try { registros = servicio.consultar();
        } catch (Exception ex) { error(ex); }
    }
    public void nuevo() {
        if (!AccesoVista.permitir("/vistas/administracion/usuarios.xhtml", true)) return;
        actual = new Usuario();
        clave = null;
        rolOriginal = null;
        estadoOriginal = null;
    }
    public void editar(Usuario dato) {
        if (!AccesoVista.permitir("/vistas/administracion/usuarios.xhtml", true)) return;
        actual = new Usuario();
        actual.setIdUsuario(dato.getIdUsuario());
        actual.setNombre(dato.getNombre());
        actual.setCorreo(dato.getCorreo());
        actual.setEstado(dato.getEstado());
        actual.setNumeroTarjeta(dato.getNumeroTarjeta());
        actual.setCarrera(dato.getCarrera());
        actual.setAñoEgreso(dato.getAñoEgreso());
        actual.setRol(dato.getRol());
        rolOriginal = dato.getRol();
        estadoOriginal = dato.getEstado();
    }
    public void agregarCarrera() {
        if (!AccesoVista.permitir("/vistas/administracion/usuarios.xhtml", true)) return;
        try {
            catalogos.agregar("carreras", nuevaCarrera);
            actual.setCarrera(nuevaCarrera.trim());
            nuevaCarrera = null;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Carrera agregada."));
        } catch (Exception ex) { error(ex); }
    }
    public void guardar() {
        if (!AccesoVista.permitir("/vistas/administracion/usuarios.xhtml", true)) return;

        try {
            boolean esNuevo = actual.getIdUsuario() == null;
            String nombre = actual.getNombre();
            String correo = actual.getCorreo();
            String rolNuevo = actual.getRol();
            String estadoNuevo = actual.getEstado();
            String rolPrev = rolOriginal;
            String estadoPrev = estadoOriginal;
            servicio.guardar(actual, clave);
            Integer idGuardado = actual.getIdUsuario();
            if (auditoria != null) {
                boolean cambioRol = !esNuevo && rolPrev != null && !rolPrev.equals(rolNuevo);
                boolean cambioEstado = !esNuevo && estadoPrev != null && !estadoPrev.equals(estadoNuevo);
                if (cambioRol) {
                    String detalle = "Se cambió el rol de " + nombre + " (" + correo + ") de «"
                            + rolPrev + "» a «" + rolNuevo + "»"
                            + (cambioEstado ? " y su estado de «" + estadoPrev + "» a «" + estadoNuevo + "»" : "") + ".";
                    auditoria.registrar(AccesoVista.usuarioActual(), MAuditoria.CATEGORIA_CAMBIO_ROL,
                            "Cambio de rol de usuario", "Usuario", idGuardado, detalle);
                } else if (esNuevo) {
                    auditoria.registrar(AccesoVista.usuarioActual(), MAuditoria.CATEGORIA_USUARIO,
                            "Alta de usuario", "Usuario", idGuardado,
                            "Se registró al usuario " + nombre + " (" + correo + ") con rol «"
                                    + rolNuevo + "» y estado «" + estadoNuevo + "».");
                } else {
                    String detalle = "Se actualizó al usuario " + nombre + " (" + correo + "), rol «" + rolNuevo + "»"
                            + (cambioEstado ? ", cambio de estado de «" + estadoPrev + "» a «" + estadoNuevo + "»" : ", estado «" + estadoNuevo + "»")
                            + ".";
                    auditoria.registrar(AccesoVista.usuarioActual(), MAuditoria.CATEGORIA_USUARIO,
                            cambioEstado ? "Cambio de estado de usuario" : "Edición de usuario",
                            "Usuario", idGuardado, detalle);
                }
            }
            nuevo();
            cargar();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Registro guardado."));
        } catch (Exception ex) { error(ex); }
    }
    public Usuario getActual() { return actual; }
    public List<Usuario> getRegistros() { return registros; }
    public void eliminar(Usuario dato) {
        if (!AccesoVista.permitir("/vistas/administracion/usuarios.xhtml", true)) return;
        try {
            Integer idElim = dato.getIdUsuario();
            String nombre = dato.getNombre();
            String correo = dato.getCorreo();
            String rol = dato.getRol();
            servicio.eliminar(idElim);
            if (auditoria != null) {
                auditoria.registrar(AccesoVista.usuarioActual(), MAuditoria.CATEGORIA_USUARIO,
                        "Eliminación de usuario", "Usuario", idElim,
                        "Se eliminó al usuario " + nombre + " (" + correo + "), rol «" + rol + "».");
            }
            nuevo();
            cargar();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Registro eliminado."));
        } catch (Exception ex) { error(ex); }
    }
}
