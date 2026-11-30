package CDI;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import logneg.MCatalogo;
import logneg.MEgresado;
import modelo.Egresado;
import modelo.EnlacePortafolio;
import modelo.ExperienciaLaboral;
import modelo.FormacionAcademica;
import modelo.Habilidad;
import modelo.Usuario;

@Named("aPerfilEgresado")
@ViewScoped
public class APerfilEgresado implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(APerfilEgresado.class.getName());

    @Inject private AAcceso acceso;
    @EJB private MEgresado egresados;
    @EJB private MCatalogo catalogos;

    private Egresado perfil;
    private String nombre;
    private List<FormacionAcademica> formaciones = new ArrayList<>();
    private List<ExperienciaLaboral> experiencias = new ArrayList<>();
    private List<Habilidad> habilidades = new ArrayList<>();
    private List<EnlacePortafolio> enlaces = new ArrayList<>();
    private List<String> carreras = Collections.emptyList();
    private boolean error;

    @PostConstruct
    public void cargar() {
        Usuario usuario = usuarioActual();
        if (usuario == null) {
            return;
        }
        try {
            nombre = usuario.getNombre();
            perfil = egresados.consultarPerfilCompleto(usuario.getIdUsuario());
            carreras = catalogos.consultar("carreras");
            if (perfil != null) {
                formaciones = copiar(perfil.getFormacionAcademicaCollection());
                experiencias = copiar(perfil.getExperienciaLaboralCollection());
                habilidades = copiar(perfil.getHabilidadCollection());
                enlaces = copiar(perfil.getEnlacePortafolioCollection());
            }
        } catch (RuntimeException ex) {
            error = true;
            LOGGER.log(Level.WARNING, "No se pudo cargar el perfil propio", ex);
        }
    }

    public void guardar() {
        Usuario usuario = usuarioActual();
        if (!isPuedeEditar() || usuario == null) {
            FacesContext contexto = FacesContext.getCurrentInstance();
            if (contexto != null) {
                contexto.validationFailed();
            }
            mensaje(FacesMessage.SEVERITY_ERROR, "Solo una cuenta de egresado aprobada puede editar su perfil.");
            return;
        }
        try {
            egresados.guardarPerfil(perfil.getIdEgresado(), nombre, perfil.getTelefono(), perfil.getCiudad(),
                    perfil.getResumen(), perfil.getCarrera(), perfil.getAñoEgreso(),
                    formaciones, experiencias, habilidades, enlaces);
            usuario.setNombre(nombre.trim());
            cargarPerfilActualizado(usuario);
            mensaje(FacesMessage.SEVERITY_INFO,
                    "Tu perfil se guardó y fue enviado a revisión del directivo.");
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "No se pudo guardar el perfil profesional", ex);
            FacesContext contexto = FacesContext.getCurrentInstance();
            if (contexto != null) {
                contexto.validationFailed();
            }
            Throwable causa = ex;
            while (causa.getCause() != null) {
                causa = causa.getCause();
            }
            String texto = causa instanceof IllegalArgumentException
                    ? causa.getMessage()
                    : "No se pudo guardar el perfil. Verifica los datos y que la actualización de HU4/HU5 de la base de datos esté aplicada.";
            mensaje(FacesMessage.SEVERITY_ERROR, texto);
        }
    }

    private void cargarPerfilActualizado(Usuario usuario) {
        perfil = egresados.consultarPerfilCompleto(usuario.getIdUsuario());
        if (perfil != null) {
            formaciones = copiar(perfil.getFormacionAcademicaCollection());
            experiencias = copiar(perfil.getExperienciaLaboralCollection());
            habilidades = copiar(perfil.getHabilidadCollection());
            enlaces = copiar(perfil.getEnlacePortafolioCollection());
        }
    }

    private Usuario usuarioActual() {
        Usuario usuario = acceso == null ? null : acceso.getUsuario();
        return usuario != null && "Egresado".equals(usuario.getRol()) ? usuario : null;
    }

    private static <T> List<T> copiar(Collection<T> elementos) {
        return elementos == null ? new ArrayList<T>() : new ArrayList<>(elementos);
    }

    private void mensaje(FacesMessage.Severity severidad, String texto) {
        FacesContext contexto = FacesContext.getCurrentInstance();
        if (contexto != null) {
            contexto.addMessage(null, new FacesMessage(severidad, texto, null));
        }
    }

    public void agregarFormacion() { formaciones.add(new FormacionAcademica()); }
    public void quitarFormacion(int indice) { quitar(formaciones, indice); }
    public void agregarExperiencia() { experiencias.add(new ExperienciaLaboral()); }
    public void quitarExperiencia(int indice) { quitar(experiencias, indice); }
    public void agregarHabilidad() { habilidades.add(new Habilidad()); }
    public void quitarHabilidad(int indice) { quitar(habilidades, indice); }
    public void agregarEnlace() { enlaces.add(new EnlacePortafolio()); }
    public void quitarEnlace(int indice) { quitar(enlaces, indice); }

    private static <T> void quitar(List<T> lista, int indice) {
        if (indice >= 0 && indice < lista.size()) {
            lista.remove(indice);
        }
    }

    public boolean isPuedeEditar() {
        Usuario usuario = usuarioActual();
        return !error && perfil != null && usuario != null && "Activo".equals(usuario.getEstado());
    }

    public Egresado getPerfil() { return perfil; }
    public String getNombre() { return nombre; }
    public void setNombre(String valor) { nombre = valor; }
    public List<FormacionAcademica> getFormaciones() { return formaciones; }
    public List<ExperienciaLaboral> getExperiencias() { return experiencias; }
    public List<Habilidad> getHabilidades() { return habilidades; }
    public List<EnlacePortafolio> getEnlaces() { return enlaces; }
    public List<String> getCarreras() { return carreras; }
    public boolean isError() { return error; }
}
