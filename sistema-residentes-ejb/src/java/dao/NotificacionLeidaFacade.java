package dao;

import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TemporalType;
import modelo.NotificacionLeida;

@Stateless
public class NotificacionLeidaFacade extends AbstractFacade<NotificacionLeida> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    public NotificacionLeidaFacade() {
        super(NotificacionLeida.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public boolean tablaDisponible() {
        Number tablas = (Number) em.createNativeQuery(
                "SELECT COUNT(*) FROM information_schema.TABLES "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'NotificacionLeida'")
                .getSingleResult();
        return tablas.longValue() > 0;
    }

    public Set<Integer> consultarIdsLeidos(Integer idUsuario) {
        if (idUsuario == null || !tablaDisponible()) {
            return Collections.emptySet();
        }
        List<Integer> ids = em.createQuery(
                "SELECT nl.idNotificacion.idNotificacion FROM NotificacionLeida nl "
                + "WHERE nl.idUsuario.idUsuario = :idUsuario", Integer.class)
                .setParameter("idUsuario", idUsuario)
                .getResultList();
        return new HashSet<>(ids);
    }

    public void marcarLeidas(Integer idUsuario, Collection<Integer> idsNotificacion) {
        if (idUsuario == null || idsNotificacion == null || idsNotificacion.isEmpty() || !tablaDisponible()) {
            return;
        }
        Date ahora = new Date();
        for (Integer idNotificacion : new LinkedHashSet<>(idsNotificacion)) {
            if (idNotificacion == null) {
                continue;
            }
            em.createNativeQuery(
                    "INSERT IGNORE INTO NotificacionLeida (idNotificacion, idUsuario, fechaLectura) "
                    + "VALUES (?1, ?2, ?3)")
                    .setParameter(1, idNotificacion)
                    .setParameter(2, idUsuario)
                    .setParameter(3, ahora, TemporalType.TIMESTAMP)
                    .executeUpdate();
        }
    }

    public void eliminarPorNotificacion(Integer idNotificacion) {
        if (idNotificacion == null || !tablaDisponible()) {
            return;
        }
        em.createQuery("DELETE FROM NotificacionLeida nl WHERE nl.idNotificacion.idNotificacion = :id")
                .setParameter("id", idNotificacion)
                .executeUpdate();
    }
}
