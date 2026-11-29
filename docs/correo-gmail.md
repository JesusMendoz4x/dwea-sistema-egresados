# Correo Gmail desde un archivo local

El correo y la clave se configuran en **un archivo fuera del repositorio**:

```text
~/.config/sistema-residentes/correo.properties
```

En la máquina actual es `/home/jesusmn/.config/sistema-residentes/correo.properties` y ya está creado. Edita solo estos valores en ese archivo:

```properties
correo.usuario=tu-cuenta@gmail.com
correo.clave=TU_CLAVE_DE_APLICACION
```

Sustituye el correo y la clave por los tuyos. Puedes pegar la clave de aplicación de Google con sus espacios de agrupación: Java los elimina al leerla. No utilices la contraseña normal de tu cuenta.

El host, puerto y seguridad ya están definidos en Java: `smtp.gmail.com`, puerto `587`, STARTTLS obligatorio y comprobación de identidad del servidor. No necesitas crear el recurso JavaMail en Payara ni ejecutar el script de configuración para usar este archivo.

## Editarlo en tu máquina

Desde cualquier terminal:

```bash
nano ~/.config/sistema-residentes/correo.properties
```

Guarda el archivo. Después de desplegar los cambios Java con **Clean and Build → Run**, el servicio vuelve a leer este archivo en cada envío; modificar solo sus valores no requiere compilar otra vez.

No pegues el contenido con credenciales en el chat ni lo copies dentro del repositorio. La copia privada tiene permisos de lectura/escritura solo para su propietario. `.gitignore` no necesita cambios porque este archivo está fuera del proyecto.

## En otra máquina

La plantilla compartible `config/correo.properties.example` está vacía. Cada persona que vaya a enviar correos desde su Payara prepara su copia local:

```bash
mkdir -p ~/.config/sistema-residentes
cp -n config/correo.properties.example ~/.config/sistema-residentes/correo.properties
chmod 600 ~/.config/sistema-residentes/correo.properties
```

Después completa los valores en la copia local. La ruta se calcula a partir del usuario que ejecuta Payara. Si Payara corre con otro usuario o necesita otra ubicación, configura en sus opciones JVM:

```text
-Dsistema.correo.config=/ruta/privada/correo.properties
```

No se coloca la clave en esa opción, solo la ruta.

## Compatibilidad con la configuración anterior

Si no existe el archivo local, el servicio intenta usar `mail/Egresados`, el recurso JNDI de Payara. Si existe un archivo incompleto o inválido, informa del error en lugar de usar silenciosamente otras credenciales. La ausencia de configuración no impide desplegar: se busca al enviar.

El script `scripts/configurar-correo-gmail.sh` sigue disponible como alternativa para quienes prefieran el recurso de Payara y su alias cifrado. No es necesario ejecutarlo al usar el archivo local.

## Estado de la integración

`logneg/MCorreo.java` y `ConfiguracionCorreo.java` preparan el envío. El registro, la confirmación y la recuperación ya usan este servicio. Los códigos se envían en segundo plano después del commit. Falta comprobar la entrega real con Gmail y Payara; las pruebas aisladas no envían correos.

Las pruebas preparan mensajes y cargan configuraciones ficticias sin conectarse a SMTP.
