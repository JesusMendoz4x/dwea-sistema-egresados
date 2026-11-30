package CDI;

import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;
import logneg.*;

@Named("aTokensAcceso")
@RequestScoped
public class ATokensAcceso {
    @EJB private MTokensAcceso tokens;
    @EJB private LimiteSolicitudesAcceso limite;
    private String correo;
    private String codigo;
    private String clave;
    private String confirmacion;
    private boolean solicitado;
    private boolean disponible;

    @PostConstruct
    public void cargar() {
        Object pendiente = sesion().get(llave());
        if (pendiente instanceof String) { correo = (String) pendiente; solicitado = true; }
        try { disponible = tokens.isDisponible(); }
        catch (RuntimeException ex) { Logger.getLogger(getClass().getName()).warning("No se pudo consultar la disponibilidad de códigos de acceso."); }
    }
    private FacesContext contexto() { return FacesContext.getCurrentInstance(); }
    private Map<String, Object> sesion() { return contexto().getExternalContext().getSessionMap(); }
    public boolean isRecuperacion() { return "/recuperar-clave.xhtml".equals(contexto().getViewRoot().getViewId()); }
    private String llave() { return isRecuperacion() ? "correoRecuperacion" : "correoConfirmacion"; }
    private String ruta() { return isRecuperacion() ? "/recuperar-clave" : "/confirmar-correo"; }
    private String tipo() { return isRecuperacion() ? MTokensAcceso.RECUPERAR : MTokensAcceso.CONFIRMAR; }
    private boolean permitir() {
        HttpServletRequest peticion = (HttpServletRequest) contexto().getExternalContext().getRequest();
        return limite.permitir(peticion.getRemoteAddr());
    }
    private void mensaje(String texto, boolean error) {
        contexto().addMessage(null, new FacesMessage(error ? FacesMessage.SEVERITY_ERROR : FacesMessage.SEVERITY_INFO, texto, null));
    }
    public String solicitar() {
        try {
            if (!permitir()) { mensaje("Demasiadas solicitudes. Espera unos minutos antes de intentar de nuevo.", true); return null; }
            correo = correo == null ? null : correo.trim();
            if (correo == null || correo.length() > 255 || !correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
                mensaje("Escribe un correo electrónico válido.", true); return null;
            }
            tokens.solicitar(correo, tipo());
            sesion().put(llave(), correo.trim().toLowerCase(Locale.ROOT));
            contexto().getExternalContext().getFlash().setKeepMessages(true);
            mensaje("Si la cuenta corresponde a esta solicitud, recibirás un código. Revisa también la carpeta de spam. Si acabas de pedir uno, espera antes de reenviar.", false);
            return ruta() + "?faces-redirect=true";
        } catch (TokenAccesoException ex) { mensaje(ex.getMessage(), true); }
        catch (RuntimeException ex) { mensaje("No se pudo procesar la solicitud. Intenta más tarde.", true); }
        return null;
    }
    public String validar() {
        try {
            if (!permitir()) { mensaje("Demasiadas solicitudes. Espera unos minutos.", true); return null; }
            if (isRecuperacion()) tokens.recuperar(correo, codigo, clave, confirmacion);
            else tokens.confirmar(correo, codigo);
            sesion().remove(llave());
            // También se invalida la sesión del navegador que termina la recuperación.
            if (isRecuperacion()) contexto().getExternalContext().invalidateSession();
            contexto().getExternalContext().getFlash().setKeepMessages(true);
            mensaje(isRecuperacion() ? "Contraseña actualizada. Inicia sesión con tu nueva contraseña." : "Correo confirmado. Tu registro quedó en revisión: podrás acceder cuando un directivo lo apruebe.", false);
            return "/login?faces-redirect=true";
        } catch (TokenAccesoException ex) { mensaje(ex.getMessage(), true); }
        catch (RuntimeException ex) { mensaje("No se pudo completar la operación. Intenta más tarde.", true); }
        finally { codigo = null; clave = null; confirmacion = null; }
        return null;
    }
    public String cambiarCorreo() { sesion().remove(llave()); return ruta() + "?faces-redirect=true"; }
    public String getCorreo() { return correo; }
    public void setCorreo(String v) { correo = v; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String v) { codigo = v; }
    public String getClave() { return clave; }
    public void setClave(String v) { clave = v; }
    public String getConfirmacion() { return confirmacion; }
    public void setConfirmacion(String v) { confirmacion = v; }
    public boolean isSolicitado() { return solicitado; }
    public boolean isDisponible() { return disponible; }
}
