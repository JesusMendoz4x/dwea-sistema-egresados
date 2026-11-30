package CDI;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import logneg.FilaReporteEmpleabilidad;
import logneg.ReporteEmpleabilidad;

final class ExportadorPdfEmpleabilidad {
    private static final Charset PDF_CHARSET = Charset.forName("windows-1252");
    private static final int LINEAS_POR_PAGINA = 48;

    private ExportadorPdfEmpleabilidad() { }

    static byte[] generar(ReporteEmpleabilidad reporte) {
        if (reporte == null) throw new IllegalArgumentException("Genera primero el reporte.");
        List<String> lineas = construirLineas(reporte);
        List<List<String>> paginas = new ArrayList<>();
        for (int i = 0; i < lineas.size(); i += LINEAS_POR_PAGINA) {
            paginas.add(new ArrayList<>(lineas.subList(i, Math.min(i + LINEAS_POR_PAGINA, lineas.size()))));
        }
        try {
            return crearPdf(paginas, reporte.getGenerado());
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo crear el archivo PDF.", ex);
        }
    }

    private static List<String> construirLineas(ReporteEmpleabilidad reporte) {
        List<String> lineas = new ArrayList<>();
        lineas.add("REPORTE DE EMPLEABILIDAD");
        lineas.add("Generado: " + fecha(reporte.getGenerado()));
        lineas.add("Carrera: " + (reporte.getCarrera() == null ? "Todas" : reporte.getCarrera()));
        lineas.add("Año de egreso: " + limite(reporte.getAnioDesde()) + " a " + limite(reporte.getAnioHasta()));
        lineas.add("");
        lineas.add("INDICADORES");
        lineas.add("Perfiles aprobados: " + reporte.getEgresados());
        lineas.add("Egresados con experiencia: " + reporte.getEgresadosConExperiencia());
        lineas.add("Empleados actualmente: " + reporte.getEmpleadosActuales());
        lineas.add("Tasa de empleabilidad: " + reporte.getTasaEmpleabilidad().toPlainString() + "%");
        lineas.add("Experiencias laborales registradas: " + reporte.getTotalExperiencias());
        lineas.add("Vacantes vigentes (no filtradas por cohorte/carrera): " + reporte.getVacantesVigentes());
        lineas.add("Salario mensual promedio publicado: " + moneda(reporte.getSalarioPromedio()) + " MXN");
        lineas.add("");
        agregarSeccion(lineas, "EMPRESAS CON MAYOR INCIDENCIA", reporte.getEmpresas(), "Empresa");
        agregarSeccion(lineas, "SECTORES DE INSERCION LABORAL", reporte.getSectores(), "Sector");
        agregarSeccion(lineas, "PUESTOS MAS FRECUENTES", reporte.getPuestos(), "Puesto");
        lineas.add("VACANTES VIGENTES POR SECTOR");
        lineas.add(String.format(Locale.ROOT, "%-34.34s %10s %18s", "Sector", "Vacantes", "Salario promedio"));
        for (FilaReporteEmpleabilidad fila : reporte.getVacantesPorSector()) {
            lineas.add(String.format(Locale.ROOT, "%-34.34s %10d %18s", fila.getEtiqueta(), fila.getRegistros(),
                    fila.getSalarioPromedio() == null ? "Sin dato" : moneda(fila.getSalarioPromedio())));
        }
        lineas.add("");
        lineas.add("METODOLOGIA");
        lineas.add("La tasa divide egresados con experiencia marcada como actual entre perfiles aprobados");
        lineas.add("con cuenta activa, según los filtros seleccionados. Las experiencias laborales se");
        lineas.add("clasifican al coincidir el nombre de empresa con el catálogo; las demás quedan");
        lineas.add("como 'Sin clasificar'. Las vacantes reflejan vigencias actuales y no usan los filtros");
        lineas.add("de cohorte y carrera.");
        return lineas;
    }

    private static void agregarSeccion(List<String> lineas, String titulo,
            List<FilaReporteEmpleabilidad> filas, String etiqueta) {
        lineas.add(titulo);
        lineas.add(String.format(Locale.ROOT, "%-34.34s %10s %10s", etiqueta, "Registros", "Egresados"));
        for (FilaReporteEmpleabilidad fila : filas) {
            lineas.add(String.format(Locale.ROOT, "%-34.34s %10d %10d",
                    fila.getEtiqueta(), fila.getRegistros(), fila.getEgresados()));
        }
        lineas.add("");
    }

    private static String limite(Integer anio) {
        return anio == null ? "Sin límite" : anio.toString();
    }

    private static String moneda(BigDecimal valor) {
        return valor == null ? "Sin dato" : valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String fecha(Date date) {
        if (date == null) return "";
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("es", "MX"));
        formato.setTimeZone(TimeZone.getTimeZone("America/Mexico_City"));
        return formato.format(date);
    }

    private static byte[] crearPdf(List<List<String>> paginas, Date generado) throws IOException {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        escribir(salida, "%PDF-1.4\n");
        int objetos = 3 + paginas.size() * 2;
        long[] offsets = new long[objetos + 1];
        escribirObjeto(salida, offsets, 1, "<< /Type /Catalog /Pages 2 0 R >>");
        StringBuilder referencias = new StringBuilder();
        for (int i = 0; i < paginas.size(); i++) referencias.append(4 + i * 2).append(" 0 R ");
        escribirObjeto(salida, offsets, 2, "<< /Type /Pages /Kids [" + referencias + "] /Count " + paginas.size() + " >>");
        escribirObjeto(salida, offsets, 3, "<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>");
        for (int i = 0; i < paginas.size(); i++) {
            int paginaId = 4 + i * 2;
            int contenidoId = paginaId + 1;
            escribirObjeto(salida, offsets, paginaId, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842]"
                    + " /Resources << /Font << /F1 3 0 R >> >> /Contents " + contenidoId + " 0 R >>");
            byte[] contenido = contenidoPagina(paginas.get(i), i + 1, paginas.size(), generado);
            offsets[contenidoId] = salida.size();
            escribir(salida, contenidoId + " 0 obj\n<< /Length " + contenido.length + " >>\nstream\n");
            salida.write(contenido);
            escribir(salida, "\nendstream\nendobj\n");
        }
        long xref = salida.size();
        escribir(salida, "xref\n0 " + (objetos + 1) + "\n0000000000 65535 f \n");
        for (int i = 1; i <= objetos; i++) {
            escribir(salida, String.format(Locale.ROOT, "%010d 00000 n \n", offsets[i]));
        }
        escribir(salida, "trailer\n<< /Size " + (objetos + 1) + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF");
        return salida.toByteArray();
    }

    private static byte[] contenidoPagina(List<String> lineas, int pagina, int totalPaginas, Date generado) throws IOException {
        ByteArrayOutputStream contenido = new ByteArrayOutputStream();
        escribir(contenido, "BT\n/F1 12 Tf\n50 800 Td\n(" + escapar("TECNOLÓGICO NACIONAL DE MÉXICO") + ") Tj\n");
        escribir(contenido, "0 -16 Td\n/F1 9 Tf\n(" + escapar("INSTITUTO TECNOLÓGICO DE OAXACA | " + fecha(generado)) + ") Tj\n");
        escribir(contenido, "0 -24 Td\n/F1 11 Tf\n(" + escapar("REPORTE DE EMPLEABILIDAD") + ") Tj\n/F1 8 Tf\n");
        int inicio = pagina == 1 ? 1 : 0;
        for (int i = inicio; i < lineas.size(); i++) {
            escribir(contenido, "0 -14 Td\n(" + escapar(limitarLinea(lineas.get(i))) + ") Tj\n");
        }
        escribir(contenido, "ET\nBT\n/F1 8 Tf\n500 25 Td\n(" + pagina + " / " + totalPaginas + ") Tj\nET\n");
        return contenido.toByteArray();
    }

    private static String limitarLinea(String texto) {
        return texto.length() > 100 ? texto.substring(0, 100) : texto;
    }

    private static String escapar(String texto) {
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char caracter = texto.charAt(i);
            if (caracter == '\\' || caracter == '(' || caracter == ')') resultado.append('\\');
            if (caracter >= 0x20 && caracter <= 0xff) resultado.append(caracter);
            else if (caracter == '\t') resultado.append(' ');
            else resultado.append('?');
        }
        return resultado.toString();
    }

    private static void escribirObjeto(ByteArrayOutputStream salida, long[] offsets, int id, String contenido) throws IOException {
        offsets[id] = salida.size();
        escribir(salida, id + " 0 obj\n" + contenido + "\nendobj\n");
    }

    private static void escribir(ByteArrayOutputStream salida, String texto) throws IOException {
        salida.write(texto.getBytes(PDF_CHARSET));
    }
}
