package validacion;

import java.util.List;
import java.util.stream.Collectors;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import logneg.ValidadorVacante;

@FacesValidator("campoVacante")
public class VacanteFacesValidator implements Validator {
    @Override
    public void validate(FacesContext contexto, UIComponent componente, Object valor) {
        Object campo = componente.getAttributes().get("campoVacante");
        try {
            if ("puesto".equals(campo)) {
                ValidadorVacante.validarPuesto((String) valor);
            } else if ("descripcion".equals(campo)) {
                ValidadorVacante.validarDescripcion((String) valor);
            } else if ("requisitos".equals(campo)) {
                List<?> requisitos = (List<?>) valor;
                String texto = requisitos == null ? null : requisitos.stream()
                        .map(String.class::cast).collect(Collectors.joining(", "));
                ValidadorVacante.validarRequisitos(texto, ((UIInput) componente).isRequired());
            } else {
                throw new IllegalStateException("Campo de vacante sin regla configurada: " + campo);
            }
        } catch (IllegalArgumentException ex) {
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null));
        }
    }
}
