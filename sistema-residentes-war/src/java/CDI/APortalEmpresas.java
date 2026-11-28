package CDI;

import java.io.Serializable;
import java.text.Collator;
import java.text.Normalizer;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import logneg.MEmpresa;
import logneg.MVacante;
import modelo.Empresa;

@Named("aPortalEmpresas")
@ViewScoped
public class APortalEmpresas implements Serializable {
    private static final long serialVersionUID = 1L;

    @EJB
    private MEmpresa servicio;
    @EJB
    private MVacante servicioVacantes;
    private List<Empresa> empresas = Collections.emptyList();
    private Map<Integer, Long> vacantesPorEmpresa = Collections.emptyMap();
    private String busqueda;
    private boolean error;

    @PostConstruct
    public void cargar() {
        try {
            Collator orden = Collator.getInstance(new Locale("es", "MX"));
            empresas = servicio.consultar().stream()
                    .sorted((primera, segunda) -> orden.compare(
                            texto(primera.getNombre()), texto(segunda.getNombre())))
                    .collect(Collectors.toList());
            vacantesPorEmpresa = servicioVacantes.consultarVigentesPublicadas().stream()
                    .collect(Collectors.groupingBy(vacante -> vacante.getIdEmpresa().getIdEmpresa(),
                            Collectors.counting()));
        } catch (RuntimeException ex) {
            error = true;
            Logger.getLogger(getClass().getName()).log(Level.WARNING,
                    "No se pudo cargar el directorio de empresas", ex);
        }
    }

    public List<Empresa> getEmpresasFiltradas() {
        String consulta = texto(busqueda);
        return empresas.stream()
                .filter(empresa -> texto(empresa.getNombre()).contains(consulta))
                .collect(Collectors.toList());
    }

    public long contarVacantes(Integer idEmpresa) {
        return vacantesPorEmpresa.getOrDefault(idEmpresa, 0L);
    }

    private String texto(String valor) {
        return valor == null ? "" : Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }

    public String getBusqueda() { return busqueda; }
    public void setBusqueda(String busqueda) { this.busqueda = busqueda; }
    public boolean isError() { return error; }
}
