package CDI;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import logneg.MVacante;
import modelo.Vacante;

@Named("aPortalEgresado")
@RequestScoped
public class APortalEgresado {
    @EJB
    private MVacante servicio;
    private List<Vacante> vacantes = Collections.emptyList();
    private boolean error;

    @PostConstruct
    public void cargar() {
        try {
            vacantes = servicio.consultarVigentesPublicadas();
        } catch (RuntimeException ex) {
            error = true;
            Logger.getLogger(getClass().getName()).log(Level.WARNING,
                    "No se pudieron consultar las vacantes vigentes", ex);
        }
    }

    public List<Vacante> getVacantes() {
        return vacantes;
    }

    public String fondoVacante(Integer idVacante) {
        int fondo = idVacante == null ? 2 : 2 + Math.floorMod(idVacante - 1, 4);
        return "fondo" + fondo + ".webp";
    }

    public List<String> listarRequisitos(String requisitos) {
        if (requisitos == null) {
            return Collections.emptyList();
        }
        return Arrays.stream(requisitos.split(","))
                .map(String::trim)
                .filter(requisito -> !requisito.isEmpty())
                .collect(Collectors.toList());
    }

    public TimeZone getZonaHoraria() {
        return TimeZone.getDefault();
    }

    public boolean isError() {
        return error;
    }
}
