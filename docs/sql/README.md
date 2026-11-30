# Preparar la base de datos

Usa un solo archivo, tanto para una instalación nueva como para actualizar una base existente:

```bash
mysql --default-character-set=utf8mb4 -u root -p < docs/sql/script-unico.sql
```

Ejecuta el comando desde la raíz del proyecto. El archivo crea `gestion_egresados` y las tablas que falten; agrega las columnas laborales, las visualizaciones y la restricción de correo único solo cuando hacen falta. Puede ejecutarse otra vez sin volver a agregar las mismas columnas o tablas. No elimina ni fusiona registros.

Después ejecuta **Clean and Build → Run** en NetBeans. El recurso JDBC `GESTION2` debe apuntar a esa base. Si todos comparten una base, basta que una persona la prepare; si cada compañero tiene su base, cada uno ejecuta el mismo comando.

## Si ya tienes datos

Respalda la base antes de actualizarla. Si hay correos repetidos, el archivo los muestra y MySQL rechazará el índice único. Corrige esos registros según corresponda y vuelve a ejecutar **el mismo archivo**; los pasos ya aplicados se omitirán. No se borra ninguna cuenta automáticamente.

El script cubre instalaciones nuevas y bases con el esquema anterior de este proyecto. No repara cambios manuales arbitrarios en tipos de columnas o relaciones. Es una definición basada en las entidades Java, no un respaldo de los datos de tu máquina. La importación real requiere MySQL; no se ha ejecutado desde este entorno.

## Configuración inicial

- El script usa el nombre `gestion_egresados`. Para usar otro, ajusta `CREATE DATABASE` y `USE` y la conexión de `GESTION2` en Payara.
- JPA no actualiza automáticamente columnas de tablas existentes; ejecuta el script antes de desplegar para aplicar nuevas columnas.
- Al desplegar en una base nueva, `DatosIniciales` carga los catálogos y ejemplos. El acceso inicial se describe en `../inicializacion-y-acceso.md`.
- Los archivos numerados 001 a 009 y `esquema-completo.sql` quedan como referencia de los cambios anteriores. Para preparar la base usa únicamente `script-unico.sql`; no es necesario ejecutarlos además.

Clonar el repositorio o hacer `git pull` trae el archivo SQL, pero no modifica MySQL automáticamente.
