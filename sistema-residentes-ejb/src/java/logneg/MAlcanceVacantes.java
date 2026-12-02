package logneg;

import java.time.LocalDate;
import java.util.*;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.*;
import modelo.Usuario;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
public class MAlcanceVacantes {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    public void registrar(Integer idUsuario, List<Integer> vacantes) {
        Usuario usuario = idUsuario == null ? null : em.find(Usuario.class, idUsuario);
        if (usuario == null || !"Egresado".equals(usuario.getRol()) || vacantes.size() > 50) {
            return;
        }
        if (!tablaDisponible()) {
            return;
        }
        Date hoy = MDashboard.fecha(LocalDate.now(MVacante.ZONA_VIGENCIA));
        for (Integer id : new HashSet<>(vacantes)) {
            // INSERT IGNORE hace idempotentes las recargas y las peticiones simultáneas.
            em.createNativeQuery("INSERT IGNORE INTO visualizacionVacante (idVacante, idUsuario, fecha) "
                    + "SELECT v.idVacante, ?1, ?2 FROM Vacante v WHERE v.idVacante = ?3 "
                    + "AND v.vigencia >= ?2 AND EXISTS (SELECT 1 FROM publicacionVacante p "
                    + "WHERE p.idVacante = v.idVacante AND p.fechaPublicacion <= ?2)")
                    .setParameter(1, idUsuario).setParameter(2, hoy, TemporalType.DATE)
                    .setParameter(3, id).executeUpdate();
        }
    }

    private boolean tablaDisponible() {
        // La medición es opcional mientras se aplica la migración 002.
        Number tablas = (Number) em.createNativeQuery(
                "SELECT COUNT(*) FROM information_schema.TABLES "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'visualizacionVacante'")
                .getSingleResult();
        return tablas.longValue() > 0;
    }

    public PeriodoDashboard consultar(Date desde, Date hasta) {
        LocalDate inicio = MDashboard.dia(desde), fin = MDashboard.dia(hasta);
        PeriodoDashboard resultado = new PeriodoDashboard(inicio, fin);
        if (!tablaDisponible()) {
            return null;
        }
        Object[] totales = em.createQuery("SELECT COUNT(DISTINCT v.idUsuario), COUNT(v) "
                + "FROM VisualizacionVacante v WHERE v.fecha >= :desde AND v.fecha <= :hasta", Object[].class)
                .setParameter("desde", MDashboard.fecha(inicio), TemporalType.DATE)
                .setParameter("hasta", MDashboard.fecha(fin), TemporalType.DATE).getSingleResult();
        resultado.setEgresadosAlcanzados(((Number) totales[0]).longValue());
        resultado.setVisualizaciones(((Number) totales[1]).longValue());
        String grupo = resultado.isMensual() ? "FUNCTION('YEAR', v.fecha), FUNCTION('MONTH', v.fecha)" : "v.fecha";
        List<Object[]> filas = em.createQuery("SELECT MIN(v.fecha), COUNT(DISTINCT v.idUsuario), COUNT(v) "
                + "FROM VisualizacionVacante v WHERE v.fecha >= :desde AND v.fecha <= :hasta GROUP BY " + grupo, Object[].class)
                .setParameter("desde", MDashboard.fecha(inicio), TemporalType.DATE)
                .setParameter("hasta", MDashboard.fecha(fin), TemporalType.DATE).getResultList();
        for (Object[] fila : filas) {
            LocalDate fecha = MDashboard.dia((Date) fila[0]);
            resultado.agregarAlcance(fecha, ((Number) fila[1]).longValue());
            resultado.agregarVisualizaciones(fecha, ((Number) fila[2]).longValue());
        }
        return resultado;
    }
}
