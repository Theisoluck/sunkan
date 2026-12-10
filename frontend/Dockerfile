# Etapa 1: instala dependencias y compila el frontend con Vite.
FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
# Rutas que se fijan al compilar: dónde vive la app (/front-1/) y dónde está la API (/api-1).
ARG VITE_BASE_PATH=/
ARG VITE_API_BASE=/api
ENV VITE_BASE_PATH=$VITE_BASE_PATH VITE_API_BASE=$VITE_API_BASE
RUN npm run build

# Etapa 2: imagen final con Nginx sirviendo solo los archivos compilados, sin Node ni código fuente.
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
