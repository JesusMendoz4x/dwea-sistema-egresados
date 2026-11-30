package CDI;

import java.io.ByteArrayInputStream;
import java.io.Serializable;
import java.util.List;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import logneg.MCatalogo;
import logneg.MReporteEmpleabilidad;
import logneg.ReporteEmpleabilidad;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

@Named("aReporteEmpleabilidad")
@ViewScoped
public class AReporteEmpleabilidad implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/vistas/administracion/reportesEmpleabilidad.xhtml";
    private static final Logger LOGGER = Logger.getLogger(AReporteEmpleabilidad.class.getName());

    @EJB private MReporteEmpleabilidad servicio;
    @EJB private MCatalogo catalogos;
    private String carrera;
    private Integer anioDesde;
    private Integer anioHasta;
    private ReporteEmpleabilidad reporte;

    @PostConstruct
    public void validarAcceso() {
        AccesoVista.permitir(VISTA, false);
    }

    public void generar() {
        if (!AccesoVista.permitir(VISTA, false)) return;
        try {
            reporte = servicio.generar(carrera, anioDesde, anioHasta);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Reporte actualizado con datos vigentes.", null));
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "No se pudo generar el reporte de empleabilidad.", ex);
            String mensaje = ex instanceof IllegalArgumentException
                    ? ex.getMessage()
                    : "No se pudo generar el reporte. Revisa los datos y la conexión a la base de datos.";
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, mensaje, null));
        }
    }

    public List<String> getCarreras() {
        return catalogos.consultar("carreras");
    }

    public StreamedContent getArchivoExcel() {
        return archivo("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "reporte-empleabilidad.xlsx", "No se pudo preparar el archivo Excel.",
                () -> ExportadorXlsxEmpleabilidad.generar(reporte));
    }

    public StreamedContent getArchivoPdf() {
        return archivo("application/pdf", "reporte-empleabilidad.pdf", "No se pudo preparar el archivo PDF.",
                () -> ExportadorPdfEmpleabilidad.generar(reporte));
    }

    private StreamedContent archivo(String tipo, String nombre, String mensaje, Supplier<byte[]> generar) {
        if (!AccesoVista.permitir(VISTA, false) || reporte == null) return null;
        try {
            return new DefaultStreamedContent(new ByteArrayInputStream(generar.get()), tipo, nombre);
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, mensaje, ex);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, mensaje, null));
            return null;
        }
    }

    public String getCarrera() { return carrera; }
    public void setCarrera(String carrera) { this.carrera = carrera; }
    public Integer getAnioDesde() { return anioDesde; }
    public void setAnioDesde(Integer anioDesde) { this.anioDesde = anioDesde; }
    public Integer getAnioHasta() { return anioHasta; }
    public void setAnioHasta(Integer anioHasta) { this.anioHasta = anioHasta; }
    public ReporteEmpleabilidad getReporte() { return reporte; }
}
