/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.Usuario;

/**
 *
 * @author jesusmn
 */
@Stateless
public class UsuarioFacade extends AbstractFacade<Usuario> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public boolean existeCorreoNormalizado(String correo) {
        return em.createQuery("SELECT COUNT(u) FROM Usuario u WHERE LOWER(TRIM(u.correo)) = :correo", Long.class)
                .setParameter("correo", correo).getSingleResult() > 0;
    }

    public boolean tieneIndiceCorreoUnico() {
        Number indices = (Number) em.createNativeQuery("SELECT COUNT(*) FROM information_schema.STATISTICS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Usuario' "
                + "AND INDEX_NAME = 'uk_usuario_correo_normalizado' AND NON_UNIQUE = 0").getSingleResult();
        return indices.longValue() > 0;
    }

    public java.util.List<Usuario> consultarContactosChat(Integer idUsuarioActual, boolean soloVinculacion) {
        if (em == null || idUsuarioActual == null) {
            return java.util.Collections.emptyList();
        }
        String jpql = soloVinculacion
                ? "SELECT u FROM Usuario u WHERE u.estado = 'Activo' AND u.idUsuario <> :actual "
                  + "AND u.rol = 'Vinculación' ORDER BY u.nombre ASC"
                : "SELECT u FROM Usuario u WHERE u.estado = 'Activo' AND u.idUsuario <> :actual "
                  + "AND u.rol = 'Egresado' ORDER BY u.nombre ASC";
        return em.createQuery(jpql, Usuario.class)
                .setParameter("actual", idUsuarioActual)
                .getResultList();
    }

    public void sincronizar() { em.flush(); }

    public UsuarioFacade() {
        super(Usuario.class);
    }
    
    public java.util.List<Usuario> consultarAdministradoresActivos() {
        return getEntityManager().createQuery(
                "SELECT u FROM Usuario u WHERE u.rol = 'Administrador' AND u.estado = 'Activo'", Usuario.class)
                .getResultList();
    }
}
