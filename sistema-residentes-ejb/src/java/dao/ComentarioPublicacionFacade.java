package dao;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.ComentarioPublicacion;

@Stateless
public class ComentarioPublicacionFacade extends AbstractFacade<ComentarioPublicacion> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public ComentarioPublicacionFacade() {
        super(ComentarioPublicacion.class);
    }

    public List<ComentarioPublicacion> consultarPorPublicaciones(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return em.createQuery(
                "SELECT c FROM ComentarioPublicacion c JOIN FETCH c.idNotificacion JOIN FETCH c.idUsuario "
                + "WHERE c.idNotificacion.idNotificacion IN :ids "
                + "ORDER BY c.fecha ASC, c.idComentario ASC", ComentarioPublicacion.class)
                .setParameter("ids", ids)
                .getResultList();
    }
}
