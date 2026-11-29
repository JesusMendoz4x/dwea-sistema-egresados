# Base de datos

Scripts MySQL para el esquema actual del proyecto. Se incluyen en Git con el código; no contienen registros de usuarios ni contraseñas exportadas.

## Instalar desde cero

En una base vacía, desde la raíz del proyecto:

```bash
mysql --default-character-set=utf8mb4 -u root -p < docs/sql/esquema-completo.sql
```

El archivo crea `gestion_egresados` y sus 14 tablas, incluyendo salario, modalidad, jornada y visualizaciones. Si necesitas otro nombre, cambia `CREATE DATABASE` y `USE` en el script y configura el recurso JDBC `GESTION2` de Payara para apuntar a esa base.

Es una definición de estructura basada en las entidades Java y las migraciones del repositorio, no una exportación comprobada de la base local. No contiene datos existentes, vistas, procedimientos o disparadores que pudieran haberse creado fuera del proyecto. No debe ejecutarse sobre una base que ya tenga estas tablas; usa las migraciones para actualizarla. No se ha validado su importación en un servidor MySQL desde este entorno.

**No ejecutes las migraciones 001 y 002 después del esquema completo**, porque ya incluye sus columnas y tablas.

Después configura la conexión JDBC y ejecuta Clean and Build y Run en NetBeans. JPA tiene desactivada la creación automática del esquema. `DatosIniciales` carga catálogos y ejemplos al desplegar en una base nueva; el acceso inicial se describe en `../inicializacion-y-acceso.md`.

## Actualizar una base existente

Respáldala primero. Aplica únicamente los scripts que aún no hayas ejecutado, en orden:

```bash
mysql -u root -p gestion_egresados < docs/sql/001-datos-laborales-vacantes.sql
mysql -u root -p gestion_egresados < docs/sql/002-alcance-vacantes.sql
```

- `001`: columnas `salarioMensual`, `modalidad` y `jornada` en `Vacante`.
- `002`: tabla `visualizacionVacante` para mediciones reales del feed.

Los scripts son de una sola ejecución. No hay un ejecutor automático que lleve registro de migraciones aplicadas. Si ya aplicaste 001, ejecuta solo 002. Ninguno contiene DROP ni borra los datos anteriores.

Comprueba la instalación con:

```sql
SHOW TABLES;
SHOW COLUMNS FROM Vacante;
SHOW CREATE TABLE visualizacionVacante;
```

Clonar o actualizar el repositorio no cambia automáticamente la base MySQL de cada compañero.
