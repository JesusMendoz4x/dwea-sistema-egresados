package CDI;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import logneg.FilaReporteEmpleabilidad;
import logneg.ReporteEmpleabilidad;

final class ExportadorXlsxEmpleabilidad {
    private static final String NS_MAIN = "http://schemas.openxmlformats.org/spreadsheetml/2006/main";
    private static final String NS_REL = "http://schemas.openxmlformats.org/officeDocument/2006/relationships";

    private ExportadorXlsxEmpleabilidad() { }

    static byte[] generar(ReporteEmpleabilidad reporte) {
        if (reporte == null) throw new IllegalArgumentException("Genera primero el reporte.");
        List<Hoja> hojas = Arrays.asList(
                new Hoja("Resumen", filasResumen(reporte)),
                new Hoja("Empresas", filasRanking(reporte, reporte.getEmpresas(), "Empresa")),
                new Hoja("Sectores", filasRanking(reporte, reporte.getSectores(), "Sector")),
                new Hoja("Puestos", filasRanking(reporte, reporte.getPuestos(), "Puesto")),
                new Hoja("Vacantes", filasVacantes(reporte, reporte.getVacantesPorSector())));
        try {
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            ZipOutputStream zip = new ZipOutputStream(salida);
            agregar(zip, "[Content_Types].xml", tiposContenido(hojas.size()));
            agregar(zip, "_rels/.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                    + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                    + "</Relationships>");
            agregar(zip, "xl/workbook.xml", libro(hojas));
            agregar(zip, "xl/_rels/workbook.xml.rels", relaciones(hojas.size()));
            agregar(zip, "xl/styles.xml", estilos());
            for (int i = 0; i < hojas.size(); i++) {
                agregar(zip, "xl/worksheets/sheet" + (i + 1) + ".xml", hojaXml(hojas.get(i)));
            }
            zip.close();
            return salida.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo crear el archivo Excel.", ex);
        }
    }

    private static List<List<Object>> filasResumen(ReporteEmpleabilidad reporte) {
        List<List<Object>> filas = new ArrayList<>();
        filas.add(fila("Instituto Tecnológico de Oaxaca — Reporte de empleabilidad", null));
        filas.add(fila("Generado: " + fecha(reporte.getGenerado()), null));
        filas.add(fila("", null));
        filas.add(fila("Indicador", "Valor"));
        agregarFila(filas, "Carrera", reporte.getCarrera() == null ? "Todas" : reporte.getCarrera());
        agregarFila(filas, "Año de egreso desde", reporte.getAnioDesde() == null ? "Sin límite" : reporte.getAnioDesde());
        agregarFila(filas, "Año de egreso hasta", reporte.getAnioHasta() == null ? "Sin límite" : reporte.getAnioHasta());
        agregarFila(filas, "Egresados con perfil aprobado", reporte.getEgresados());
        agregarFila(filas, "Egresados con experiencia laboral", reporte.getEgresadosConExperiencia());
        agregarFila(filas, "Empleados actualmente", reporte.getEmpleadosActuales());
        agregarFila(filas, "Tasa de empleabilidad (%)", reporte.getTasaEmpleabilidad());
        agregarFila(filas, "Experiencias registradas", reporte.getTotalExperiencias());
        agregarFila(filas, "Vacantes vigentes", reporte.getVacantesVigentes());
        agregarFila(filas, "Salario mensual promedio publicado (MXN)",
                reporte.getSalarioPromedio() == null ? "Sin dato" : reporte.getSalarioPromedio());
        return filas;
    }

    private static List<List<Object>> filasRanking(ReporteEmpleabilidad reporte,
            List<FilaReporteEmpleabilidad> datos, String etiqueta) {
        List<List<Object>> filas = base(reporte, etiqueta, "Experiencias", "Egresados");
        for (FilaReporteEmpleabilidad dato : datos) {
            agregarFila(filas, dato.getEtiqueta(), dato.getRegistros(), dato.getEgresados());
        }
        return filas;
    }

    private static List<List<Object>> filasVacantes(ReporteEmpleabilidad reporte,
            List<FilaReporteEmpleabilidad> datos) {
        List<List<Object>> filas = base(reporte, "Sector", "Vacantes vigentes", "Salario mensual promedio (MXN)");
        for (FilaReporteEmpleabilidad dato : datos) {
            agregarFila(filas, dato.getEtiqueta(), dato.getRegistros(),
                    dato.getSalarioPromedio() == null ? "Sin dato" : dato.getSalarioPromedio());
        }
        return filas;
    }

    private static List<List<Object>> base(ReporteEmpleabilidad reporte, String... encabezados) {
        List<List<Object>> filas = new ArrayList<>();
        filas.add(fila("Instituto Tecnológico de Oaxaca — Reporte de empleabilidad", null));
        filas.add(fila("Generado: " + fecha(reporte.getGenerado()), null));
        filas.add(fila("", null));
        filas.add(fila((Object[]) encabezados));
        return filas;
    }

    private static void agregarFila(List<List<Object>> filas, Object... valores) {
        filas.add(fila(valores));
    }

    private static List<Object> fila(Object... valores) {
        return new ArrayList<>(Arrays.asList(valores));
    }

    private static String fecha(Date date) {
        if (date == null) return "";
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("es", "MX"));
        formato.setTimeZone(TimeZone.getTimeZone("America/Mexico_City"));
        return formato.format(date);
    }

    private static String tiposContenido(int hojas) {
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
                .append("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">")
                .append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>")
                .append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>")
                .append("<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>")
                .append("<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>");
        for (int i = 1; i <= hojas; i++) {
            xml.append("<Override PartName=\"/xl/worksheets/sheet").append(i)
                    .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
        }
        return xml.append("</Types>").toString();
    }

    private static String libro(List<Hoja> hojas) {
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
                .append("<workbook xmlns=\"").append(NS_MAIN).append("\" xmlns:r=\"").append(NS_REL).append("\"><sheets>");
        for (int i = 0; i < hojas.size(); i++) {
            xml.append("<sheet name=\"").append(escapar(hojas.get(i).nombre)).append("\" sheetId=\"")
                    .append(i + 1).append("\" r:id=\"rId").append(i + 1).append("\"/>");
        }
        return xml.append("</sheets></workbook>").toString();
    }

    private static String relaciones(int hojas) {
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
                .append("<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for (int i = 1; i <= hojas; i++) {
            xml.append("<Relationship Id=\"rId").append(i)
                    .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
                    .append(i).append(".xml\"/>");
        }
        xml.append("<Relationship Id=\"rId").append(hojas + 1)
                .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>");
        return xml.append("</Relationships>").toString();
    }

    private static String estilos() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<styleSheet xmlns=\"" + NS_MAIN + "\"><fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><color rgb=\"FFFFFFFF\"/><sz val=\"11\"/><name val=\"Calibri\"/></font></fonts>"
                + "<fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF193C5C\"/><bgColor indexed=\"64\"/></patternFill></fill></fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"2\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/></cellXfs>"
                + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles></styleSheet>";
    }

    private static String hojaXml(Hoja hoja) {
        int columnas = 1;
        for (List<Object> fila : hoja.filas) columnas = Math.max(columnas, fila.size());
        String ultimaColumna = referenciaColumna(columnas);
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
                .append("<worksheet xmlns=\"").append(NS_MAIN).append("\"><dimension ref=\"A1:")
                .append(ultimaColumna).append(hoja.filas.size()).append("\"/><sheetViews><sheetView workbookViewId=\"0\"/></sheetViews>")
                .append("<sheetFormatPr defaultRowHeight=\"18\"/><cols><col min=\"1\" max=\"1\" width=\"36\" customWidth=\"1\"/>");
        if (columnas > 1) xml.append("<col min=\"2\" max=\"").append(columnas).append("\" width=\"22\" customWidth=\"1\"/>");
        xml.append("</cols><sheetData>");
        for (int filaIndice = 0; filaIndice < hoja.filas.size(); filaIndice++) {
            List<Object> fila = hoja.filas.get(filaIndice);
            int numeroFila = filaIndice + 1;
            xml.append("<row r=\"").append(numeroFila).append("\">");
            for (int columna = 0; columna < fila.size(); columna++) {
                Object valor = fila.get(columna);
                if (valor == null) continue;
                String referencia = referenciaColumna(columna + 1) + numeroFila;
                boolean encabezado = (filaIndice == 0) || (filaIndice == 3);
                escribirCelda(xml, referencia, valor, encabezado ? 1 : 0);
            }
            xml.append("</row>");
        }
        xml.append("</sheetData>");
        if (columnas > 1) {
            xml.append("<mergeCells count=\"1\"><mergeCell ref=\"A1:").append(ultimaColumna).append("1\"/></mergeCells>");
        }
        return xml.append("</worksheet>").toString();
    }

    private static void escribirCelda(StringBuilder xml, String referencia, Object valor, int estilo) {
        xml.append("<c r=\"").append(referencia).append("\" s=\"").append(estilo).append("\"");
        if (valor instanceof Number || valor instanceof BigDecimal) {
            xml.append("><v>").append(valor.toString()).append("</v></c>");
        } else {
            xml.append(" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
                    .append(escapar(valor.toString())).append("</t></is></c>");
        }
    }

    private static String referenciaColumna(int numero) {
        StringBuilder referencia = new StringBuilder();
        while (numero > 0) {
            int residuo = (numero - 1) % 26;
            referencia.insert(0, (char) ('A' + residuo));
            numero = (numero - 1) / 26;
        }
        return referencia.toString();
    }

    private static String escapar(String valor) {
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < valor.length(); i++) {
            char caracter = valor.charAt(i);
            switch (caracter) {
                case '&': resultado.append("&amp;"); break;
                case '<': resultado.append("&lt;"); break;
                case '>': resultado.append("&gt;"); break;
                case '"': resultado.append("&quot;"); break;
                case '\'': resultado.append("&apos;"); break;
                default:
                    if (caracter >= 0x20 || caracter == '\t' || caracter == '\n' || caracter == '\r') {
                        resultado.append(caracter);
                    }
            }
        }
        return resultado.toString();
    }

    private static void agregar(ZipOutputStream zip, String ruta, String contenido) throws IOException {
        zip.putNextEntry(new ZipEntry(ruta));
        zip.write(contenido.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static final class Hoja {
        private final String nombre;
        private final List<List<Object>> filas;

        private Hoja(String nombre, List<List<Object>> filas) {
            this.nombre = nombre;
            this.filas = filas;
        }
    }
}
