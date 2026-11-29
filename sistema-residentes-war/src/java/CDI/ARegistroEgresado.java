package CDI;

import java.time.Year;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import logneg.MCatalogo;
import logneg.MRegistroEgresado;
import logneg.MVacante;
import logneg.RegistroEgresadoException;

/** Las contraseñas viven solo en la petición, no en un bean de sesión o de vista. */
@Named("aRegistroEgresado")
@RequestScoped
public class ARegistroEgresado {
    private static final Logger LOGGER = Logger.getLogger(ARegistroEgresado.class.getName());
    @EJB private MRegistroEgresado registro;
    @EJB private MCatalogo catalogos;
    @EJB private logneg.LimiteSolicitudesAcceso limite;
    private String nombre;
    private String correo;
    private String carrera;
    private Integer anio;
    private String clave;
    private String confirmacion;
    private List<String> carreras = Collections.emptyList();
    private boolean disponible;

    @PostConstruct
    public void cargar() {
        try {
            carreras = catalogos.consultar("carreras");
            disponible = !carreras.isEmpty() && registro.isDisponible();
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING, "No se pudo habilitar el registro de egresados", ex);
        }
    }

    public String registrar() {
        FacesContext contexto = FacesContext.getCurrentInstance();
        try {
            javax.servlet.http.HttpServletRequest peticion = (javax.servlet.http.HttpServletRequest) contexto.getExternalContext().getRequest();
            if (!limite.permitir(peticion.getRemoteAddr())) {
                contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Demasiadas solicitudes. Espera unos minutos.", null));
                return null;
            }
            registro.registrar(nombre, correo, carrera, anio, clave, confirmacion);
            contexto.getExternalContext().getFlash().setKeepMessages(true);
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Revisa tu correo e ingresa el código para activar tu cuenta.", null));
            contexto.getExternalContext().getSessionMap().put("correoConfirmacion", correo.trim().toLowerCase(java.util.Locale.ROOT));
            return "/confirmar-correo?faces-redirect=true";
        } catch (RegistroEgresadoException ex) {
            if (ex.getCause() != null) LOGGER.log(Level.WARNING, "No se pudo completar un registro de egresado", ex);
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null));
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING, "Error al registrar egresado", ex);
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "No se pudo crear la cuenta. Intenta de nuevo en unos minutos.", null));
        } finally { clave = null; confirmacion = null; }
        return null;
    }
    public String getNombre() { return nombre; }
    public void setNombre(String valor) { nombre = valor; }
    public String getCorreo() { return correo; }
    public void setCorreo(String valor) { correo = valor; }
    public String getCarrera() { return carrera; }
    public void setCarrera(String valor) { carrera = valor; }
    public Integer getAnio() { return anio; }
    public void setAnio(Integer valor) { anio = valor; }
    public String getClave() { return clave; }
    public void setClave(String valor) { clave = valor; }
    public String getConfirmacion() { return confirmacion; }
    public void setConfirmacion(String valor) { confirmacion = valor; }
    public List<String> getCarreras() { return carreras; }
    public boolean isDisponible() { return disponible; }
    public int getAnioActual() { return Year.now(MVacante.ZONA_VIGENCIA).getValue(); }
}
