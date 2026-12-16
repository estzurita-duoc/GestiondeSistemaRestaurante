CREATE DATABASE restaurantepicadeyoda CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE restaurantepicadeyoda;

CREATE TABLE tipo_menu (
                           id_tipo      INT          NOT NULL,
                           descripcion  VARCHAR(30)  NOT NULL,
                           CONSTRAINT pk_tipo_menu PRIMARY KEY (id_tipo),
                           CONSTRAINT uq_tipo_menu_descripcion UNIQUE (descripcion)
);

CREATE TABLE menu (
                      id                INT          NOT NULL AUTO_INCREMENT,
                      id_tipo           INT          NOT NULL,
                      descripcion       VARCHAR(80)  NOT NULL,
                      cantidad          INT          NOT NULL,
                      agregado_desayuno BOOLEAN      NULL,
                      para_llevar       BOOLEAN      NULL,
                      agregado_almuerzo BOOLEAN      NULL,
                      CONSTRAINT pk_menu PRIMARY KEY (id),
                      CONSTRAINT fk_menu_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_menu (id_tipo),
                      CONSTRAINT ck_menu_cantidad CHECK (cantidad > 0)
);

INSERT INTO tipo_menu (id_tipo, descripcion) VALUES (1, 'Desayuno');
INSERT INTO tipo_menu (id_tipo, descripcion) VALUES (2, 'Almuerzo');