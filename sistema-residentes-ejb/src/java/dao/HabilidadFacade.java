package dao;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.Habilidad;

@Stateless
public class HabilidadFacade extends AbstractFacade<Habilidad> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public HabilidadFacade() {
        super(Habilidad.class);
    }
}
