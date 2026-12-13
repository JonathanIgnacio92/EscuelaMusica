DROP DATABASE IF EXISTS Escuela_musica;
CREATE DATABASE Escuela_musica CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE Escuela_musica;

CREATE TABLE tipo_curso (
                            id_tipo     INT         NOT NULL,
                            descripcion VARCHAR(30) NOT NULL,
                            CONSTRAINT pk_tipo_curso PRIMARY KEY (id_tipo),
                            CONSTRAINT uq_tipo_curso_descripcion UNIQUE (descripcion)
);

CREATE TABLE curso (
                       id                   INT          NOT NULL AUTO_INCREMENT,
                       id_tipo              INT          NOT NULL,
                       rut                  VARCHAR(15)  NOT NULL,
                       nombre_alumno        VARCHAR(80)  NOT NULL,
                       profesor             VARCHAR(80)  NOT NULL,
                       jornada              VARCHAR(40)  NOT NULL,
                       nivel_teoria         VARCHAR(30)  NOT NULL,
                       contrato_anual       BOOLEAN      NOT NULL DEFAULT FALSE,
                       tipo_guitarra        VARCHAR(30)  NULL,
                       guitarra_zurdo       BOOLEAN      NULL,
                       tipo_piano           VARCHAR(30)  NULL,
                       modalidad_compartida BOOLEAN      NULL,
                       tipo_bateria         VARCHAR(30)  NULL,
                       uso_baquetas_propias BOOLEAN      NULL,
                       CONSTRAINT pk_curso PRIMARY KEY (id),
                       CONSTRAINT uq_curso_rut UNIQUE (rut),
                       CONSTRAINT fk_curso_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_curso (id_tipo)
);

INSERT INTO tipo_curso (id_tipo, descripcion) VALUES (1, 'Guitarra');
INSERT INTO tipo_curso (id_tipo, descripcion) VALUES (2, 'Piano');
INSERT INTO tipo_curso (id_tipo, descripcion) VALUES (3, 'Batería');