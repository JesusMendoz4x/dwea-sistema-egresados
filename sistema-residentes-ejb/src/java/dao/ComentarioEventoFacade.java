package dao;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.ComentarioEvento;

@Stateless
public class ComentarioEventoFacade extends AbstractFacade<ComentarioEvento> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() { return em; }

    public ComentarioEventoFacade() { super(ComentarioEvento.class); }

    public List<ComentarioEvento> consultarPorEventos(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        return em.createQuery(
                "SELECT c FROM ComentarioEvento c JOIN FETCH c.idEvento JOIN FETCH c.idUsuario "
                + "WHERE c.idEvento.idEvento IN :ids "
                + "ORDER BY c.fecha ASC, c.idComentarioEvento ASC", ComentarioEvento.class)
                .setParameter("ids", ids)
                .getResultList();
    }
}
