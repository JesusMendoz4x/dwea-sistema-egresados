# dwea-sistema-egresados


## Base de datos

Las instrucciones están en [docs/sql](docs/sql/README.md).
Para crear o actualizar la base usa un solo archivo:

```bash
mysql --default-character-set=utf8mb4 -u root -p < docs/sql/script-unico.sql
```

## Reportes de empleabilidad (HU17)

Administración y Vinculación pueden abrir **Egresados → Reportes de empleabilidad**, filtrar por carrera y año de egreso y descargar el reporte en PDF o Excel. Los perfiles se consideran solo cuando están aprobados y la cuenta permanece activa. La metodología y el tratamiento de empresas sin sector están descritos en [docs/reportes-empleabilidad.md](docs/reportes-empleabilidad.md).


## Correo

Copia `sistema-residentes-ejb/src/conf/correo.properties.example` como
`correo.properties`, completa tu copia local y ejecuta Clean and Build → Run.
Git ignora el archivo local para proteger las credenciales.
Consulta [la configuración de Gmail](docs/correo-gmail.md).

## Portal móvil para Android

El proyecto Flutter está en [movil/](movil/README.md) y utiliza el portal de egresados desplegado en Payara.
