package CDI;

import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;
import logneg.MEgresado;
import modelo.Egresado;
import modelo.Usuario;

@Named("aPerfilEgresado")
@RequestScoped
public class APerfilEgresado {
    @Inject private AAcceso acceso;
    @EJB private MEgresado egresados;
    private Egresado perfil;
    private boolean error;
    @PostConstruct
    public void cargar() {
        Usuario usuario = acceso.getUsuario();
        if (usuario == null || !"Egresado".equals(usuario.getRol())) return;
        try { perfil = egresados.consultarPorUsuario(usuario.getIdUsuario()); }
        catch (RuntimeException ex) {
            error = true;
            Logger.getLogger(getClass().getName()).log(Level.WARNING, "No se pudo cargar el perfil propio", ex);
        }
    }
    public Egresado getPerfil() { return perfil; }
    public boolean isError() { return error; }
}
