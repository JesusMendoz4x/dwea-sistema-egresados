package CDI;

import java.util.Date;
import java.util.TimeZone;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import logneg.FechaPublicacion;
import logneg.MVacante;

@Named("aFechaPublicacion")
@RequestScoped
public class AFechaPublicacion {
    public Date getMinima() {
        return FechaPublicacion.inicioDeHoy();
    }

    public TimeZone getZona() {
        return TimeZone.getTimeZone(MVacante.ZONA_VIGENCIA);
    }
}
