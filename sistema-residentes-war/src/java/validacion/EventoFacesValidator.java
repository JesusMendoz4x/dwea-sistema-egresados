package validacion;

import java.util.Date;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import logneg.ValidadorEvento;

@FacesValidator("campoEvento")
public class EventoFacesValidator implements Validator {
    @Override
    public void validate(FacesContext contexto, UIComponent componente, Object valor) {
        String campo = (String) componente.getAttributes().get("campoEvento");
        try {
            switch (campo) {
                case "titulo":
                    ValidadorEvento.validarTitulo((String) valor);
                    break;
                case "descripcion":
                    ValidadorEvento.validarDescripcion((String) valor);
                    break;
                case "sede":
                    ValidadorEvento.validarSede((String) valor);
                    break;
                case "fecha":
                    ValidadorEvento.validarFecha((Date) valor);
                    break;
                default:
                    throw new IllegalStateException("Campo de evento sin regla configurada: " + campo);
            }
        } catch (IllegalArgumentException ex) {
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null));
        }
    }
}
