/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.Mensaje;

/**
 *
 * @author jesusmn
 */
@Stateless
public class MensajeFacade extends AbstractFacade<Mensaje> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MensajeFacade() {
        super(Mensaje.class);
    }
    
    public java.util.List<Mensaje> consultarPorConversacion(Integer conversacion) {
        return em.createQuery("SELECT m FROM Mensaje m JOIN FETCH m.idUsuario "
                + "WHERE m.idConversacion.idConversacion = :conversacion "
                + "ORDER BY m.fechaHoraEnvio ASC, m.idMensaje ASC", Mensaje.class)
                .setParameter("conversacion", conversacion).getResultList();
    }

    public int marcarLeidosEnConversacion(Integer conversacion, Integer idUsuarioLector) {
        if (em == null || conversacion == null || idUsuarioLector == null) {
            return 0;
        }
        return em.createQuery("UPDATE Mensaje m SET m.leido = true "
                + "WHERE m.idConversacion.idConversacion = :conversacion "
                + "AND m.idUsuario.idUsuario <> :usuario "
                + "AND (m.leido = false OR m.leido IS NULL)")
                .setParameter("conversacion", conversacion)
                .setParameter("usuario", idUsuarioLector)
                .executeUpdate();
    }

    public java.util.Map<Integer, Long> contarNoLeidosPorConversacion(Integer idUsuarioLector) {
        java.util.Map<Integer, Long> mapa = new java.util.HashMap<>();
        if (em == null || idUsuarioLector == null) {
            return mapa;
        }
        java.util.List<Object[]> filas = em.createQuery(
                "SELECT m.idConversacion.idConversacion, COUNT(m) FROM Mensaje m "
                + "WHERE (m.idConversacion.idUsuario1.idUsuario = :usuario "
                + "OR m.idConversacion.idUsuario2.idUsuario = :usuario) "
                + "AND m.idUsuario.idUsuario <> :usuario "
                + "AND (m.leido = false OR m.leido IS NULL) "
                + "GROUP BY m.idConversacion.idConversacion", Object[].class)
                .setParameter("usuario", idUsuarioLector)
                .getResultList();
        for (Object[] fila : filas) {
            mapa.put((Integer) fila[0], ((Number) fila[1]).longValue());
        }
        return mapa;
    }

    public java.util.List<Mensaje> consultarNoLeidosDeEgresados(Integer idUsuarioLector) {
        if (em == null || idUsuarioLector == null) {
            return java.util.Collections.emptyList();
        }
        return em.createQuery(
                "SELECT m FROM Mensaje m JOIN FETCH m.idUsuario "
                + "JOIN FETCH m.idConversacion JOIN FETCH m.idConversacion.idUsuario1 "
                + "JOIN FETCH m.idConversacion.idUsuario2 "
                + "WHERE (m.idConversacion.idUsuario1.idUsuario = :usuario "
                + "OR m.idConversacion.idUsuario2.idUsuario = :usuario) "
                + "AND m.idUsuario.idUsuario <> :usuario AND m.idUsuario.rol = 'Egresado' "
                + "AND (m.leido = false OR m.leido IS NULL) "
                + "ORDER BY m.fechaHoraEnvio DESC, m.idMensaje DESC", Mensaje.class)
                .setParameter("usuario", idUsuarioLector)
                .setMaxResults(20)
                .getResultList();
    }

    public long contarNoLeidosDeEgresados(Integer idUsuarioLector) {
        if (em == null || idUsuarioLector == null) {
            return 0;
        }
        return em.createQuery(
                "SELECT COUNT(m) FROM Mensaje m "
                + "WHERE (m.idConversacion.idUsuario1.idUsuario = :usuario "
                + "OR m.idConversacion.idUsuario2.idUsuario = :usuario) "
                + "AND m.idUsuario.idUsuario <> :usuario AND m.idUsuario.rol = 'Egresado' "
                + "AND (m.leido = false OR m.leido IS NULL)", Long.class)
                .setParameter("usuario", idUsuarioLector)
                .getSingleResult();
    }
}
