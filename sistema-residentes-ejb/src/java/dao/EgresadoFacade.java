/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.Egresado;

/**
 *
 * @author jesusmn
 */
@Stateless
public class EgresadoFacade extends AbstractFacade<Egresado> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public Egresado consultarPorUsuario(Integer idUsuario) {
        java.util.List<Egresado> perfiles = em.createQuery(
                "SELECT e FROM Egresado e WHERE e.idUsuario.idUsuario = :idUsuario ORDER BY e.idEgresado", Egresado.class)
                .setParameter("idUsuario", idUsuario).setMaxResults(1).getResultList();
        return perfiles.isEmpty() ? null : perfiles.get(0);
    }

    public EgresadoFacade() {
        super(Egresado.class);
    }
    
}
