# Datos laborales de vacantes

La migración `sql/001-datos-laborales-vacantes.sql` agrega salario mensual, modalidad y jornada a `Vacante`. No elimina ni rellena datos anteriores.

## Actualizar una base existente

1. Respalda la base usada por el recurso JDBC `GESTION2` de Payara. Confirma el nombre de la base en ese recurso antes de ejecutar el script.
2. Ejecuta `sql/script-unico.sql`, que prepara tanto bases nuevas como bases anteriores y omite los cambios ya aplicados.
3. Verifica con `SHOW COLUMNS FROM Vacante;` que existen las tres columnas.
4. Ejecuta Clean and Build y Run en NetBeans para desplegar los cambios de Java.

No despliegues esta versión antes de migrar: JPA consultará las columnas nuevas. La creación automática del esquema queda desactivada (`database.action=none`); tanto instalaciones nuevas como existentes se preparan con `sql/script-unico.sql`. Cada compañero debe actualizar su propia base; clonar Git no modifica MySQL.

## Reglas

- Salario: monto mensual en MXN, opcional, mayor que cero, máximo 9,999,999,999.99 y hasta dos decimales. Vacío significa «Salario no especificado», no salario cero ni «a convenir».
- Modalidad: Presencial, Híbrida o Remota.
- Jornada: Tiempo completo, Medio tiempo o Por horas. Indica la dedicación, no el tipo de contrato.
- Modalidad y jornada son obligatorias al publicar o guardar una edición. Las vacantes antiguas muestran «Sin especificar» hasta que se completen.
- Las validaciones se ejecutan en Java, además de los campos obligatorios de JSF.

Para volver a la versión anterior de la aplicación se pueden conservar las columnas nuevas; esa versión las ignora. No hace falta borrarlas.
