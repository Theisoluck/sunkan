# Arquitectura

## Componentes

| Componente | Función | Puerto interno |
|---|---|---|
| Proxy Nginx | Recibe HTTP y HTTPS, redirige a HTTPS y enruta por ruta | 80, 443 |
| Frontend (React) | Interfaz, servida como archivos estáticos | 80 |
| Backend (Spring Boot) | API REST con seguridad y reglas de acceso | 8080 |
| MySQL 8.4 | Base de datos. En el servidor es un solo contenedor compartido | 3306 |
| Certbot | Emite y renueva certificados para el dominio DuckDNS | n/a |
| Jenkins | Pruebas, build y despliegue por rama | 8080 (host) |

## Rutas públicas

Según el diagrama de la integradora, Sunkan usa el par 1:

| Ruta | Destino |
|---|---|
| `/front-1/` | Frontend de Sunkan |
| `/api-1/` | Backend de Sunkan (`/api-1/auth/login` llega como `/api/auth/login`) |

Los otros pares (`/front-2/`, `/api-2/`, `/front-3/`, `/api-3/`) pertenecen a los demás equipos.

## Redes Docker

Se usa la arquitectura de una red por proyecto, con una red de datos aislada:

- `edge`: proxy, frontend y backend. Es la red por la que el proxy alcanza la aplicación.
- `data`: backend y MySQL. El frontend y el proxy no ven la base de datos.

En el servidor, cada entorno (`sunkan-test`, `sunkan-prod`) tiene su propia red `edge`. El MySQL compartido se conecta a la red `data` declarada en `MYSQL_NETWORK`.

## Puertos

Ningún contenedor de Sunkan publica puertos en el host en el despliegue. En el entorno local, el proxy escucha solo en `127.0.0.1:8088`.

En el grupo de seguridad del EC2, según el material: 22 SSH, 8080 Jenkins, 80 HTTP, 443 HTTPS. El 3306 queda cerrado al exterior (ver [decisiones](decisiones.md)).

## Autenticación

- `POST /api/auth/login` valida credenciales y responde con una cookie `sunkan_sesion` con los atributos `HttpOnly`, `Secure` y `SameSite=Strict`.
- Cada petición valida la firma del JWT y recarga el usuario desde la base. Si el usuario se desactiva o cambia de rol, el efecto es inmediato.
- El token nunca se guarda en `localStorage` ni en `sessionStorage`.

## Roles

| Rol | Alcance |
|---|---|
| SUPER_ADMIN | Todos los tickets, CRUD de áreas y usuarios |
| ADMIN_AREA | Tickets de su área: crear, asignar, cambiar estado, eliminar |
| EMPLEADO | Tickets que creó o que tiene asignados. Cambia el estado de los asignados y comenta |

Un ticket que el usuario no puede ver responde 404, no 403, para no revelar que existe.
