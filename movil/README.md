# Portal móvil de egresados

Primera versión para Android del portal del Instituto Tecnológico de Oaxaca. Flutter aporta la navegación móvil y muestra las vistas JSF de Payara en una sola WebView. Así comparte la sesión del portal y las operaciones que ya existen en el backend Java EE.

La barra inferior lleva a Vacantes, Noticias, Empresas, Mensajes, Avisos y Perfil. El chat compacto se abre desde las acciones del portal. Para ingresar, usa una cuenta de egresado.

## Arrancar en un emulador Android

1. Despliega el proyecto principal `sistema-residentes` en Payara y verifica que el portal web abra.
2. Inicia un emulador en Android Studio.
3. Desde el repositorio ejecuta:

   ```bash
   cd movil
   flutter pub get
   flutter run
   ```

En depuración, la dirección predeterminada es `http://10.0.2.2:8080/sistema-residentes-war/`. En el emulador Android, `10.0.2.2` apunta a la computadora donde corre Payara. Si el servidor usa otra dirección o puerto, pásalo al ejecutar Flutter:

```bash
flutter run --dart-define=PORTAL_URL=http://192.168.1.20:8080/sistema-residentes-war/
```

La segunda dirección es un ejemplo para un dispositivo físico conectado a la misma red. Sustituye la IP por la del equipo que ejecuta Payara. La aplicación permite HTTP únicamente en depuración. Para una compilación de distribución, configura la URL HTTPS del portal con `--dart-define=PORTAL_URL=...`.

## Alcance inicial

La aplicación requiere conexión con Payara. Esta primera etapa reutiliza las vistas web y sus avisos. Las pantallas nativas en Dart, la API REST y las notificaciones del sistema operativo podrán añadirse por módulo.
