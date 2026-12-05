# Decisiones técnicas

## Vigentes

**Monorepo por aplicación.** Un solo repositorio con `backend/`, `frontend/` e infraestructura. Así el pipeline y la infraestructura viven con el código que despliegan.

**Sesión en cookie HttpOnly, no en localStorage.** El JWT viaja en `sunkan_sesion` con `HttpOnly`, `Secure` y `SameSite=Strict`. El JavaScript no puede leer el token. Sin CSRF, porque el navegador no envía la cookie desde otro sitio y la API solo acepta JSON.

**Usuario recargado en cada petición.** Un usuario desactivado o con rol cambiado pierde acceso de inmediato, sin esperar a que expire el token.

**Bajas lógicas.** Áreas y usuarios se desactivan, no se borran, para conservar tickets y comentarios.

**404 para tickets no visibles.** Evita revelar que un ticket existe a un usuario sin acceso.

**Credenciales por variables de entorno.** El super administrador inicial se crea desde `SUPER_ADMIN_EMAIL` y `SUPER_ADMIN_PASSWORD`. No hay contraseñas en el código.

**Flyway para el esquema.** Las migraciones son reproducibles en local, test y prod. Hibernate solo valida, no crea tablas (`ddl-auto: none`).

**Una base por entorno.** `sunkan_test` y `sunkan_prod`, cada una con su usuario. Ambos usuarios necesitan privilegios de DDL porque Flyway aplica migraciones. Por eso el usuario de prod no es de solo lectura.

**MySQL compartido en el servidor.** Según el material, un solo contenedor MySQL sirve a todos los equipos. Sunkan no levanta su propio MySQL en test ni prod; el de `docker-compose.yml` es solo para local.

**Puerto 3306 cerrado al exterior.** El material lo lista como accesible, pero abrir MySQL a internet expone la base de datos. Se accede solo por la red `data`.

**`allowPublicKeyRetrieval=true` en la cadena JDBC.** Permite autenticar con MySQL 8 sin TLS dentro de la red privada de Docker. Si se habilita TLS en MySQL, debe quitarse.

**Empleados crean tickets en su área.** El material dice "los empleados asignan tareas", pero no define si pueden asignar a otros. Se implementó que solo el administrador de área asigna, y el empleado crea solicitudes y atiende lo que le asignan.

**Bloqueo por intentos fallidos.** Tras 5 fallos en 15 minutos, la combinación de correo e IP del cliente queda bloqueada 15 minutos y el login responde 429. La clave incluye la IP para que nadie pueda bloquear la cuenta de otra persona desde su propia conexión. Aplica igual a correos existentes e inexistentes.

La IP se toma del último valor de `X-Forwarded-For`, que agrega el proxy Nginx. Los valores anteriores los puede inventar el cliente. Esto es válido porque el backend no publica puertos y solo se llega a él por el proxy.

El contador vive en memoria del backend, sin dependencias nuevas, y tiene un tope de 10 000 entradas. Al superarlo se descartan primero las entradas vencidas y luego las más antiguas no bloqueadas. Se reinicia si el contenedor se reinicia. Limitación conocida: un ataque distribuido desde muchas IP no se frena con este control. Para eso puede sumarse un límite por IP en el proxy (`limit_req`), si el equipo que administra el servidor lo decide.

**Comparación de contraseña en tiempo constante.** Si el correo no existe, el login compara contra un hash de referencia. Así el tiempo de respuesta no revela qué cuentas existen.

**Sin usuario en memoria de Spring.** Se excluye `UserDetailsServiceAutoConfiguration`, que creaba un usuario por defecto y escribía su contraseña en los logs.

## Pendientes

- Cabeceras de seguridad adicionales (Content-Security-Policy) en el frontend.
- Escaneo de dependencias y revisión de seguridad del código antes de entregar.
- Flyway avisa que MySQL 8.4 es más nuevo que su versión. Funciona, pero conviene actualizar Spring Boot (y con él Flyway) en una iteración futura.
- Las pruebas automatizadas del backend usan H2 en modo MySQL. Contra MySQL real se verificó el flujo completo en el entorno local (ver [pruebas](pruebas.md)).
