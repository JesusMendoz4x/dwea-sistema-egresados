# Registro público de egresados

Rama: `feature/perfiles-egresados`.

## Activar en una base existente

1. Respalda la base usada por `GESTION2`.
2. Revisa los correos repetidos:

   ```sql
   SELECT LOWER(TRIM(correo)) AS correoNormalizado, COUNT(*) AS repeticiones
   FROM Usuario
   GROUP BY LOWER(TRIM(correo))
   HAVING COUNT(*) > 1;
   ```

   Si aparecen filas, corrige los duplicados según corresponda antes de continuar. El script no elimina ni fusiona cuentas.
3. Desde la raíz del proyecto ejecuta:

   ```bash
   mysql --default-character-set=utf8mb4 -u root -p < docs/sql/script-unico.sql
   ```

4. Configura el remitente según `correo-gmail.md`. Ejecuta **Clean and Build → Run** en NetBeans. Se agregan EJB y controladores: refrescar solo el XHTML no basta.
5. En el login pulsa **Crear cuenta de egresado**. La ruta pública es `/registro-egresado.xhtml`.

El mismo `docs/sql/script-unico.sql` sirve para instalaciones nuevas y bases anteriores: detecta qué columnas, tablas e índice faltan. No necesitas ejecutar los scripts numerados aparte.

## Flujo

- El formulario solicita nombre, correo, carrera del catálogo, año de egreso, contraseña y confirmación.
- Java valida los datos; el año va de 1900 al año actual. Las contraseñas deben coincidir y tener entre 10 y 128 caracteres.
- El servidor asigna siempre rol **Egresado** y estado **Pendiente**. La petición no acepta rol, estado ni identificador de otro usuario. Confirmar el código verifica el correo, pero la cuenta permanece **Pendiente** hasta que un directivo aprueba el registro en **Gestión de egresados**.
- Se crean `Usuario`, `Egresado`, `CuentaAcceso` y el código de confirmación en una transacción EJB. La cuenta nueva tiene `correoConfirmado=false` y no puede iniciar sesión hasta verificar su correo. La excepción de aplicación marca rollback si una creación falla. El hash usa el mismo PBKDF2 que el login existente; no se guarda contraseña en texto plano.
- Se normaliza el correo (espacios exteriores y minúsculas). La columna generada y su índice único evitan duplicados, incluso en registros concurrentes y altas desde Administración.
- El servicio comprueba que exista el índice antes de habilitar el registro público. Si falta la migración o falla la consulta, la página muestra que el registro no está disponible; el login existente continúa funcionando.
- Al terminar se redirige a Confirmar correo. El usuario introduce el código recibido y confirma su dirección; después se le informa que podrá acceder cuando un directivo apruebe su registro. No hay inicio automático. La recuperación de contraseña también acredita la propiedad del correo, pero no omite la aprobación.
- En **Gestión de egresados**, el directivo revisa las solicitudes con correo confirmado y aprueba o rechaza el registro. El resultado se comunica al egresado en la plataforma y por correo; las cuentas rechazadas no pueden iniciar sesión.
- Después de la aprobación, el egresado inicia sesión y abre **Mi perfil**. Puede actualizar su nombre, teléfono, ciudad, carrera, año de egreso y resumen profesional; el correo de acceso permanece de solo lectura. También puede agregar o quitar formaciones, experiencias, habilidades y enlaces de portafolio. Las fechas deben ser válidas y las URL deben usar `http://` o `https://`.
- Al guardar, el perfil profesional se envía a revisión. El directivo lo aprueba o lo rechaza con un comentario desde **Gestión de egresados**; el egresado recibe una notificación en la plataforma y por correo. Un perfil rechazado puede corregirse y volver a enviarse. Los datos se guardan en la base de datos y se vuelven a cargar al regresar a **Mi perfil**.
- La vista consulta únicamente el perfil asociado al usuario de la sesión; no acepta un ID de perfil desde la URL.

## Código

- WAR: `web/registro-egresado.xhtml`, `CDI/ARegistroEgresado.java` y `CDI/APerfilEgresado.java`.
- EJB: `logneg/MRegistroEgresado.java`, `RegistroEgresadoException.java` y los DAO existentes.
- La pantalla pública queda fuera de `/vistas/*`; las vistas administrativas y del portal conservan su filtro de sesión y rol.

## Verificación

`tests/RegistroEgresadoTest.java` usa DAO aislados para verificar datos válidos/incorrectos, duplicados, normalización, asociación de los tres registros, hash y configuración de rollback. Las pruebas aisladas no ejecutan el rollback real de MySQL ni verifican la interfaz en un navegador.

Después de aplicar la migración y desplegar, prueba:

1. Abrir registro desde el login sin sesión y crear una cuenta nueva. Antes de confirmar, el login debe rechazarla. Confirmar con el código enviado por correo.
2. Confirmar el correo: la cuenta debe seguir pendiente, mostrar el aviso de aprobación y no permitir iniciar sesión.
3. Aprobar el registro desde **Gestión de egresados** y comprobar que el egresado recibe el resultado; después iniciar sesión.
4. Completar **Mi perfil** con datos personales, formación, experiencia, habilidades y enlaces; guardar, recargar la vista y verificar que persiste.
5. Probar fechas incoherentes, campos obligatorios y URL inválidas. El guardado debe mostrar validación y no persistir los cambios inválidos.
6. Comprobar que el perfil enviado aparece en **Gestión de egresados**; aprobarlo o rechazarlo con comentario y verificar la notificación recibida.
7. Intentar un correo ya utilizado, incluyendo cambios de mayúsculas y espacios: debe rechazarse sin otro perfil. Verificar también que una cuenta egresada no puede acceder a rutas administrativas.
8. Si se prueba concurrencia, confirmar que dos registros simultáneos con el mismo correo producen una sola cuenta y un solo perfil. Esta prueba requiere un contenedor EJB y la migración aplicada.

Los flujos y límites de códigos están descritos en `codigos-acceso.md`. El script unificado incorpora la tabla y los campos necesarios; vuelve a ejecutarlo antes de desplegar esta versión.
