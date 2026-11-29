# Confirmación de correo y recuperación de contraseña

## Preparar

1. Copia `sistema-residentes-ejb/src/conf/correo.properties.example` como `correo.properties` en la misma carpeta y configura tu Gmail según `correo-gmail.md`. El archivo local `correo.properties` está ignorado por Git. La configuración externa anterior sigue siendo una alternativa.
2. Desde la raíz del proyecto, prepara la base **antes de desplegar**:

   ```bash
   mysql --default-character-set=utf8mb4 -u root -p < docs/sql/script-unico.sql
   ```

3. Ejecuta Clean and Build → Run en NetBeans. Cambiaron entidades JPA, EJB, el controlador de login y el filtro de sesión.

El mismo script agrega `TokenAcceso`, `CuentaAcceso.correoConfirmado` y `versionSesion`. Las cuentas anteriores conservan acceso (`correoConfirmado=true` por defecto); solo las nuevas altas públicas comienzan pendientes. La creación automática del esquema sigue desactivada. Si no actualizas la base, las consultas JPA de acceso pueden fallar al desplegar.

## Registro y confirmación

Crear cuenta guarda usuario, perfil, acceso pendiente y hash del código en una transacción. Al confirmarse el commit se solicita el correo en segundo plano, fuera de la transacción de base de datos. La pantalla `/confirmar-correo.xhtml` permite ingresar el código, reenviar y cambiar el correo de la solicitud. Una cuenta pendiente no puede iniciar sesión.

## Recuperación

Desde «Olvidé mi contraseña» se abre `/recuperar-clave.xhtml`. Solicita el código para el correo indicado y después pide código, nueva contraseña y confirmación. Las respuestas de solicitud no revelan si una cuenta existe. Solo se procesan cuentas activas: la recuperación no reactiva cuentas deshabilitadas por administración. Recuperar una cuenta pendiente acredita también el correo y permite completar el alta.

La nueva contraseña se almacena con el PBKDF2 existente. Cambiarla incrementa la versión de sesión; el filtro comprueba esa versión en cada petición protegida. Las sesiones anteriores pierden acceso en su siguiente petición, incluso desde otro navegador. El navegador que termina la recuperación también pierde su sesión. No se inicia sesión automáticamente. La contraseña anterior no se envía ni se recupera.

El administrador de ejemplo ya no tiene su contraseña sobrescrita al redesplegar; la clave inicial solo se aplica si no existe su cuenta de acceso.

## Códigos y límites

- Ocho dígitos generados con SecureRandom; duración de diez minutos.
- Se guarda PBKDF2-HMAC-SHA256 (120000 iteraciones) con una sal aleatoria por emisión. El código original solo vive en memoria y en el correo enviado, no en la base ni en logs de la aplicación.
- Se vincula a cuenta, correo de destino, versión de credenciales y propósito. Un código de confirmación no sirve para recuperación, ni el de otra cuenta/correo. Cambiar contraseña o correo invalida los códigos emitidos anteriormente.
- Solo un código vigente por cuenta y propósito; reenviar lo reemplaza.
- Máximo cinco intentos por código, un envío por minuto y cinco envíos por hora y propósito. Los intentos fallidos se conservan al finalizar la transacción; no se hace rollback de ese contador.
- La cuenta se bloquea en la base durante las operaciones y el token se lee bajo bloqueo para impedir usos concurrentes del mismo código. La restricción única de cuenta/propósito evita slots duplicados.
- Límite adicional en memoria de 30 acciones por IP cada diez minutos, compartido por altas y acciones de códigos. No se bloquea el inicio de sesión normal por fallos al recuperar. Este límite se reinicia al reiniciar el servidor; los límites por cuenta se conservan en MySQL.

## Entrega del correo

El observador CDI AFTER_SUCCESS llama un EJB asíncrono. No se envía un código si la transacción que lo crea se revierte. Un fallo SMTP no borra la cuenta pendiente ni confirma una contraseña: queda registrado un aviso genérico y el usuario puede reenviar tras el intervalo correspondiente.

La cola asíncrona está en memoria, no es una cola durable. Un reinicio entre guardar y enviar puede perder ese envío; el reenvío permite recuperarlo. Las respuestas de la solicitud son genéricas y no esperan la conexión SMTP; no se garantiza un tiempo idéntico al milisegundo para cuentas existentes e inexistentes.

## Verificación

Las pruebas de `TokensAccesoTest` usan DAO y eventos aislados y no envían correos. Comprueban expiración, propósito, intentos, reenvíos, hashing, cambio de contraseña y revocación lógica de sesiones. Las de `RegistroEgresadoTest` comprueban que una cuenta nueva quede pendiente y emita la solicitud de confirmación.

La comprobación real requiere MySQL actualizado y Payara con Gmail configurado:

1. Registrar un correo propio y comprobar recepción del código y bloqueo del login antes de confirmarlo.
2. Confirmar, iniciar sesión y probar que el mismo código ya no puede reutilizarse.
3. Solicitar recuperación, cambiar la clave e intentar entrar con la anterior y con la nueva.
4. Mantener otra sesión abierta y verificar que pierde acceso al hacer otra petición después del cambio.
5. Probar código vencido/incorrecto, reenvío y cuentas deshabilitadas. Un código reenviado debe reemplazar al anterior.
6. Comprobar que un nuevo despliegue no restablece la contraseña del administrador existente.

No se han verificado desde este entorno la entrega SMTP, los bloqueos/commits de MySQL ni el ciclo completo de navegador.
