package dao;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.FormacionAcademica;

@Stateless
public class FormacionAcademicaFacade extends AbstractFacade<FormacionAcademica> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public FormacionAcademicaFacade() {
        super(FormacionAcademica.class);
    }
}
