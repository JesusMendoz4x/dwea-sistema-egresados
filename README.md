# dwea-sistema-egresados


## Base de datos

Las instrucciones están en [docs/sql](docs/sql/README.md).
Para crear o actualizar la base usa un solo archivo:

```bash
mysql --default-character-set=utf8mb4 -u root -p < docs/sql/script-unico.sql
```


## Correo

Copia `sistema-residentes-ejb/src/conf/correo.properties.example` como
`correo.properties`, completa tu copia local y ejecuta Clean and Build → Run.
Git ignora el archivo local para proteger las credenciales.
Consulta [la configuración de Gmail](docs/correo-gmail.md).
