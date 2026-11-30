package dao;

import java.util.Collections;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.Auditoria;

/** Acceso a datos para registros del historial de auditoría (HU 19). */
@Stateless
public class AuditoriaFacade extends AbstractFacade<Auditoria> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AuditoriaFacade() {
        super(Auditoria.class);
    }

    public List<Auditoria> consultarRecientes() {
        if (em == null) {
            return Collections.emptyList();
        }
        return em.createQuery(
                "SELECT a FROM Auditoria a LEFT JOIN FETCH a.idUsuario "
                + "ORDER BY a.fecha DESC, a.idAuditoria DESC",
                Auditoria.class)
                .getResultList();
    }
}
