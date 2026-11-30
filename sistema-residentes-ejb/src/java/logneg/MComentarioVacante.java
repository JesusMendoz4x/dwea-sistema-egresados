package logneg;

import java.util.Collections;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.ComentarioVacante;
import modelo.Usuario;
import modelo.Vacante;

@Stateless
public class MComentarioVacante {
    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    public List<ComentarioVacante> consultar(List<Integer> vacantes) {
        if (vacantes.isEmpty()) return Collections.emptyList();
        return em.createQuery("SELECT c FROM ComentarioVacante c JOIN FETCH c.autor "
                + "JOIN FETCH c.vacante WHERE c.vacante.idVacante IN :vacantes "
                + "ORDER BY c.fecha, c.idComentario", ComentarioVacante.class)
                .setParameter("vacantes", vacantes).getResultList();
    }

    public void comentar(Integer idVacante, Integer idUsuario, String texto) {
        Usuario autor = idUsuario == null ? null : em.find(Usuario.class, idUsuario);
        if (autor == null || !"Activo".equals(autor.getEstado()) || !"Egresado".equals(autor.getRol())) {
            throw new IllegalArgumentException("Inicia sesión como egresado para comentar.");
        }
        String contenido = texto == null ? "" : texto.trim();
        if (contenido.isEmpty() || contenido.length() > 500) {
            throw new IllegalArgumentException("Escribe un comentario de entre 1 y 500 caracteres.");
        }
        List<Vacante> vigentes = em.createQuery("SELECT v FROM Vacante v WHERE v.idVacante = :id "
                + "AND v.vigencia >= CURRENT_DATE AND EXISTS (SELECT p.idPublicacionVacante FROM PublicacionVacante p "
                + "WHERE p.idVacante = v AND p.fechaPublicacion <= CURRENT_DATE)", Vacante.class)
                .setParameter("id", idVacante).getResultList();
        if (vigentes.isEmpty()) throw new IllegalArgumentException("La vacante ya no está disponible.");
        ComentarioVacante comentario = new ComentarioVacante(vigentes.get(0), autor, contenido);
        em.persist(comentario);
    }
}
