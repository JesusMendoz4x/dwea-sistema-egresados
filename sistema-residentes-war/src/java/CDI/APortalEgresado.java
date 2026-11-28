package CDI;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import logneg.MVacante;
import modelo.PublicacionVacante;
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

    public Date fechaPublicacion(Vacante vacante) {
        return vacante.getPublicacionVacanteCollection().stream()
                .map(PublicacionVacante::getFechaPublicacion)
                .filter(Objects::nonNull)
                .min(Date::compareTo)
                .orElse(null);
    }

    public String fondoVacante(Integer idVacante) {
        int fondo = idVacante == null ? 2 : 2 + Math.floorMod(idVacante - 1, 5);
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

    public boolean cierraPronto(Date vigencia) {
        if (vigencia == null) {
            return false;
        }
        LocalDate hoy = LocalDate.now(MVacante.ZONA_VIGENCIA);
        LocalDate cierre = Instant.ofEpochMilli(vigencia.getTime())
                .atZone(MVacante.ZONA_VIGENCIA).toLocalDate();
        return !cierre.isBefore(hoy) && !cierre.isAfter(hoy.plusDays(7));
    }

    public TimeZone getZonaHoraria() {
        return TimeZone.getDefault();
    }

    public boolean isError() {
        return error;
    }
}
