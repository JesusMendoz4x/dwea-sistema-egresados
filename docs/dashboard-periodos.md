# Dashboard: publicaciones y alcance

## Preparación

1. Respalda la base de datos del recurso JDBC `GESTION2`.
2. Ejecuta una sola vez `docs/sql/002-alcance-vacantes.sql` en esa base. La migración agrega `visualizacionVacante`, sin modificar registros existentes. Necesita las tablas `Vacante` y `Usuario` con claves INT y motor InnoDB.
3. Ejecuta Clean and Build y Run en NetBeans; se agregaron EJB, una entidad y controladores Java.

El servicio comprueba si existe la tabla de medición antes de consultarla o registrar visitas. Sin la tabla nueva, la consulta de publicaciones sigue funcionando; el panel de alcance muestra «no disponible», no un cero inventado. No hay mediciones de alcance anteriores a la activación de esta función.

## Definición de las métricas

- Publicadas: vacantes distintas cuya **primera publicación** está dentro del rango, incluyendo sus dos extremos. Una republicación no suma otra vacante. No equivale a vacantes actualmente vigentes.
- Alcance del periodo: egresados distintos que vieron al menos una vacante en el rango. Se calcula directamente con `COUNT(DISTINCT idUsuario)`; no se suman los puntos de la gráfica.
- Gráfica de alcance: egresados distintos de cada día o mes. Una misma persona puede aparecer en varios días o meses.
- Visualizaciones registradas: una por usuario, vacante y día; no cuenta recargas repetidas ese día como visitas nuevas. No es el número de personas ni cada impresión bruta.
- La interfaz considera una tarjeta vista cuando al menos el 25 % permanece visible durante un segundo, con la pestaña activa. Se usa IntersectionObserver; sin ese soporte o si falla la conexión, no se registra. Es una medición aproximada de exposición, no una prueba de lectura.
- Solo se registra desde el feed autenticado de egresados. La sesión proporciona la identidad; el cliente no envía el usuario. El EJB comprueba el rol, la vigencia y la publicación. Las vistas previas administrativas no cuentan.
- Se guarda la fecha de México (`America/Mexico_City`). La clave única de la base evita duplicados concurrentes. La eliminación de una vacante o usuario elimina sus mediciones por las claves foráneas; los indicadores representan los registros conservados, no un archivo histórico inmutable.

## Resumen general

El resumen superior muestra egresados, empresas, vacantes, avisos de tipo `Aviso`, eventos, credenciales pendientes, mensajes y administradores. Son totales actuales del sistema: no los filtra el rango de las gráficas. Se actualizan al consultar un periodo válido. El conteo de avisos usa una consulta COUNT con filtro por tipo, no el total de cualquier notificación.

## Rango y visualización

El rango inicial va del primer día del mes a hoy. Debe incluir ambas fechas, estar ordenado, no terminar en el futuro y ser menor de diez años. Hasta 62 días se agrupa por día; para periodos mayores se agrupa por mes. Los intervalos sin actividad aparecen con cero. La primera gráfica compara vacantes publicadas y visualizaciones con colores y leyendas distintos. Las visualizaciones pueden corresponder a vacantes publicadas antes del rango. Si no está disponible la medición, esa serie se omite y se muestra un aviso; no se reemplaza por ceros. La tabla incluye también visualizaciones por intervalo. Las etiquetas de los resultados muestran las fechas realmente consultadas.

`ADashboard` (WAR) construye `BarChartModel` y `LineChartModel` de PrimeFaces 5. `MDashboard` y `MAlcanceVacantes` (EJB) ejecutan las consultas JPA. `PeriodoDashboard` agrupa y completa intervalos vacíos en Java. JavaScript solo observa visibilidad y ajusta el tamaño de las gráficas al redimensionar la ventana.

## Verificación manual

1. Selecciona un día que tenga publicaciones y comprueba el resultado con las fechas guardadas en `publicacionVacante`; prueba también un periodo vacío.
2. Prueba fechas invertidas, una fecha vacía y una fecha futura: deben aparecer mensajes y conservarse las etiquetas del último resultado válido.
3. En una sesión de egresado, observa una tarjeta por al menos un segundo. Consulta ese día en el dashboard: debe aumentar alcance y visualizaciones.
4. Recarga el mismo feed: los conteos del mismo egresado y vacante no deben aumentar ese día.
5. Usa otro egresado: el alcance debe aumentar. Observa otra vacante con el primer usuario: aumentan las visualizaciones, pero no el alcance total.
6. Abre la vista previa administrativa: los indicadores no deben aumentar.
7. Prueba un rango de más de 62 días: ambas gráficas y la tabla deben agruparse por mes.

Estas comprobaciones requieren Payara y MySQL con la migración aplicada. Las pruebas aisladas en `tests/DashboardPeriodoTest.java` cubren fechas, límites y agrupación sin conectarse a la base.


## Gráficas generales

Además del análisis por periodo, el dashboard muestra barras de registros por sección y un pastel de vacantes por modalidad. Ambas visualizan totales actuales y no cambian de significado al seleccionar fechas. El pastel agrupa categorías excluyentes; no mezcla usuarios, empresas y avisos como partes de un mismo total. Las vacantes sin modalidad cuentan como «Sin especificar» y los valores anteriores no reconocidos como «Otras». Si no hay vacantes, se muestra un estado vacío.

La interfaz usa «Personas alcanzadas» y «Personas distintas» para explicar el alcance: si una persona observa varias vacantes, cuenta una sola vez como persona alcanzada dentro del periodo. Las visualizaciones siguen contando una por persona, vacante y día.


## Selector de consultas

El dashboard abre en «Resumen general». El combobox ofrece resumen, publicaciones/visualizaciones, personas alcanzadas, modalidades, detalle por fecha y «Todos». Cada consulta ocupa una tarjeta horizontal; «Todos» permite recorrer las cinco con flechas anterior/siguiente, sin apilarlas todas. Las flechas se deshabilitan en los extremos y cuando solo hay una tarjeta. No hay avance automático.

El controlador Java `ADashboard` mantiene la selección y el índice en ámbito de vista. Los cambios de selección y las flechas procesan solo su componente para que las fechas no bloqueen la navegación. El rango se solicita en publicaciones, alcance y detalle; resumen y modalidades conservan los totales generales. Las transiciones CSS respetan la preferencia de movimiento reducido.

Los fragmentos JSF de cada tarjeta están en `web/templates/dashboard/` del WAR. No hay una nueva migración de base de datos para este cambio de presentación.
