package validacion;

import java.time.Instant;
import java.util.Date;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import logneg.FechaPublicacion;
import logneg.MEgresado;
import logneg.MReporteEmpleabilidad;
import logneg.MVacante;
import logneg.PeriodoDashboard;
import logneg.ValidadorFormulario;

@FacesValidator("campoFormulario")
public class CampoFormularioFacesValidator implements Validator {
    @Override
    public void validate(FacesContext contexto, UIComponent componente, Object valor) {
        if (valor == null) return;
        Object regla = componente.getAttributes().get("reglaFormulario");
        String etiqueta = (String) componente.getAttributes().get("label");
        if (etiqueta == null || etiqueta.isEmpty()) etiqueta = "Este campo";
        try {
            if ("fechaPublicacion".equals(regla)) {
                FechaPublicacion.validar((Date) valor);
                return;
            }

            if ("anioReporte".equals(regla)) {
                MReporteEmpleabilidad.validarAnioFiltro(((Number) valor).intValue(), etiqueta);
                return;
            }
            if ("fechaHistorica".equals(regla)) {
                PeriodoDashboard.validarFechaHastaHoy(Instant.ofEpochMilli(((Date) valor).getTime())
                        .atZone(MVacante.ZONA_VIGENCIA).toLocalDate(), etiqueta);
                return;
            }
            String texto = (String) valor;
            int maximo = Integer.parseInt(componente.getAttributes().get("limiteFormulario").toString());
            if (((UIInput) componente).isRequired() && !"clave".equals(regla)) {
                ValidadorFormulario.textoObligatorio(texto, etiqueta, maximo);
            } else {
                ValidadorFormulario.validarLongitud(texto, etiqueta, maximo);
            }
            if ("correo".equals(regla)) {
                ValidadorFormulario.validarCorreo(texto);
            } else if ("enlace".equals(regla) && !texto.trim().isEmpty() && !MEgresado.urlValida(texto)) {
                throw new IllegalArgumentException("Escribe un enlace completo con http:// o https://.");
            }
        } catch (IllegalArgumentException ex) {
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null));
        }
    }
}
