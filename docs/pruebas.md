# Registro de pruebas

Cada fila se completa al ejecutar la prueba. Estado: Hecho, Pendiente o Bloqueado.

## Pruebas automatizadas

| Fecha | Componente | Comando | Resultado | Observación |
|---|---|---|---|---|
| 2026-12-05 | Frontend | `npm test` | Hecho: 9 de 9 pruebas pasan | Pruebas de reglas de permisos (`permisos.test.js`) |
| 2026-12-05 | Frontend | `npm run build` | Hecho: build correcto | Vite 5.4 |
| Pendiente | Backend | `mvn -B verify` | Pendiente | Compila en Docker. Bloqueado hasta que Docker Desktop esté activo |

## Pruebas de seguridad y acceso (backend)

Estas pruebas están en `backend/src/test/java/com/sunkan/SeguridadYAccesoTest.java`.

| Caso | Esperado |
|---|---|
| Login correcto | 200 y cookie `HttpOnly`, `SameSite=Strict` |
| Credenciales incorrectas | 401 con mensaje genérico |
| Endpoint privado sin sesión | 401 |
| Correo mal formado | 400 con error por campo |
| Empleado lista usuarios | 403 |
| Admin de área ve ticket de otra área | 404 |
| Admin de área crea ticket en otra área | 403 |
| Empleado asigna o cambia campos que no son estado | 403 |
| Empleado cambia estado de ticket asignado | 200 |
| Super administrador lista usuarios sin contraseña | 200, sin campo `password` |
| Ticket inexistente | 404 sin trazas ni detalles internos |

## Pruebas manuales pendientes

| Prueba | Estado |
|---|---|
| Flujo completo en local: login, crear ticket, asignar, cambiar estado, comentar | Pendiente |
| Vista en móvil (320 px y 390 px) | Pendiente |
| Acceso desde incógnito: debe pedir inicio de sesión | Pendiente |
| Despliegue en test y acceso por HTTPS | Pendiente (lo realiza el equipo que despliega) |
| Renovación de certificado con Certbot | Pendiente |
