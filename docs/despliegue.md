# Despliegue en el servidor compartido

Esta guía es para el equipo que despliega. El EC2 ya tiene Docker, Git y Jenkins instalados.

## 1. Base de datos

Ejecutar una sola vez como administrador del MySQL compartido:

```bash
mysql -u root -p < infra/mysql/crear-bases.sql
```

Antes, reemplazar `CAMBIAR_CONTRASENA_TEST` y `CAMBIAR_CONTRASENA_PROD` por contraseñas generadas. No se guardan en el repositorio.

Cada entorno tiene su base y su usuario, sin acceso a la base del otro.

## 2. Credenciales en Jenkins

Crear dos credenciales de tipo "Secret file" con el contenido de un archivo `.env`:

| ID | Contenido mínimo |
|---|---|
| `sunkan-test-env` | `SUNKAN_ENTORNO=test`, `DB_HOST`, `DB_NAME=sunkan_test`, `DB_USER=sunkan_test`, `DB_PASSWORD`, `MYSQL_NETWORK`, `JWT_SECRET`, `COOKIE_SECURE=true`, `SUPER_ADMIN_EMAIL`, `SUPER_ADMIN_PASSWORD` |
| `sunkan-prod-env` | Igual, con `SUNKAN_ENTORNO=prod`, `DB_NAME=sunkan_prod`, `DB_USER=sunkan_prod` y valores propios |

Los valores de `JWT_SECRET` y de las contraseñas deben ser distintos entre test y prod.

## 3. Jobs de Jenkins

Crear un Multibranch Pipeline apuntando al repositorio de Sunkan. Jenkins detecta las ramas `develop`, `test`, `prod` y `main`.

El agente debe tener Docker y permiso de acceso al socket (`docker` sin `sudo`). Las rutas del pipeline asumen que el agente ejecuta sobre el sistema de archivos del host.

## 4. Proxy inverso y HTTPS

El proxy compartido incluye los dos archivos de `infra/gateway/`:

1. En `sunkan-upstreams.conf`, apuntar `sunkan_frontend` a `<entorno>-sunkan-frontend:80` y `sunkan_backend` a `<entorno>-sunkan-backend:8080`.
2. Conectar el proxy a la red `edge` de cada entorno: `docker network connect sunkan-test_edge <contenedor-proxy>`.
3. Incluir `sunkan-locations.conf` dentro del bloque `server` de HTTPS.
4. Redirigir HTTP a HTTPS para el dominio.

Ejemplo del bloque HTTPS, con el dominio de DuckDNS:

```nginx
server {
    listen 443 ssl;
    server_name <dominio>.duckdns.org;
    ssl_certificate     /etc/letsencrypt/live/<dominio>.duckdns.org/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/<dominio>.duckdns.org/privkey.pem;
    include /etc/nginx/sunkan-locations.conf;
}
```

## 5. Certificados con Certbot

Emitir el certificado con el desafío DNS de DuckDNS o con el desafío HTTP sobre el puerto 80 del proxy. Renovar con `certbot renew` en un cron diario.

## 6. Verificación

1. `docker compose -f docker-compose.deploy.yml -p sunkan-test ps` muestra backend y frontend en estado `Up`.
2. `https://<dominio>.duckdns.org/front-1/` carga el login.
3. Abrir la página en incógnito: debe pedir inicio de sesión.
4. `curl -i https://<dominio>.duckdns.org/api-1/auth/me` responde 401.

Estado de esta guía: pendiente de ejecutar en el servidor real.
