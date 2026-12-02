package logneg;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReporteEmpleabilidad implements Serializable {

    private static final long serialVersionUID = 1L;
    private String carrera;
    private Integer anioDesde;
    private Integer anioHasta;
    private Date generado;
    private long egresados;
    private long egresadosConExperiencia;
    private long empleadosActuales;
    private long totalExperiencias;
    private long vacantesVigentes;
    private BigDecimal tasaEmpleabilidad = BigDecimal.ZERO;
    private BigDecimal salarioPromedio;
    private List<FilaReporteEmpleabilidad> empresas = new ArrayList<>();
    private List<FilaReporteEmpleabilidad> sectores = new ArrayList<>();
    private List<FilaReporteEmpleabilidad> puestos = new ArrayList<>();
    private List<FilaReporteEmpleabilidad> vacantesPorSector = new ArrayList<>();

    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    public Integer getAnioDesde() {
        return anioDesde;
    }

    public void setAnioDesde(Integer anioDesde) {
        this.anioDesde = anioDesde;
    }

    public Integer getAnioHasta() {
        return anioHasta;
    }

    public void setAnioHasta(Integer anioHasta) {
        this.anioHasta = anioHasta;
    }

    public Date getGenerado() {
        return generado;
    }

    public void setGenerado(Date generado) {
        this.generado = generado;
    }

    public long getEgresados() {
        return egresados;
    }

    public void setEgresados(long egresados) {
        this.egresados = egresados;
    }

    public long getEgresadosConExperiencia() {
        return egresadosConExperiencia;
    }

    public void setEgresadosConExperiencia(long egresadosConExperiencia) {
        this.egresadosConExperiencia = egresadosConExperiencia;
    }

    public long getEmpleadosActuales() {
        return empleadosActuales;
    }

    public void setEmpleadosActuales(long empleadosActuales) {
        this.empleadosActuales = empleadosActuales;
    }

    public long getTotalExperiencias() {
        return totalExperiencias;
    }

    public void setTotalExperiencias(long totalExperiencias) {
        this.totalExperiencias = totalExperiencias;
    }

    public long getVacantesVigentes() {
        return vacantesVigentes;
    }

    public void setVacantesVigentes(long vacantesVigentes) {
        this.vacantesVigentes = vacantesVigentes;
    }

    public BigDecimal getTasaEmpleabilidad() {
        return tasaEmpleabilidad;
    }

    public void setTasaEmpleabilidad(BigDecimal tasaEmpleabilidad) {
        this.tasaEmpleabilidad = tasaEmpleabilidad;
    }

    public BigDecimal getSalarioPromedio() {
        return salarioPromedio;
    }

    public void setSalarioPromedio(BigDecimal salarioPromedio) {
        this.salarioPromedio = salarioPromedio;
    }

    public List<FilaReporteEmpleabilidad> getEmpresas() {
        return empresas;
    }

    public void setEmpresas(List<FilaReporteEmpleabilidad> empresas) {
        this.empresas = empresas;
    }

    public List<FilaReporteEmpleabilidad> getSectores() {
        return sectores;
    }

    public void setSectores(List<FilaReporteEmpleabilidad> sectores) {
        this.sectores = sectores;
    }

    public List<FilaReporteEmpleabilidad> getPuestos() {
        return puestos;
    }

    public void setPuestos(List<FilaReporteEmpleabilidad> puestos) {
        this.puestos = puestos;
    }

    public List<FilaReporteEmpleabilidad> getVacantesPorSector() {
        return vacantesPorSector;
    }

    public void setVacantesPorSector(List<FilaReporteEmpleabilidad> vacantesPorSector) {
        this.vacantesPorSector = vacantesPorSector;
    }
}
