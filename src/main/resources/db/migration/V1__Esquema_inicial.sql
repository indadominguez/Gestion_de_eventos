-- Migración V1: Esquema inicial de Gestión de Eventos
-- Diseñada a partir del modelo JPA en src/main/java/daw2a/gestioneventos/dominio

-- Secuencias compatibles con GenerationType.SEQUENCE de las entidades
-- Nombres por defecto de Hibernate cuando no se especifica @SequenceGenerator
CREATE SEQUENCE IF NOT EXISTS hibernate_sequence START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS evento_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS organizador_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS sequence_participante START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS usuario_seq START WITH 1 INCREMENT BY 50;

-- Tabla: organizador
CREATE TABLE organizador (
    id BIGINT NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_organizador_nombre UNIQUE (nombre)
);

-- Tabla: evento
CREATE TABLE evento (
    id BIGINT NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    organizador_id BIGINT,
    tipo VARCHAR(255) NOT NULL,
    fecha_inicio TIMESTAMP,
    fecha_fin TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_evento_nombre UNIQUE (nombre),
    CONSTRAINT fk_evento_organizador FOREIGN KEY (organizador_id) REFERENCES organizador(id)
);

-- Tabla: participante
CREATE TABLE participante (
    id BIGINT NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    usuario VARCHAR(255) NOT NULL,
    contrasenia VARCHAR(255) NOT NULL,
    evento_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_participante_usuario UNIQUE (usuario),
    CONSTRAINT fk_participante_evento FOREIGN KEY (evento_id) REFERENCES evento(id)
);

-- Tabla: usuarios (seguridad)
CREATE TABLE usuarios (
    id BIGINT NOT NULL,
    username VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_username UNIQUE (username),
    CONSTRAINT uk_usuarios_email UNIQUE (email)
);
