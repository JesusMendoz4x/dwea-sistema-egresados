package dao;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.ReaccionEvento;

@Stateless
public class ReaccionEventoFacade extends AbstractFacade<ReaccionEvento> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() { return em; }

    public ReaccionEventoFacade() { super(ReaccionEvento.class); }

    public List<ReaccionEvento> consultarPorEventos(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        return em.createQuery(
                "SELECT r FROM ReaccionEvento r JOIN FETCH r.idEvento JOIN FETCH r.idUsuario "
                + "WHERE r.idEvento.idEvento IN :ids", ReaccionEvento.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    public ReaccionEvento buscarPorEventoYUsuario(Integer idEvento, Integer idUsuario) {
        if (idEvento == null || idUsuario == null) return null;
        List<ReaccionEvento> lista = em.createQuery(
                "SELECT r FROM ReaccionEvento r "
                + "WHERE r.idEvento.idEvento = :idEvento AND r.idUsuario.idUsuario = :idUsuario",
                ReaccionEvento.class)
                .setParameter("idEvento", idEvento)
                .setParameter("idUsuario", idUsuario)
                .setMaxResults(1)
                .getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }
}
