package CDI;

import java.util.*;
import java.util.logging.*;
import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import logneg.MAlcanceVacantes;
import modelo.Usuario;

@Named("aAlcanceVacantes")
@RequestScoped
public class AAlcanceVacantes {
    @EJB private MAlcanceVacantes servicio;
    public void registrar() {
        FacesContext contexto = FacesContext.getCurrentInstance();
        Usuario usuario = (Usuario) contexto.getExternalContext().getSessionMap().get("usuarioPanel");
        if (usuario == null || !"Egresado".equals(usuario.getRol())) return;
        String ids = contexto.getExternalContext().getRequestParameterMap().get("vacantesVistas");
        if (ids == null || ids.length() > 600) return;
        try {
            List<Integer> vacantes = new ArrayList<>();
            for (String id : ids.split(",")) vacantes.add(Integer.valueOf(id));
            servicio.registrar(usuario.getIdUsuario(), vacantes);
        } catch (RuntimeException ex) {
            Logger.getLogger(getClass().getName()).log(Level.WARNING, "No se pudo registrar el alcance de vacantes", ex);
        }
    }
}
