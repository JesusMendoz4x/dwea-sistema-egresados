package dao;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.*;
import modelo.TokenAcceso;

@Stateless
public class TokenAccesoFacade extends AbstractFacade<TokenAcceso> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    public TokenAccesoFacade() {
        super(TokenAcceso.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public TokenAcceso buscar(Integer cuenta, String tipo) {
        List<TokenAcceso> lista = em.createQuery("SELECT t FROM TokenAcceso t WHERE t.cuenta.idCuentaAcceso = :cuenta AND t.tipo = :tipo", TokenAcceso.class)
                .setParameter("cuenta", cuenta).setParameter("tipo", tipo)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultList();
        if (lista.isEmpty()) {
            return null;
        }
        TokenAcceso token = lista.get(0);
        em.refresh(token, LockModeType.PESSIMISTIC_WRITE);
        return token;
    }

    public boolean esquemaDisponible() {
        Number tabla = (Number) em.createNativeQuery("SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'TokenAcceso'").getSingleResult();
        Number campos = (Number) em.createNativeQuery("SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'CuentaAcceso' AND COLUMN_NAME IN ('correoConfirmado','versionSesion')").getSingleResult();
        return tabla.intValue() == 1 && campos.intValue() == 2;
    }
}
