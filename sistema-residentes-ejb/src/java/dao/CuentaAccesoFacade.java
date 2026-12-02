package dao;

import modelo.CuentaAcceso;
import javax.ejb.Stateless;
import javax.persistence.*;

@Stateless
public class CuentaAccesoFacade extends AbstractFacade<CuentaAcceso> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    public CuentaAcceso porCorreo(String correo, boolean bloquear) {
        java.util.List<CuentaAcceso> lista = em.createQuery(
                "SELECT c FROM CuentaAcceso c JOIN FETCH c.usuario u WHERE LOWER(TRIM(u.correo)) = :correo", CuentaAcceso.class)
                .setParameter("correo", correo).setMaxResults(1).getResultList();
        if (lista.isEmpty()) {
            return null;
        }
        CuentaAcceso cuenta = lista.get(0);
        if (bloquear) {
            em.refresh(cuenta, LockModeType.PESSIMISTIC_WRITE);
        }
        return cuenta;
    }

    public boolean sesionVigente(Integer idUsuario, long version, String rol) {
        // COUNT consulta la base: la revocación no depende de una entidad en la caché JPA.
        return em.createQuery("SELECT COUNT(c) FROM CuentaAcceso c WHERE c.usuario.idUsuario = :id "
                + "AND c.versionSesion = :version AND c.correoConfirmado = TRUE "
                + "AND c.usuario.estado = 'Activo' AND c.usuario.rol = :rol", Long.class)
                .setParameter("id", idUsuario).setParameter("version", version).setParameter("rol", rol)
                .getSingleResult() > 0;
    }

    public CuentaAcceso porUsuario(Integer idUsuario) {
        java.util.List<CuentaAcceso> lista = em.createQuery(
                "SELECT c FROM CuentaAcceso c JOIN FETCH c.usuario u WHERE u.idUsuario = :id", CuentaAcceso.class)
                .setParameter("id", idUsuario).setMaxResults(1).getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }

    public CuentaAccesoFacade() {
        super(CuentaAcceso.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }
}
