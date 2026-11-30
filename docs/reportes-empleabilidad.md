# Reportes de empleabilidad (HU17)

El acceso está en **Egresados → Reportes de empleabilidad** para los roles Administración y Vinculación. Cada generación consulta los datos actuales del sistema y permite filtrar perfiles por carrera y por rango de año de egreso.

## Criterios y métricas

- Se incluyen egresados con perfil **Aprobado**, cuenta **Activa** y rol Egresado.
- La tasa de empleabilidad divide los perfiles con al menos una experiencia marcada como actual entre los perfiles incluidos. Cada egresado se cuenta una sola vez, aunque tenga más de una experiencia actual.
- Experiencias, empresas y puestos cuentan registros laborales; también se informa el número de egresados distintos en cada grupo. Las tablas de empresas y puestos muestran los diez grupos con más registros.
- Las experiencias se asignan a un sector cuando el nombre de la empresa coincide con uno del catálogo, ignorando mayúsculas y espacios repetidos. Nombres que no coinciden, empresas sin sector o nombres de empresa duplicados con sectores diferentes se agrupan como **Sin clasificar**.
- Vacantes publicadas con vigencia de hoy en adelante y salario promedio se calculan con datos actuales. No cambian al filtrar carrera o año de egreso. El salario promedio considera solo vacantes con salario informado; si ninguna lo tiene, se muestra **Sin dato**.

## Catálogo de sectores

En **Administración → Empresas**, asigna un sector a cada empresa; el catálogo incluye **Otro**. El sistema incorpora las opciones iniciales de catálogo al iniciar. Las empresas preexistentes sin sector se mantienen y sus experiencias aparecen como **Sin clasificar** hasta que se clasifiquen.

En una base existente ejecuta `docs/sql/009-sector-empleabilidad.sql` antes de desplegar; para una base nueva o una actualización completa usa `docs/sql/script-unico.sql`.

## Exportaciones

El PDF descargable contiene el resumen, criterios, metodología y tablas. El archivo Excel contiene hojas separadas de resumen, empresas, sectores, puestos y vacantes. Ambos corresponden a la generación visible; vuelve a generar el reporte para consultar cambios posteriores.
