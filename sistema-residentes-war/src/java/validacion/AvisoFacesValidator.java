package validacion;

import java.util.Date;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import logneg.ValidadorAviso;

@FacesValidator("campoAviso")
public class AvisoFacesValidator implements Validator {
    @Override
    public void validate(FacesContext contexto, UIComponent componente, Object valor) {
        String campo = (String) componente.getAttributes().get("campoAviso");
        try {
            switch (campo) {
                case "titulo":
                    ValidadorAviso.validarTitulo((String) valor);
                    break;
                case "contenido":
                    ValidadorAviso.validarContenido((String) valor);
                    break;
                case "fecha":
                    ValidadorAviso.validarFecha((Date) valor);
                    break;
                default:
                    throw new IllegalStateException("Campo de aviso sin regla configurada: " + campo);
            }
        } catch (IllegalArgumentException ex) {
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null));
        }
    }
}
