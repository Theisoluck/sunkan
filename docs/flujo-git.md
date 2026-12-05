# Flujo de ramas y commits

## Ramas

| Rama | Uso | Despliegue |
|---|---|---|
| `main` | Carga inicial del proyecto. Después solo se integra y se promueve | Ninguno |
| `develop` | Desarrollo diario. Pruebas unitarias | Ninguno |
| `test` | Pruebas de integración | Entorno de pruebas |
| `prod` | Versión oficial | Entorno de producción |

Flujo: `main` → `develop` → PR → `test` → PR → `prod`.

Las ramas de trabajo siguen el formato `tipo/descripcion-corta`, por ejemplo `feat/tickets-comentarios` o `fix/validacion-login`.

## Commits

Formato Conventional Commits: `tipo(ámbito): descripción en imperativo`.

Tipos usados: `feat`, `fix`, `refactor`, `docs`, `test`, `chore`, `build`, `ci`, `security`.

Ejemplos:

- `feat(backend): agregar asignación de tickets por área`
- `security(auth): mover el JWT a cookie HttpOnly`
- `ci(jenkins): desplegar test y prod desde ramas separadas`

## Pipeline por rama

| Rama | Acciones |
|---|---|
| `develop` | Pruebas del backend y del frontend |
| `test` | Pruebas, después despliegue en el entorno de pruebas con su base `sunkan_test` |
| `prod` | Pruebas, después despliegue oficial con su base `sunkan_prod` |
| `main` | Pruebas, sin despliegue |

Cada entorno usa sus propias credenciales de Jenkins: `sunkan-test-env` y `sunkan-prod-env`.
