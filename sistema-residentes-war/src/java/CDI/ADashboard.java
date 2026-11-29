package CDI;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.*;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import logneg.*;
import org.primefaces.model.chart.*;

/** JSF delega consultas al EJB y construye los modelos de gráficas en Java. */
@Named("aDashboard")
@ViewScoped
public class ADashboard implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(ADashboard.class.getName());
    @EJB private MAdministrador administrador;
    @EJB private MDashboard estadisticas;
    @EJB private MAlcanceVacantes alcanceServicio;
    private ResumenDashboard resumen;
    private String error;
    private Date desde;
    private Date hasta;
    private Date aplicadoDesde;
    private Date aplicadoHasta;
    private PeriodoDashboard periodo;
    private PeriodoDashboard alcance;
    private BarChartModel publicacionesGrafica;
    private LineChartModel alcanceGrafica;
    private static final List<String> TARJETAS = Collections.unmodifiableList(
            Arrays.asList("resumen", "publicaciones", "alcance", "modalidades", "detalle"));
    private String consulta = "resumen";
    private int indiceTarjeta;
    private String direccionTarjeta = "siguiente";
    private boolean alcanceDisponible;
    private BarChartModel registrosGrafica;
    private PieChartModel modalidadesGrafica;

    @PostConstruct
    public void cargar() {
        LocalDate hoy = LocalDate.now(MVacante.ZONA_VIGENCIA);
        desde = MDashboard.fecha(hoy.withDayOfMonth(1));
        hasta = MDashboard.fecha(hoy);
        consultar();
    }

    public void consultar() {
        try { PeriodoDashboard.validar(MDashboard.dia(desde), MDashboard.dia(hasta)); }
        catch (IllegalArgumentException ex) { mensaje(ex.getMessage()); return; }
        resumen = null;
        error = null;
        try {
            resumen = administrador.consultarResumen();
            crearGraficasGenerales();
        }
        catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "No se pudo consultar el resumen general", ex);
            error = "No se pudo cargar el resumen general. Intenta actualizar la página.";
        }
        // Se descartan resultados anteriores para no atribuirlos a otro rango.
        periodo = null;
        alcance = null;
        alcanceDisponible = false;
        try {
            periodo = estadisticas.consultarPublicaciones(desde, hasta);
            aplicadoDesde = new Date(desde.getTime());
            aplicadoHasta = new Date(hasta.getTime());
            publicacionesGrafica = new BarChartModel();
            ChartSeries serie = new ChartSeries("Vacantes publicadas");
            llenar(serie, periodo.getPublicaciones());
            publicacionesGrafica.addSeries(serie);
            configurar(publicacionesGrafica, "Vacantes", "285075");
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "No se pudieron consultar las publicaciones", ex);
            mensaje("No se pudieron cargar las publicaciones del periodo. Intenta de nuevo.");
            return;
        }
        try {
            alcance = alcanceServicio.consultar(desde, hasta);
            if (alcance == null) return;
            ChartSeries visualizaciones = new ChartSeries("Visualizaciones de vacantes");
            llenar(visualizaciones, alcance.getVisualizacionesPorPeriodo());
            publicacionesGrafica.addSeries(visualizaciones);
            configurar(publicacionesGrafica, "Cantidad", "285075,819db5");
            alcanceGrafica = new LineChartModel();
            alcanceGrafica.getAxes().put(AxisType.X, new CategoryAxis());
            LineChartSeries serie = new LineChartSeries("Personas distintas que vieron vacantes");
            llenar(serie, alcance.getAlcance());
            alcanceGrafica.addSeries(serie);
            configurar(alcanceGrafica, "Egresados", "347c79");
            alcanceDisponible = true;
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING, "Alcance no disponible: verifica la migración 002 y la conexión", ex);
        }
    }

    private void crearGraficasGenerales() {
        registrosGrafica = new BarChartModel();
        ChartSeries registros = new ChartSeries("Registros actuales");
        registros.set("Egresados", resumen.getEgresados());
        registros.set("Empresas", resumen.getEmpresas());
        registros.set("Vacantes", resumen.getVacantes());
        registros.set("Avisos", resumen.getAvisos());
        registros.set("Eventos", resumen.getEventos());
        registrosGrafica.addSeries(registros);
        configurar(registrosGrafica, "Registros", "285075");
        registrosGrafica.getAxis(AxisType.X).setTickAngle(0);

        modalidadesGrafica = new PieChartModel();
        resumen.getModalidades().forEach((modalidad, total) -> {
            if (total > 0) modalidadesGrafica.set(modalidad, total);
        });
        modalidadesGrafica.setSeriesColors("285075,347c79,819db5,9ca3af,b58a5a");
        modalidadesGrafica.setLegendPosition("s");
        modalidadesGrafica.setLegendCols(2);
        modalidadesGrafica.setShowDataLabels(true);
        modalidadesGrafica.setDataFormat("percent");
        modalidadesGrafica.setShadow(false);
    }

    private void llenar(ChartSeries serie, Map<LocalDate, Long> datos) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern(periodo.isMensual() ? "MM/yyyy" : "dd/MM");
        datos.forEach((fecha, cantidad) -> serie.set(fecha.format(formato), cantidad));
    }
    private void configurar(CartesianChartModel modelo, String unidad, String color) {
        modelo.setSeriesColors(color);
        modelo.setShadow(false);
        modelo.setLegendPosition("s");
        modelo.setLegendRows(1);
        modelo.setShowDatatip(true);
        modelo.setDatatipFormat("%2$s");
        modelo.getAxis(AxisType.Y).setMin(0);
        modelo.getAxis(AxisType.Y).setLabel(unidad);
        modelo.getAxis(AxisType.Y).setTickFormat("%d");
        modelo.getAxis(AxisType.X).setTickAngle(-35);
        long max = modelo.getSeries().stream().flatMap(serie -> serie.getData().values().stream())
                .mapToLong(Number::longValue).max().orElse(0);
        if (max < 5) {
            modelo.getAxis(AxisType.Y).setMax(5);
            modelo.getAxis(AxisType.Y).setTickInterval("1");
        } else {
            modelo.getAxis(AxisType.Y).setMax(null);
            modelo.getAxis(AxisType.Y).setTickInterval(null);
        }
    }
    private void mensaje(String texto) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, texto, null));
    }
    public List<FilaPeriodo> getFilasPeriodo() {
        List<FilaPeriodo> filas = new ArrayList<>();
        if (periodo == null) return filas;
        DateTimeFormatter formato = DateTimeFormatter.ofPattern(periodo.isMensual() ? "MM/yyyy" : "dd/MM/yyyy");
        periodo.getPublicaciones().forEach((dia, total) -> filas.add(new FilaPeriodo(dia.format(formato), total,
                alcanceDisponible ? String.valueOf(alcance.getAlcance().get(dia)) : "—",
                alcanceDisponible ? String.valueOf(alcance.getVisualizacionesPorPeriodo().get(dia)) : "—")));
        return filas;
    }
    public static class FilaPeriodo implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String etiqueta;
        private final long publicaciones;
        private final String alcance;
        private final String visualizaciones;
        public FilaPeriodo(String etiqueta, long publicaciones, String alcance, String visualizaciones) {
            this.etiqueta = etiqueta;
            this.publicaciones = publicaciones;
            this.alcance = alcance;
            this.visualizaciones = visualizaciones;
        }
        public String getEtiqueta() { return etiqueta; }
        public long getPublicaciones() { return publicaciones; }
        public String getAlcance() { return alcance; }
        public String getVisualizaciones() { return visualizaciones; }
    }

    public String getConsulta() { return consulta; }
    public void setConsulta(String valor) {
        if (!"todos".equals(valor) && !TARJETAS.contains(valor))
            throw new IllegalArgumentException("Selecciona una consulta válida.");
        consulta = valor;
    }
    public void cambiarConsulta() {
        indiceTarjeta = 0;
        direccionTarjeta = "siguiente";
    }
    public String getTarjetaActual() { return "todos".equals(consulta) ? TARJETAS.get(indiceTarjeta) : consulta; }
    public String getTituloTarjeta() {
        switch (getTarjetaActual()) {
            case "publicaciones": return "Publicaciones y visualizaciones";
            case "alcance": return "Personas alcanzadas";
            case "modalidades": return "Vacantes por modalidad";
            case "detalle": return "Detalle por fecha";
            default: return "Resumen general";
        }
    }
    public int getTotalTarjetas() { return "todos".equals(consulta) ? TARJETAS.size() : 1; }
    public int getNumeroTarjeta() { return "todos".equals(consulta) ? indiceTarjeta + 1 : 1; }
    public boolean isHayAnterior() { return "todos".equals(consulta) && indiceTarjeta > 0; }
    public boolean isHaySiguiente() { return "todos".equals(consulta) && indiceTarjeta < TARJETAS.size() - 1; }
    public void anteriorTarjeta() {
        if (isHayAnterior()) { indiceTarjeta--; direccionTarjeta = "anterior"; }
    }
    public void siguienteTarjeta() {
        if (isHaySiguiente()) { indiceTarjeta++; direccionTarjeta = "siguiente"; }
    }
    public String getDireccionTarjeta() { return direccionTarjeta; }
    public boolean isMostrarFechas() {
        return Arrays.asList("publicaciones", "alcance", "detalle").contains(getTarjetaActual());
    }

    public ResumenDashboard getResumen() { return resumen; }
    public String getError() { return error; }
    public boolean isDatosDisponibles() { return resumen != null; }
    public Date getDesde() { return desde; }
    public void setDesde(Date valor) { desde = valor; }
    public Date getHasta() { return hasta; }
    public void setHasta(Date valor) { hasta = valor; }
    public Date getHoy() { return MDashboard.fecha(LocalDate.now(MVacante.ZONA_VIGENCIA)); }
    public TimeZone getZonaHoraria() { return TimeZone.getTimeZone(MVacante.ZONA_VIGENCIA); }
    public Date getAplicadoDesde() { return aplicadoDesde; }
    public Date getAplicadoHasta() { return aplicadoHasta; }
    public PeriodoDashboard getPeriodo() { return periodo; }
    public PeriodoDashboard getAlcance() { return alcance; }
    public BarChartModel getPublicacionesGrafica() { return publicacionesGrafica; }
    public LineChartModel getAlcanceGrafica() { return alcanceGrafica; }
    public BarChartModel getRegistrosGrafica() { return registrosGrafica; }
    public PieChartModel getModalidadesGrafica() { return modalidadesGrafica; }
    public List<String> getModalidadesListado() {
        return modalidadesGrafica == null ? Collections.emptyList() : new ArrayList<>(modalidadesGrafica.getData().keySet());
    }
    public boolean isHayModalidades() { return modalidadesGrafica != null && !modalidadesGrafica.getData().isEmpty(); }
    public boolean isAlcanceDisponible() { return alcanceDisponible; }
}
