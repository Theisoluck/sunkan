# Sunkan

Sistema de tickets por áreas. El director es super administrador, cada área tiene un administrador que gestiona los tickets de su tablero, y los empleados reciben y atienden las tareas asignadas.

Monorepo con backend, frontend, infraestructura y pipeline de Jenkins.

## Stack

- Backend: Spring Boot 3 (Java 21), Spring Security con JWT en cookie HttpOnly, Flyway.
- Frontend: React 18 con Vite y React Router.
- Base de datos: MySQL 8.4.
- Infraestructura: Docker Compose, Nginx como proxy inverso, Certbot para HTTPS, Jenkins para CI/CD.

## Estructura

```
backend/            API REST (Spring Boot)
frontend/           Aplicación React
infra/gateway/      Bloques de Nginx: upstreams y rutas del diagrama (/front-1/, /api-1/)
infra/mysql/        Script para crear las bases de test y prod en el MySQL compartido
docker-compose.yml          Entorno local completo
docker-compose.deploy.yml   Despliegue de test y prod (lo ejecuta Jenkins)
Jenkinsfile         Pipeline de pruebas y despliegue por rama
docs/               Arquitectura, flujo de ramas, registro de pruebas, despliegue y decisiones
```

## Ejecutar en local

Requisitos: Docker Desktop en ejecución.

```bash
cp .env.example .env     # completar los valores
docker compose up -d --build
```

La aplicación queda en `http://127.0.0.1:8088/front-1/`. La API responde bajo `/api-1/`.

El super administrador inicial se crea al arrancar el backend si las variables `SUPER_ADMIN_EMAIL` y `SUPER_ADMIN_PASSWORD` están definidas y aún no existe.

## Pruebas

```bash
docker run --rm -v "$PWD/backend":/app -w /app maven:3.9-eclipse-temurin-21 mvn -B verify
docker run --rm -v "$PWD/frontend":/app -w /app node:22-alpine sh -c "npm ci && npm test && npm run build"
```

Los resultados se registran en [docs/pruebas.md](docs/pruebas.md).

## Documentación

- [Arquitectura y redes](docs/arquitectura.md)
- [Ramas, commits y flujo de trabajo](docs/flujo-git.md)
- [Registro de pruebas](docs/pruebas.md)
- [Despliegue en el servidor](docs/despliegue.md)
- [Decisiones técnicas](docs/decisiones.md)
