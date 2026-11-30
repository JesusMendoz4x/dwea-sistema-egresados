package CDI;

import java.io.Serializable;
import javax.ejb.EJB;
import javax.inject.Named;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.faces.application.FacesMessage;
import modelo.Usuario;
import logneg.MAcceso;

@Named("aAcceso")
@SessionScoped
public class AAcceso implements Serializable {
    private static final long serialVersionUID = 1L;
    @EJB private MAcceso servicio;
    private String correo;
    private String clave;
    public String entrar() {
        try {
            logneg.AccesoAutenticado resultado = servicio.autenticarSesion(correo, clave);
            Usuario usuario = resultado == null ? null : resultado.getUsuario();
            if (usuario != null && ("Administrador".equals(usuario.getRol()) || "Vinculación".equals(usuario.getRol()) || "Egresado".equals(usuario.getRol()))) {
                long version = resultado.getVersion();
                FacesContext contexto = FacesContext.getCurrentInstance();
                contexto.getExternalContext().invalidateSession();
                contexto.getExternalContext().getSessionMap().put("usuarioPanel", usuario);
                contexto.getExternalContext().getSessionMap().put("versionAcceso", version);
                return "Egresado".equals(usuario.getRol()) ? "/vistas/egresado/vacantes?faces-redirect=true" : "/vistas/dashboard?faces-redirect=true";
            }
            // Credenciales correctas pero la cuenta aún no puede entrar: explica el motivo.
            Usuario credenciales = servicio.autenticarCredenciales(correo, clave);
            if (credenciales != null && !"Activo".equals(credenciales.getEstado())) {
                String texto = "Pendiente".equals(credenciales.getEstado())
                        ? "Tu registro está en revisión. Podrás acceder a la plataforma cuando un directivo lo apruebe."
                        : "Tu cuenta no está activa. Contacta a la coordinación de egresados.";
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, texto, null));
                return null;
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(getClass().getName()).warning("No se pudo completar el acceso.");
        } finally { clave = null; }
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Datos incorrectos o cuenta sin confirmar. Si te registraste, confirma tu correo.", null));
        return null;
    }
    public String salir() { FacesContext.getCurrentInstance().getExternalContext().invalidateSession(); return "/login?faces-redirect=true"; }
    public String getCorreo() { return correo; }
    public void setCorreo(String v) { correo = v; }
    public String getClave() { return clave; }
    public void setClave(String v) { clave = v; }
    public Usuario getUsuario() { return (Usuario) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuarioPanel"); }
}
