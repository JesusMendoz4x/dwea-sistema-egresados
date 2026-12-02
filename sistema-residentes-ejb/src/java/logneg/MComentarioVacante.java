package logneg;

import java.util.Collections;
import java.util.List;
import javax.ejb.Stateless;
import javax.ejb.EJB;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.ComentarioVacante;
import modelo.Usuario;
import modelo.Vacante;

@Stateless
public class MComentarioVacante {

    @EJB
    private MNotificacion notificaciones;
    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    public List<ComentarioVacante> consultar(List<Integer> vacantes) {
        if (vacantes.isEmpty()) {
            return Collections.emptyList();
        }
        return em.createQuery("SELECT c FROM ComentarioVacante c JOIN FETCH c.autor "
                + "JOIN FETCH c.vacante WHERE c.vacante.idVacante IN :vacantes "
                + "ORDER BY c.fecha, c.idComentario", ComentarioVacante.class)
                .setParameter("vacantes", vacantes).getResultList();
    }

    public void comentar(Integer idVacante, Integer idUsuario, String texto) {
        Usuario autor = autorActivo(idUsuario);
        String contenido = texto == null ? "" : texto.trim();
        if (contenido.isEmpty() || contenido.length() > 500) {
            throw new IllegalArgumentException("Escribe un comentario de entre 1 y 500 caracteres.");
        }
        Vacante vacante = vacanteVigente(idVacante);
        em.persist(new ComentarioVacante(vacante, autor, contenido));
        notificaciones.registrarInteraccionVacante(autor, vacante, contenido);
    }

    public List<Integer> consultarMeGusta(Integer idUsuario) {
        if (idUsuario == null) {
            return Collections.emptyList();
        }
        List<?> filas = em.createNativeQuery("SELECT idVacante FROM MeGustaVacante WHERE idUsuario = ?1")
                .setParameter(1, idUsuario).getResultList();
        return filas.stream().map(id -> ((Number) id).intValue())
                .collect(java.util.stream.Collectors.toList());
    }

    public void guardarMeGusta(Integer idVacante, Integer idUsuario, boolean activo) {
        Usuario autor = autorActivo(idUsuario);
        if (!activo) {
            em.createNativeQuery("DELETE FROM MeGustaVacante WHERE idVacante = ?1 AND idUsuario = ?2")
                    .setParameter(1, idVacante).setParameter(2, idUsuario).executeUpdate();
            return;
        }
        Vacante vacante = vacanteVigente(idVacante);
        int nuevos = em.createNativeQuery("INSERT IGNORE INTO MeGustaVacante (idVacante, idUsuario) VALUES (?1, ?2)")
                .setParameter(1, idVacante).setParameter(2, idUsuario).executeUpdate();
        if (nuevos > 0) {
            notificaciones.registrarInteraccionVacante(autor, vacante, null);
        }
    }

    private Usuario autorActivo(Integer idUsuario) {
        Usuario autor = idUsuario == null ? null : em.find(Usuario.class, idUsuario);
        if (autor == null || !"Activo".equals(autor.getEstado()) || !"Egresado".equals(autor.getRol())) {
            throw new IllegalArgumentException("Inicia sesión como egresado para comentar.");
        }
        return autor;
    }

    private Vacante vacanteVigente(Integer idVacante) {
        List<Vacante> vigentes = em.createQuery("SELECT v FROM Vacante v WHERE v.idVacante = :id "
                + "AND v.vigencia >= CURRENT_DATE AND EXISTS (SELECT p.idPublicacionVacante FROM PublicacionVacante p "
                + "WHERE p.idVacante = v AND p.fechaPublicacion <= CURRENT_DATE)", Vacante.class)
                .setParameter("id", idVacante).getResultList();
        if (vigentes.isEmpty()) {
            throw new IllegalArgumentException("La vacante ya no está disponible.");
        }
        return vigentes.get(0);
    }
}
