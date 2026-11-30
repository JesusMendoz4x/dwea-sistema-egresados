package dao;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.EnlacePortafolio;

@Stateless
public class EnlacePortafolioFacade extends AbstractFacade<EnlacePortafolio> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public EnlacePortafolioFacade() {
        super(EnlacePortafolio.class);
    }
}
