# dwea-sistema-egresados


## Base de datos

Las instrucciones están en [docs/sql](docs/sql/README.md).
Para crear o actualizar la base usa un solo archivo:

```bash
mysql --default-character-set=utf8mb4 -u root -p < docs/sql/script-unico.sql
```


## Correo

Completa tu copia de `sistema-residentes-ejb/src/conf/correo.properties` y ejecuta
Clean and Build → Run. El archivo compartido debe conservar los valores vacíos.
Consulta [la configuración de Gmail](docs/correo-gmail.md).
