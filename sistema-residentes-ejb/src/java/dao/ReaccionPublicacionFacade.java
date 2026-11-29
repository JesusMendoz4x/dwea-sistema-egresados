package dao;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.ReaccionPublicacion;

@Stateless
public class ReaccionPublicacionFacade extends AbstractFacade<ReaccionPublicacion> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public ReaccionPublicacionFacade() {
        super(ReaccionPublicacion.class);
    }

    public List<ReaccionPublicacion> consultarPorPublicaciones(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return em.createQuery(
                "SELECT r FROM ReaccionPublicacion r JOIN FETCH r.idNotificacion JOIN FETCH r.idUsuario "
                + "WHERE r.idNotificacion.idNotificacion IN :ids", ReaccionPublicacion.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    public ReaccionPublicacion buscarPorPublicacionYUsuario(Integer idNotificacion, Integer idUsuario) {
        if (idNotificacion == null || idUsuario == null) {
            return null;
        }
        List<ReaccionPublicacion> lista = em.createQuery(
                "SELECT r FROM ReaccionPublicacion r "
                + "WHERE r.idNotificacion.idNotificacion = :idNotificacion "
                + "AND r.idUsuario.idUsuario = :idUsuario", ReaccionPublicacion.class)
                .setParameter("idNotificacion", idNotificacion)
                .setParameter("idUsuario", idUsuario)
                .setMaxResults(1)
                .getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }
}
