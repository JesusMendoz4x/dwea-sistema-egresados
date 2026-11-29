# Configuración del correo Gmail

La plantilla vacía compartida está dentro del módulo EJB:

```text
sistema-residentes-ejb/src/conf/correo.properties.example
```

Copia esa plantilla con el nombre `correo.properties` en la misma carpeta (ese archivo local está ignorado por Git) y completa sus valores:

```properties
correo.usuario=
correo.clave=
```

Cada compañero crea su copia local a partir de la plantilla y añade el Gmail remitente y su contraseña de aplicación de Google, **sin comillas**. Después ejecuta **Clean and Build → Run**. NetBeans empaqueta el archivo local como `META-INF/correo.properties` en el EJB, por lo que funciona en Linux y Windows sin buscar carpetas externas. Cambiar este archivo requiere volver a construir y desplegar.

Git comparte solo `correo.properties.example`, que permanece vacío, e ignora `correo.properties`. No hagas commit de la copia local rellenada ni compartas el EAR/JAR construido con credenciales reales.

La clave es la contraseña de aplicación de Google, no la contraseña normal de Gmail. El código acepta los espacios de agrupación de esa clave. Host, puerto y TLS ya están definidos: `smtp.gmail.com:587`, STARTTLS obligatorio y comprobación de identidad del servidor. No es necesario configurar JavaMail en Payara cuando este archivo está completo.

## Compatibilidad con la configuración anterior

Si no creas `correo.properties` a partir de la plantilla, Java conserva como alternativa `~/.config/sistema-residentes/correo.properties` del usuario que ejecuta Payara. Tu configuración privada existente no se borra ni se copia al repositorio. Si tampoco existe, intenta usar el recurso `mail/Egresados` de Payara.

La propiedad JVM `-Dsistema.correo.config=/ruta/privada/correo.properties` permite elegir expresamente un archivo externo y tiene prioridad sobre el archivo del EJB. Si se rellena solo uno de los dos valores del archivo del EJB, se informa de configuración incompleta en vez de usar otras credenciales silenciosamente.

El registro y la recuperación envían los códigos en segundo plano después de guardar la operación. Una lectura correcta de las propiedades no garantiza autenticación SMTP ni entrega real: esa comprobación se realiza al solicitar el código desde la aplicación. Si falla el envío, la cuenta queda pendiente y puede solicitarse un reenvío después de un minuto.
