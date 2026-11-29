package dao;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.PreferenciaNotificacion;

@Stateless
public class PreferenciaNotificacionFacade extends AbstractFacade<PreferenciaNotificacion> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    public PreferenciaNotificacionFacade() {
        super(PreferenciaNotificacion.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public boolean tablaDisponible() {
        Number tablas = (Number) em.createNativeQuery(
                "SELECT COUNT(*) FROM information_schema.TABLES "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'PreferenciaNotificacion'")
                .getSingleResult();
        return tablas.longValue() > 0;
    }

    public PreferenciaNotificacion buscarPorUsuario(Integer idUsuario) {
        if (idUsuario == null || !tablaDisponible()) {
            return null;
        }
        List<PreferenciaNotificacion> lista = em.createQuery(
                "SELECT p FROM PreferenciaNotificacion p WHERE p.idUsuario.idUsuario = :idUsuario",
                PreferenciaNotificacion.class)
                .setParameter("idUsuario", idUsuario)
                .setMaxResults(1)
                .getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }
}
