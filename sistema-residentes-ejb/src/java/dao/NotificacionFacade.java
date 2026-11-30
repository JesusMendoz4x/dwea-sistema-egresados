/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.Notificacion;

/**
 *
 * @author jesusmn
 */
@Stateless
public class NotificacionFacade extends AbstractFacade<Notificacion> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public List<Notificacion> consultarTodasOrdenadas() {
        return em.createQuery(
                "SELECT n FROM Notificacion n LEFT JOIN FETCH n.idUsuario "
                + "WHERE n.tipo IN ('Aviso', 'Noticia', 'Logro') OR n.tipo IS NULL OR TRIM(n.tipo) = '' "
                + "ORDER BY n.fechaEmision DESC, n.idNotificacion DESC", Notificacion.class)
                .getResultList();
    }

    public List<Notificacion> consultarDestinatario(Integer idUsuario) {
        return em.createQuery(
                "SELECT n FROM Notificacion n WHERE n.idUsuario.idUsuario = :idUsuario "
                + "ORDER BY n.fechaEmision DESC, n.idNotificacion DESC", Notificacion.class)
                .setParameter("idUsuario", idUsuario)
                .getResultList();
    }

    public List<Notificacion> consultarInteraccionesNoLeidas(Integer usuario, String tipo) {
        return em.createQuery("SELECT n FROM Notificacion n WHERE n.idUsuario.idUsuario = :usuario "
                + "AND n.tipo = :tipo AND NOT EXISTS (SELECT l.idNotificacionLeida FROM NotificacionLeida l "
                + "WHERE l.idNotificacion = n AND l.idUsuario.idUsuario = :usuario) "
                + "ORDER BY n.idNotificacion DESC", Notificacion.class)
                .setParameter("usuario", usuario).setParameter("tipo", tipo).getResultList();
    }

    public List<Notificacion> consultarParaEgresado(Integer idUsuario, String carrera) {
        boolean tieneCarrera = carrera != null && !carrera.trim().isEmpty();
        String filtroTipo = "(n.tipo IN ('Aviso', 'Vacante', 'Evento', 'Mensaje', 'Validación') OR n.tipo IS NULL OR TRIM(n.tipo) = '')";
        String filtroAlcance = tieneCarrera
                ? "(u.idUsuario = :idUsuario "
                  + "OR n.alcance = 'Todos' "
                  + "OR (n.alcance = 'Carrera' AND n.carrera = :carrera))"
                : "(u.idUsuario = :idUsuario "
                  + "OR n.alcance = 'Todos')";
        String jpql = "SELECT DISTINCT n FROM Notificacion n LEFT JOIN n.idUsuario u "
                + "WHERE " + filtroTipo + " AND " + filtroAlcance + " "
                + "ORDER BY n.fechaEmision DESC, n.idNotificacion DESC";
        javax.persistence.TypedQuery<Notificacion> consulta = em.createQuery(jpql, Notificacion.class)
                .setParameter("idUsuario", idUsuario);
        if (tieneCarrera) {
            consulta.setParameter("carrera", carrera.trim());
        }
        return consulta.getResultList();
    }

    public List<Notificacion> consultarPublicacionesInstitucionales(String carrera) {
        return consultarPublicacionesInstitucionales(null, carrera);
    }

    public List<Notificacion> consultarPublicacionesInstitucionales(Integer idUsuario, String carrera) {
        boolean tieneUsuario = idUsuario != null;
        boolean tieneCarrera = carrera != null && !carrera.trim().isEmpty();
        StringBuilder alcance = new StringBuilder("(n.alcance = 'Todos'");
        if (tieneCarrera) {
            alcance.append(" OR (n.alcance = 'Carrera' AND n.carrera = :carrera)");
        }
        if (tieneUsuario) {
            alcance.append(" OR u.idUsuario = :idUsuario");
        }
        alcance.append(")");
        String jpql = "SELECT DISTINCT n FROM Notificacion n LEFT JOIN n.idUsuario u "
                + "WHERE n.tipo IN ('Noticia', 'Logro') AND " + alcance + " "
                + "ORDER BY n.fechaEmision DESC, n.idNotificacion DESC";
        javax.persistence.TypedQuery<Notificacion> consulta = em.createQuery(jpql, Notificacion.class);
        if (tieneUsuario) {
            consulta.setParameter("idUsuario", idUsuario);
        }
        if (tieneCarrera) {
            consulta.setParameter("carrera", carrera.trim());
        }
        return consulta.getResultList();
    }

    public long contarAvisos() {
        return em.createQuery(
                "SELECT COUNT(n) FROM Notificacion n WHERE n.tipo IN ('Aviso', 'Noticia', 'Logro')",
                Long.class)
                .getSingleResult();
    }

    public NotificacionFacade() {
        super(Notificacion.class);
    }
    
}
