package CDI;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import logneg.FilaReporteEmpleabilidad;
import logneg.ReporteEmpleabilidad;

public class ExportadoresEmpleabilidadTest {
    private static int comprobaciones;

    public static void main(String[] args) throws Exception {
        ReporteEmpleabilidad reporte = new ReporteEmpleabilidad();
        reporte.setGenerado(new Date(0));
        reporte.setCarrera("Ingeniería en Sistemas");
        reporte.setAnioDesde(2020);
        reporte.setAnioHasta(2025);
        reporte.setEgresados(8);
        reporte.setEgresadosConExperiencia(5);
        reporte.setEmpleadosActuales(3);
        reporte.setTotalExperiencias(9);
        reporte.setVacantesVigentes(2);
        reporte.getEmpresas().add(new FilaReporteEmpleabilidad("A & B <C>", 4, 3, null));
        reporte.getSectores().add(new FilaReporteEmpleabilidad("Tecnologías de información", 7, 4, null));
        reporte.getPuestos().add(new FilaReporteEmpleabilidad("Desarrollador Java", 3, 2, null));

        byte[] excel = ExportadorXlsxEmpleabilidad.generar(reporte);
        Map<String, String> entradas = leerLibro(excel);
        verificar(entradas.containsKey("xl/workbook.xml"), "El XLSX contiene su libro de trabajo.");
        verificar(entradas.get("xl/workbook.xml").contains("name=\"Resumen\"")
                && entradas.get("xl/workbook.xml").contains("name=\"Empresas\"")
                && entradas.get("xl/workbook.xml").contains("name=\"Sectores\"")
                && entradas.get("xl/workbook.xml").contains("name=\"Puestos\"")
                && entradas.get("xl/workbook.xml").contains("name=\"Vacantes\""),
                "El XLSX incluye las cinco hojas del reporte.");
        verificar(entradas.get("xl/worksheets/sheet2.xml").contains("A &amp; B &lt;C&gt;"),
                "El XLSX escapa valores de texto sin perder datos.");
        verificar(entradas.get("xl/worksheets/sheet1.xml").contains("Sin dato"),
                "El XLSX distingue salarios faltantes de un salario cero.");

        byte[] pdf = ExportadorPdfEmpleabilidad.generar(reporte);
        String pdfTexto = new String(pdf, Charset.forName("windows-1252"));
        verificar(pdfTexto.startsWith("%PDF-1.4"), "La exportación PDF tiene una cabecera válida.");
        verificar(pdfTexto.contains("EMPRESAS CON MAYOR INCIDENCIA") && pdfTexto.contains("A & B <C>"),
                "El PDF contiene las métricas y valores del reporte.");
        verificar(pdfTexto.contains("Sin dato MXN"), "El PDF comunica cuando no hay datos salariales.");
        int inicioXref = pdfTexto.lastIndexOf("startxref\n");
        String xrefTexto = pdfTexto.substring(inicioXref + "startxref\n".length()).trim().split("\\R", 2)[0];
        long offsetXref = Long.parseLong(xrefTexto);
        verificar(pdfTexto.substring((int) offsetXref).startsWith("xref\n"), "La tabla de referencias PDF está localizada.");
        System.out.println(comprobaciones + " comprobaciones de exportación correctas");
    }

    private static Map<String, String> leerLibro(byte[] archivo) throws Exception {
        Map<String, String> entradas = new HashMap<>();
        ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(archivo), StandardCharsets.UTF_8);
        ZipEntry entrada;
        while ((entrada = zip.getNextEntry()) != null) {
            ByteArrayOutputStream contenido = new ByteArrayOutputStream();
            byte[] bloque = new byte[1024];
            int leidos;
            while ((leidos = zip.read(bloque)) != -1) contenido.write(bloque, 0, leidos);
            String xml = new String(contenido.toByteArray(), StandardCharsets.UTF_8);
            DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
            entradas.put(entrada.getName(), xml);
            zip.closeEntry();
        }
        zip.close();
        return entradas;
    }

    private static void verificar(boolean condicion, String mensaje) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(mensaje);
    }
}
