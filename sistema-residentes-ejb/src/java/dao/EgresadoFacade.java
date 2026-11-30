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

    /**
     * Devuelve el perfil con sus colecciones inicializadas para que la vista web
     * pueda leerlas una vez cerrada la transacción.
     */
    public Egresado consultarPerfilCompleto(Integer idUsuario) {
        Egresado perfil = consultarPorUsuario(idUsuario);
        if (perfil != null) {
            perfil.getFormacionAcademicaCollection().size();
            perfil.getExperienciaLaboralCollection().size();
            perfil.getHabilidadCollection().size();
            perfil.getEnlacePortafolioCollection().size();
        }
        return perfil;
    }

    public Egresado consultarDetalle(Integer idEgresado) {
        Egresado perfil = find(idEgresado);
        if (perfil != null) {
            perfil.getFormacionAcademicaCollection().size();
            perfil.getExperienciaLaboralCollection().size();
            perfil.getHabilidadCollection().size();
            perfil.getEnlacePortafolioCollection().size();
        }
        return perfil;
    }

    public java.util.List<Egresado> consultarPendientesRegistro() {
        return em.createQuery(
                "SELECT e FROM Egresado e JOIN FETCH e.idUsuario u "
                + "WHERE u.estado = 'Pendiente' AND u.rol = 'Egresado' "
                + "AND EXISTS (SELECT c.idCuentaAcceso FROM CuentaAcceso c WHERE c.usuario = u AND c.correoConfirmado = true) "
                + "ORDER BY u.nombre", Egresado.class)
                .getResultList();
    }

    public java.util.List<Egresado> consultarPendientesValidacion() {
        return em.createQuery(
                "SELECT e FROM Egresado e JOIN FETCH e.idUsuario u "
                + "WHERE e.estadoValidacion = 'Pendiente' AND u.estado = 'Activo' ORDER BY e.fechaEnvioValidacion", Egresado.class)
                .getResultList();
    }

    public EgresadoFacade() {
        super(Egresado.class);
    }
    
}
