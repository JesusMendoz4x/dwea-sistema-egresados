package logneg;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TemporalType;

@Stateless
public class MDashboard {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    public PeriodoDashboard consultarPublicaciones(Date desde, Date hasta) {
        LocalDate inicio = dia(desde), fin = dia(hasta);
        PeriodoDashboard resultado = new PeriodoDashboard(inicio, fin);
        // Cada vacante se cuenta en su primera publicación, sin duplicar republicaciones.
        List<Object[]> filas = em.createQuery("SELECT p.idVacante.idVacante, MIN(p.fechaPublicacion) "
                + "FROM PublicacionVacante p GROUP BY p.idVacante.idVacante "
                + "HAVING MIN(p.fechaPublicacion) >= :desde AND MIN(p.fechaPublicacion) <= :hasta", Object[].class)
                .setParameter("desde", fecha(inicio), TemporalType.DATE)
                .setParameter("hasta", fecha(fin), TemporalType.DATE).getResultList();
        for (Object[] fila : filas) {
            resultado.agregarPublicacion(dia((Date) fila[1]));
        }
        return resultado;
    }

    public static LocalDate dia(Date fecha) {
        return fecha == null ? null : java.time.Instant.ofEpochMilli(fecha.getTime())
                .atZone(MVacante.ZONA_VIGENCIA).toLocalDate();
    }

    public static Date fecha(LocalDate dia) {
        return Date.from(dia.atStartOfDay(MVacante.ZONA_VIGENCIA).toInstant());
    }
}
