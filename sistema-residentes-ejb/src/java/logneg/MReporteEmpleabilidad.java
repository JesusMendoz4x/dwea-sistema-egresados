package logneg;

import dao.EmpresaFacade;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import modelo.Empresa;
import modelo.Vacante;

@Stateless
@LocalBean
public class MReporteEmpleabilidad {

    private static final String FILTROS = " FROM Egresado e JOIN e.idUsuario u"
            + " WHERE e.estadoValidacion = :estadoValidacion AND u.estado = :estadoUsuario"
            + " AND u.rol = :rolEgresado";
    private static final String SIN_CLASIFICAR = "Sin clasificar";

    @PersistenceContext(unitName = "sistema-residentes-ejbPU")
    private EntityManager em;
    @EJB
    private EmpresaFacade empresasDao;
    @EJB
    private MVacante vacantes;
    @EJB
    private MCatalogo catalogos;

    public ReporteEmpleabilidad generar(String carrera, Integer anioDesde, Integer anioHasta) {
        validarFiltros(carrera, anioDesde, anioHasta);
        String carreraFiltro = carrera == null || carrera.trim().isEmpty() ? null : carrera.trim();
        String filtros = construirFiltros(carreraFiltro, anioDesde, anioHasta);

        ReporteEmpleabilidad reporte = new ReporteEmpleabilidad();
        reporte.setCarrera(carreraFiltro);
        reporte.setAnioDesde(anioDesde);
        reporte.setAnioHasta(anioHasta);
        reporte.setGenerado(new Date());
        reporte.setEgresados(contar("SELECT COUNT(DISTINCT e.idEgresado)" + FILTROS + filtros,
                carreraFiltro, anioDesde, anioHasta));

        TypedQuery<Object[]> experiencias = em.createQuery(
                "SELECT e.idEgresado, x.empresa, x.puesto, x.actual"
                + " FROM Egresado e JOIN e.idUsuario u JOIN e.experienciaLaboralCollection x"
                + " WHERE e.estadoValidacion = :estadoValidacion AND u.estado = :estadoUsuario AND u.rol = :rolEgresado"
                + construirFiltros(carreraFiltro, anioDesde, anioHasta), Object[].class);
        asignarParametros(experiencias, carreraFiltro, anioDesde, anioHasta);

        Set<Integer> egresadosConExperiencia = new HashSet<>();
        Set<Integer> empleadosActuales = new HashSet<>();
        Map<String, Acumulado> empresas = new LinkedHashMap<>();
        Map<String, Acumulado> sectores = new LinkedHashMap<>();
        Map<String, Acumulado> puestos = new LinkedHashMap<>();
        Map<String, String> sectorPorEmpresa = consultarSectoresEmpresas();

        for (Object[] fila : experiencias.getResultList()) {
            Integer idEgresado = (Integer) fila[0];
            String nombreEmpresa = texto(fila[1]);
            String nombrePuesto = texto(fila[2]);
            boolean actual = Boolean.TRUE.equals(fila[3]);
            egresadosConExperiencia.add(idEgresado);
            reporte.setTotalExperiencias(reporte.getTotalExperiencias() + 1);
            if (actual) {
                empleadosActuales.add(idEgresado);
            }

            if (nombreEmpresa != null) {
                acumular(empresas, nombreEmpresa, idEgresado);
                String sector = sectorPorEmpresa.get(normalizar(nombreEmpresa));
                acumular(sectores, sector == null || sector.trim().isEmpty() ? SIN_CLASIFICAR : sector, idEgresado);
            } else {
                acumular(sectores, SIN_CLASIFICAR, idEgresado);
            }
            if (nombrePuesto != null) {
                acumular(puestos, nombrePuesto, idEgresado);
            }
        }

        reporte.setEgresadosConExperiencia(egresadosConExperiencia.size());
        reporte.setEmpleadosActuales(empleadosActuales.size());
        if (reporte.getEgresados() > 0) {
            reporte.setTasaEmpleabilidad(BigDecimal.valueOf(empleadosActuales.size())
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(reporte.getEgresados()), 1, RoundingMode.HALF_UP));
        }
        reporte.setEmpresas(filasOrdenadas(empresas, 10));
        reporte.setPuestos(filasOrdenadas(puestos, 10));
        reporte.setSectores(filasOrdenadas(sectores, Integer.MAX_VALUE));
        asignarVacantesVigentes(reporte);
        return reporte;
    }

    private long contar(String jpql, String carrera, Integer anioDesde, Integer anioHasta) {
        Query consulta = em.createQuery(jpql);
        asignarParametros(consulta, carrera, anioDesde, anioHasta);
        return ((Number) consulta.getSingleResult()).longValue();
    }

    private static String construirFiltros(String carrera, Integer anioDesde, Integer anioHasta) {
        StringBuilder filtros = new StringBuilder();
        if (carrera != null) {
            filtros.append(" AND e.carrera = :carrera");
        }
        if (anioDesde != null) {
            filtros.append(" AND e.añoEgreso >= :anioDesde");
        }
        if (anioHasta != null) {
            filtros.append(" AND e.añoEgreso <= :anioHasta");
        }
        return filtros.toString();
    }

    private static void asignarParametros(Query consulta, String carrera, Integer anioDesde, Integer anioHasta) {
        consulta.setParameter("estadoValidacion", "Aprobado");
        consulta.setParameter("estadoUsuario", "Activo");
        consulta.setParameter("rolEgresado", "Egresado");
        if (carrera != null) {
            consulta.setParameter("carrera", carrera);
        }
        if (anioDesde != null) {
            consulta.setParameter("anioDesde", anioDesde);
        }
        if (anioHasta != null) {
            consulta.setParameter("anioHasta", anioHasta);
        }
    }

    private void validarFiltros(String carrera, Integer anioDesde, Integer anioHasta) {
        int anioActual = LocalDate.now(MVacante.ZONA_VIGENCIA).getYear();
        if (anioDesde != null && (anioDesde < 1900 || anioDesde > anioActual + 1)) {
            throw new IllegalArgumentException("El año inicial debe estar entre 1900 y " + (anioActual + 1) + ".");
        }
        if (anioHasta != null && (anioHasta < 1900 || anioHasta > anioActual + 1)) {
            throw new IllegalArgumentException("El año final debe estar entre 1900 y " + (anioActual + 1) + ".");
        }
        if (anioDesde != null && anioHasta != null && anioDesde > anioHasta) {
            throw new IllegalArgumentException("El año inicial no puede ser mayor que el año final.");
        }
        if (carrera != null && !carrera.trim().isEmpty()
                && carrera.trim().length() > 255) {
            throw new IllegalArgumentException("La carrera seleccionada no es válida.");
        }
        if (carrera != null && !carrera.trim().isEmpty()
                && !catalogos.consultar("carreras").contains(carrera.trim())) {
            throw new IllegalArgumentException("Selecciona una carrera válida.");
        }
    }

    private Map<String, String> consultarSectoresEmpresas() {
        Map<String, String> sectores = new HashMap<>();
        Set<String> ambiguas = new HashSet<>();
        for (Empresa empresa : empresasDao.findAll()) {
            String clave = normalizar(empresa.getNombre());
            if (clave.isEmpty()) {
                continue;
            }
            String sector = texto(empresa.getSector());
            if (sectores.containsKey(clave) && !Objects.equals(sectores.get(clave), sector)) {
                ambiguas.add(clave);
            } else {
                sectores.put(clave, sector);
            }
        }
        for (String clave : ambiguas) {
            sectores.put(clave, null);
        }
        return sectores;
    }

    private void asignarVacantesVigentes(ReporteEmpleabilidad reporte) {
        Map<String, Acumulado> vacantesPorSector = new LinkedHashMap<>();
        BigDecimal salarios = BigDecimal.ZERO;
        long vacantesConSalario = 0;
        for (Vacante vacante : vacantes.consultarVigentesPublicadas()) {
            reporte.setVacantesVigentes(reporte.getVacantesVigentes() + 1);
            String sector = vacante.getIdEmpresa() == null ? null : texto(vacante.getIdEmpresa().getSector());
            Acumulado acumulado = vacantesPorSector.computeIfAbsent(
                    sector == null ? SIN_CLASIFICAR : sector, Acumulado::new);
            acumulado.registros++;
            if (vacante.getSalarioMensual() != null) {
                acumulado.sumaSalarios = acumulado.sumaSalarios.add(vacante.getSalarioMensual());
                acumulado.salarios++;
                salarios = salarios.add(vacante.getSalarioMensual());
                vacantesConSalario++;
            }
        }
        if (vacantesConSalario > 0) {
            reporte.setSalarioPromedio(salarios.divide(BigDecimal.valueOf(vacantesConSalario), 2, RoundingMode.HALF_UP));
        }
        reporte.setVacantesPorSector(filasOrdenadas(vacantesPorSector, Integer.MAX_VALUE));
    }

    private static void acumular(Map<String, Acumulado> acumulados, String etiqueta, Integer idEgresado) {
        String clave = normalizar(etiqueta);
        if (clave.isEmpty()) {
            return;
        }
        Acumulado acumulado = acumulados.computeIfAbsent(clave, llave -> new Acumulado(texto(etiqueta)));
        acumulado.registros++;
        if (idEgresado != null) {
            acumulado.egresados.add(idEgresado);
        }
    }

    private static List<FilaReporteEmpleabilidad> filasOrdenadas(Map<String, Acumulado> acumulados, int maximo) {
        List<Acumulado> ordenados = new ArrayList<>(acumulados.values());
        Collections.sort(ordenados, Comparator.comparingLong((Acumulado fila) -> fila.registros).reversed()
                .thenComparing(fila -> fila.etiqueta, String.CASE_INSENSITIVE_ORDER));
        List<FilaReporteEmpleabilidad> filas = new ArrayList<>();
        for (int i = 0; i < Math.min(maximo, ordenados.size()); i++) {
            Acumulado fila = ordenados.get(i);
            BigDecimal promedio = fila.salarios == 0 ? null
                    : fila.sumaSalarios.divide(BigDecimal.valueOf(fila.salarios), 2, RoundingMode.HALF_UP);
            filas.add(new FilaReporteEmpleabilidad(fila.etiqueta, fila.registros, fila.egresados.size(), promedio));
        }
        return filas;
    }

    private static String texto(Object valor) {
        if (valor == null) {
            return null;
        }
        String texto = valor.toString().trim().replaceAll("\\s+", " ");
        return texto.isEmpty() ? null : texto;
    }

    private static String normalizar(String valor) {
        String texto = texto(valor);
        return texto == null ? "" : Normalizer.normalize(texto, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
    }

    private static final class Acumulado {

        private final String etiqueta;
        private long registros;
        private final Set<Integer> egresados = new HashSet<>();
        private BigDecimal sumaSalarios = BigDecimal.ZERO;
        private long salarios;

        private Acumulado(String etiqueta) {
            this.etiqueta = etiqueta;
        }
    }
}
