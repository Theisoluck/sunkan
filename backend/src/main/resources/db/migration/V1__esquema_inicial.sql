CREATE TABLE area (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_area_nombre UNIQUE (nombre)
);

CREATE TABLE usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(160) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    area_id BIGINT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_usuario_correo UNIQUE (correo),
    CONSTRAINT fk_usuario_area FOREIGN KEY (area_id) REFERENCES area (id)
);

CREATE TABLE ticket (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    descripcion VARCHAR(2000),
    estado VARCHAR(20) NOT NULL,
    prioridad VARCHAR(20) NOT NULL,
    area_id BIGINT NOT NULL,
    creador_id BIGINT NOT NULL,
    asignado_id BIGINT NULL,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ticket_area FOREIGN KEY (area_id) REFERENCES area (id),
    CONSTRAINT fk_ticket_creador FOREIGN KEY (creador_id) REFERENCES usuario (id),
    CONSTRAINT fk_ticket_asignado FOREIGN KEY (asignado_id) REFERENCES usuario (id)
);

CREATE INDEX idx_ticket_area ON ticket (area_id);
CREATE INDEX idx_ticket_creador ON ticket (creador_id);
CREATE INDEX idx_ticket_asignado ON ticket (asignado_id);

CREATE TABLE comentario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    autor_id BIGINT NOT NULL,
    texto VARCHAR(1000) NOT NULL,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comentario_ticket FOREIGN KEY (ticket_id) REFERENCES ticket (id) ON DELETE CASCADE,
    CONSTRAINT fk_comentario_autor FOREIGN KEY (autor_id) REFERENCES usuario (id)
);

CREATE INDEX idx_comentario_ticket ON comentario (ticket_id);
