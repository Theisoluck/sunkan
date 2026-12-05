-- Ejecutar una sola vez como administrador del MySQL compartido del servidor.
-- Reemplazar CAMBIAR_CONTRASENA_* por contraseñas generadas; no guardarlas en el repositorio.
-- Cada entorno tiene su base y su usuario, con privilegios solo sobre su base.
CREATE DATABASE IF NOT EXISTS sunkan_test CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS sunkan_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'sunkan_test'@'%' IDENTIFIED BY 'CAMBIAR_CONTRASENA_TEST';
CREATE USER IF NOT EXISTS 'sunkan_prod'@'%' IDENTIFIED BY 'CAMBIAR_CONTRASENA_PROD';

-- Flyway necesita crear y modificar tablas para aplicar las migraciones.
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, DROP, INDEX, REFERENCES ON sunkan_test.* TO 'sunkan_test'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, DROP, INDEX, REFERENCES ON sunkan_prod.* TO 'sunkan_prod'@'%';

FLUSH PRIVILEGES;
