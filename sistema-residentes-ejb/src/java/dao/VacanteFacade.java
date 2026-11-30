/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.Vacante;

/**
 *
 * @author jesusmn
 */
@Stateless
public class VacanteFacade extends AbstractFacade<Vacante> {

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public List<Vacante> consultarConPublicaciones() {
        return em.createQuery(
                "SELECT DISTINCT v FROM Vacante v LEFT JOIN FETCH v.idEmpresa "
                + "LEFT JOIN FETCH v.publicacionVacanteCollection "
                + "ORDER BY v.idVacante DESC", Vacante.class)
                .setHint("eclipselink.refresh", "true")
                .getResultList();
    }

    public List<Vacante> consultarVigentesPublicadas() {
        return em.createQuery(
                "SELECT DISTINCT v FROM Vacante v JOIN FETCH v.idEmpresa "
                + "JOIN FETCH v.publicacionVacanteCollection "
                + "WHERE v.vigencia >= CURRENT_DATE AND EXISTS "
                + "(SELECT p.idPublicacionVacante FROM PublicacionVacante p "
                + "WHERE p.idVacante = v AND p.fechaPublicacion <= CURRENT_DATE) "
                + "ORDER BY v.vigencia, v.puesto, v.idVacante", Vacante.class)
                .setHint("eclipselink.refresh", "true")
                .getResultList();
    }

    public Map<String, Long> contarPorModalidad() {
        Map<String, Long> totales = new LinkedHashMap<>();
        for (String modalidad : new String[]{"Presencial", "Híbrida", "Remota", "Sin especificar", "Otras"})
            totales.put(modalidad, 0L);
        List<Object[]> filas = em.createQuery(
                "SELECT v.modalidad, COUNT(v) FROM Vacante v GROUP BY v.modalidad", Object[].class)
                .getResultList();
        for (Object[] fila : filas) {
            String modalidad = fila[0] == null ? "" : fila[0].toString().trim();
            String grupo = modalidad.isEmpty() ? "Sin especificar" :
                    totales.containsKey(modalidad) ? modalidad : "Otras";
            totales.merge(grupo, ((Number) fila[1]).longValue(), Long::sum);
        }
        return totales;
    }

    public List<String> sugerirPuestos() {
        return em.createQuery("SELECT DISTINCT v.puesto FROM Vacante v WHERE v.puesto IS NOT NULL ORDER BY v.puesto",
                String.class).getResultList();
    }

    public VacanteFacade() {
        super(Vacante.class);
    }
    
}
