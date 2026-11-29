import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import javax.persistence.*;
import javax.validation.constraints.Size;

/** Verifica que el SQL de instalación cubra las columnas del modelo JPA actual. No requiere MySQL. */
public class EsquemaCompletoTest {
    private static int comprobaciones;
    private static void verificar(boolean condicion, String motivo) {
        comprobaciones++;
        if (!condicion) throw new AssertionError(motivo);
    }
    public static void main(String[] args) throws Exception {
        String sql = new String(Files.readAllBytes(Paths.get("docs/sql/script-unico.sql")), StandardCharsets.UTF_8);
        String ejecutable = sql.replaceAll("(?m)^\\s*--[^\\r\\n]*", "").trim();
        String primeraSentencia = ejecutable.substring(0, ejecutable.indexOf(';') + 1);
        verificar(primeraSentencia.matches("(?s)CREATE DATABASE IF NOT EXISTS `gestion_egresados`\\s+CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"),
                "El archivo debe comenzar con CREATE DATABASE válido, sin instrucciones sueltas de los comentarios");
        Map<String, String> tablas = new LinkedHashMap<>();
        Matcher matcher = Pattern.compile("CREATE TABLE IF NOT EXISTS `([^`]+)` \\((.*?)\\) ENGINE=InnoDB", Pattern.DOTALL).matcher(sql);
        while (matcher.find()) tablas.put(matcher.group(1), matcher.group(2));
        Set<String> entidades = new HashSet<>();
        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(Paths.get("sistema-residentes-ejb/src/java/modelo"), "*.java")) {
            for (Path archivo : archivos) {
                String nombre = archivo.getFileName().toString().replace(".java", "");
                Class<?> modelo = Class.forName("modelo." + nombre);
                if (!modelo.isAnnotationPresent(Entity.class)) continue;
                Table tabla = modelo.getAnnotation(Table.class);
                String nombreTabla = tabla == null || tabla.name().isEmpty() ? nombre : tabla.name();
                entidades.add(nombreTabla);
                String definicion = tablas.get(nombreTabla);
                verificar(definicion != null, "Falta tabla " + nombreTabla);
                for (Field campo : modelo.getDeclaredFields()) {
                    if (Modifier.isStatic(campo.getModifiers()) || campo.isAnnotationPresent(Transient.class)
                            || campo.isAnnotationPresent(OneToMany.class) || campo.isAnnotationPresent(ManyToMany.class)) continue;
                    Column columna = campo.getAnnotation(Column.class);
                    JoinColumn relacion = campo.getAnnotation(JoinColumn.class);
                    String nombreColumna = relacion != null ? relacion.name() :
                            columna != null && !columna.name().isEmpty() ? columna.name() : campo.getName();
                    Matcher linea = Pattern.compile("(?m)^    `" + Pattern.quote(nombreColumna) + "` ([^\\n]+)").matcher(definicion);
                    verificar(linea.find(), "Falta " + nombreTabla + "." + nombreColumna);
                    String declaracion = linea.group(1);
                    if (campo.isAnnotationPresent(Id.class))
                        verificar(definicion.contains("PRIMARY KEY (`" + nombreColumna + "`)"), "Falta clave primaria " + nombreTabla);
                    if (campo.isAnnotationPresent(GeneratedValue.class))
                        verificar(declaracion.contains("AUTO_INCREMENT"), "Falta AUTO_INCREMENT " + nombreTabla);
                    Size tamano = campo.getAnnotation(Size.class);
                    if (campo.getType() == String.class) {
                        int longitud = tamano == null ? (columna == null ? 255 : columna.length()) : tamano.max();
                        verificar(declaracion.startsWith("VARCHAR(" + longitud + ")"), "Longitud incorrecta " + nombreTabla + "." + nombreColumna);
                    }
                    if (relacion != null) {
                        Table destino = campo.getType().getAnnotation(Table.class);
                        verificar(definicion.contains("REFERENCES `" + destino.name() + "`"), "Falta relación " + nombreTabla + "." + nombreColumna);
                    }
                    Temporal temporal = campo.getAnnotation(Temporal.class);
                    if (temporal != null)
                        verificar(declaracion.startsWith(temporal.value() == TemporalType.DATE ? "DATE " : "DATETIME "), "Tipo de fecha incorrecto " + nombreTabla + "." + nombreColumna);
                    if (campo.getType() == java.math.BigDecimal.class)
                        verificar(declaracion.startsWith("DECIMAL(" + columna.precision() + "," + columna.scale() + ")"), "Precisión incorrecta " + nombreTabla + "." + nombreColumna);
                }
            }
        }
        verificar(entidades.equals(tablas.keySet()), "El esquema debe corresponder a las entidades actuales");
        Set<String> creadas = new HashSet<>();
        for (Map.Entry<String, String> tabla : tablas.entrySet()) {
            Matcher referencia = Pattern.compile("REFERENCES `([^`]+)`").matcher(tabla.getValue());
            while (referencia.find()) verificar(creadas.contains(referencia.group(1)), "Orden incorrecto para la referencia de " + tabla.getKey());
            creadas.add(tabla.getKey());
        }
        verificar(tablas.get("visualizacionVacante").contains("UNIQUE KEY `uk_visualizacion_dia` (`idVacante`, `idUsuario`, `fecha`)"), "Falta deduplicación de visualizaciones");
        System.out.println(tablas.size() + " tablas; " + comprobaciones + " comprobaciones de esquema correctas");
    }
}
