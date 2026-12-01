package CDI;

import java.util.Date;
import java.util.TimeZone;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.ValidatorException;
import javax.inject.Named;
import logneg.FechaPublicacion;
import logneg.MVacante;

@Named("aFechaPublicacion")
@RequestScoped
public class AFechaPublicacion {
    public Date getMinima() {
        return FechaPublicacion.inicioDeHoy();
    }

    public TimeZone getZona() {
        return TimeZone.getTimeZone(MVacante.ZONA_VIGENCIA);
    }

    public void validar(FacesContext contexto, UIComponent campo, Object valor) {
        try {
            FechaPublicacion.validar((Date) valor);
        } catch (IllegalArgumentException ex) {
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null));
        }
    }
}
