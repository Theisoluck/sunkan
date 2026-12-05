# Registro de pruebas

Cada fila se completa al ejecutar la prueba. Estado: Hecho, Pendiente o Bloqueado.

## Pruebas automatizadas

| Fecha | Componente | Comando | Resultado | Observación |
|---|---|---|---|---|
| 2026-12-05 | Backend | `mvn -B verify` | Hecho: 14 de 14 pruebas pasan | Maven 3.9 con Java 21 en Docker. Base H2 en modo MySQL |
| 2026-12-05 | Frontend | `npm test` | Hecho: 9 de 9 pruebas pasan | Reglas de permisos (`permisos.test.js`) |
| 2026-12-05 | Frontend | `npm run build` | Hecho: build correcto | Vite 5.4 |

## Pruebas de seguridad y acceso (backend)

Estas pruebas están en `backend/src/test/java/com/sunkan/SeguridadYAccesoTest.java`.

| Caso | Esperado | Estado |
|---|---|---|
| Login correcto | 200 y cookie `HttpOnly`, `SameSite=Strict` | Hecho |
| Credenciales incorrectas | 401 con mensaje genérico | Hecho |
| Cinco intentos fallidos seguidos | El sexto intento responde 429, aunque la contraseña sea correcta | Hecho |
| Misma cuenta desde otra IP tras el bloqueo | 200: el bloqueo no afecta a otras conexiones | Hecho |
| Registro de intentos con más de 10 000 claves | Nunca supera el tope y conserva los bloqueos activos | Hecho (`ControlIntentosLoginTest`) |
| IP del cliente con `X-Forwarded-For` | Usa el último valor, el que agrega el proxy | Hecho (`ControlIntentosLoginTest`) |
| Endpoint privado sin sesión | 401 | Hecho |
| Correo mal formado | 400 con error por campo | Hecho |
| Empleado lista usuarios | 403 | Hecho |
| Admin de área ve ticket de otra área | 404 | Hecho |
| Admin de área crea ticket en otra área | 403 | Hecho |
| Empleado asigna o cambia campos que no son estado | 403 | Hecho |
| Empleado cambia estado de ticket asignado | 200 | Hecho |
| Super administrador lista usuarios sin contraseña | 200, sin campo `password` | Hecho |
| Ticket inexistente | 404 sin trazas ni detalles internos | Hecho |

## Pruebas de integración en entorno local (Docker Compose)

Fecha: 2026-12-05. Stack completo: MySQL 8.4, backend, frontend y proxy Nginx en `127.0.0.1:8088`. Todas las peticiones pasan por las rutas del diagrama (`/front-1/` y `/api-1/`).

| Prueba | Resultado |
|---|---|
| Flyway aplica la migración inicial en MySQL 8.4 | Hecho |
| Se crea el super administrador desde variables de entorno | Hecho |
| Frontend en `/front-1/` y rutas internas (`/front-1/tickets/1`) | Hecho: 200 |
| API privada sin sesión | Hecho: 401 |
| Flujo por API: login, área, usuarios, ticket, asignación, estado, comentario, logout | Hecho: 22 de 22 verificaciones |
| Permisos por API: admin de área no lista usuarios, empleado no cambia prioridad | Hecho: 403 |
| Interfaz sin sesión redirige al login | Hecho |
| Interfaz como admin de área: crear ticket y asignarlo | Hecho |
| Interfaz como empleado: solo ve estado y comentarios, cambia estado y comenta | Hecho |
| Interfaz como super administrador: menú de áreas y usuarios | Hecho |
| Vista móvil a 390 px sin desbordamiento horizontal (tickets, detalle, áreas, usuarios) | Hecho, después de corregir la tabla |
| Errores de consola del navegador | Solo el 401 esperado de `/auth/me` antes de iniciar sesión |
| Bloqueo por intentos a través del proxy | Hecho: cinco 401, el sexto 429, otra cuenta desde la misma IP entra con 200 |

## Pruebas pendientes

| Prueba | Estado |
|---|---|
| Despliegue en test y prod desde Jenkins | Pendiente (lo realiza el equipo que despliega) |
| Acceso por HTTPS con el dominio de DuckDNS | Pendiente |
| Renovación de certificado con Certbot | Pendiente |
