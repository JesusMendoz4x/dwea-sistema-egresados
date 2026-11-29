#!/usr/bin/env bash
set -euo pipefail

# Se ejecuta localmente por la persona que administra Payara. No contiene secretos.
asadmin_bin="${PAYARA_ASADMIN:-asadmin}"
admin_host="${PAYARA_ADMIN_HOST:-localhost}"
admin_port="${PAYARA_ADMIN_PORT:-4848}"
mail_alias="correo-egresados"
mail_jndi="mail/Egresados"

if ! command -v "$asadmin_bin" >/dev/null 2>&1; then
    printf '%s\n' 'No se encontró asadmin. Define PAYARA_ASADMIN con la ruta al ejecutable de Payara.' >&2
    exit 1
fi
asadmin_cmd=("$asadmin_bin" --host "$admin_host" --port "$admin_port")

# Consultar primero evita pedir claves si Payara está detenido o no es accesible.
resources_list="$("${asadmin_cmd[@]}" list-javamail-resources)"
if printf '%s\n' "$resources_list" | grep -Eq '^[[:space:]]*mail/Egresados[[:space:]]*$'; then
    printf '%s\n' 'Ya existe mail/Egresados. Revisa o edita su Gmail en Resources → JavaMail Sessions de Payara.'
    printf '%s\n' 'Para cambiar solo la clave, ejecuta asadmin update-password-alias correo-egresados en este servidor.'
    exit 0
fi

read -r -p 'Gmail que enviará los correos (ej. cuenta@gmail.com): ' gmail_address
if [[ ! "$gmail_address" =~ ^[A-Za-z0-9._%+-]+@gmail\.com$ ]]; then
    printf '%s\n' 'Escribe una dirección Gmail completa, sin espacios.' >&2
    exit 1
fi
printf '%s\n' 'Cuando Payara pida la clave del alias, introduce tu contraseña de aplicación de Google sin espacios.'
printf '%s\n' 'La clave no se mostrará ni se escribirá en archivos del proyecto.'
alias_list="$("${asadmin_cmd[@]}" list-password-aliases)"
if printf '%s\n' "$alias_list" | grep -Eq '^[[:space:]]*correo-egresados[[:space:]]*$'; then
    "${asadmin_cmd[@]}" update-password-alias "$mail_alias"
else
    "${asadmin_cmd[@]}" create-password-alias "$mail_alias"
fi

"${asadmin_cmd[@]}" create-javamail-resource \
    --mailhost smtp.gmail.com \
    --mailuser "$gmail_address" \
    --fromaddress "$gmail_address" \
    --transprotocol smtp \
    --auth true \
    --password '${ALIAS=correo-egresados}' \
    --debug false \
    --property 'mail.smtp.port=587:mail.smtp.auth=true:mail.smtp.starttls.enable=true:mail.smtp.starttls.required=true:mail.smtp.ssl.checkserveridentity=true:mail.smtp.connectiontimeout=10000:mail.smtp.timeout=10000:mail.smtp.writetimeout=10000' \
    "$mail_jndi"

printf '%s\n' 'Recurso mail/Egresados creado. Reinicia Payara y despliega el proyecto.'
printf '%s\n' 'La configuración se ha guardado; este script no envía correos ni verifica el acceso a Gmail.'
