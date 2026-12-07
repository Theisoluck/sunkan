-- Bases de datos de los 3 proyectos en el MySQL compartido: una de test y una de prod por proyecto.
-- Cada base tiene su propio usuario y ese usuario solo tiene permisos sobre su base.
-- Ejecutar una sola vez como root, reemplazando cada CAMBIAR_* por una contrasena generada:
--   docker exec -i mysql mysql -uroot -p < crear-bases.sql
-- Las contrasenas reales no se guardan en el repositorio: van en las credenciales de Jenkins.

-- Proyecto 1: Sunkan
CREATE DATABASE IF NOT EXISTS sunkan_test CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS sunkan_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER IF NOT EXISTS 'sunkan_test'@'%' IDENTIFIED BY 'CAMBIAR_SUNKAN_TEST';
CREATE USER IF NOT EXISTS 'sunkan_prod'@'%' IDENTIFIED BY 'CAMBIAR_SUNKAN_PROD';
GRANT ALL PRIVILEGES ON sunkan_test.* TO 'sunkan_test'@'%';
GRANT ALL PRIVILEGES ON sunkan_prod.* TO 'sunkan_prod'@'%';

-- Proyecto 2: MediLink MX
CREATE DATABASE IF NOT EXISTS medilink_test CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS medilink_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER IF NOT EXISTS 'medilink_test'@'%' IDENTIFIED BY 'CAMBIAR_MEDILINK_TEST';
CREATE USER IF NOT EXISTS 'medilink_prod'@'%' IDENTIFIED BY 'CAMBIAR_MEDILINK_PROD';
GRANT ALL PRIVILEGES ON medilink_test.* TO 'medilink_test'@'%';
GRANT ALL PRIVILEGES ON medilink_prod.* TO 'medilink_prod'@'%';

-- Proyecto 3: El Hornito
CREATE DATABASE IF NOT EXISTS elhornito_test CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS elhornito_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER IF NOT EXISTS 'elhornito_test'@'%' IDENTIFIED BY 'CAMBIAR_ELHORNITO_TEST';
CREATE USER IF NOT EXISTS 'elhornito_prod'@'%' IDENTIFIED BY 'CAMBIAR_ELHORNITO_PROD';
GRANT ALL PRIVILEGES ON elhornito_test.* TO 'elhornito_test'@'%';
GRANT ALL PRIVILEGES ON elhornito_prod.* TO 'elhornito_prod'@'%';

FLUSH PRIVILEGES;
