CREATE DATABASE IF NOT EXISTS lago_campo_de_sueno CHARACTER SET utf8mb4;
USE lago_campo_de_sueno;

CREATE TABLE IF NOT EXISTS huesped (
    rut      VARCHAR(10) PRIMARY KEY,
    nombre   VARCHAR(80) NOT NULL,
    telefono CHAR(9)     NOT NULL
);

CREATE TABLE IF NOT EXISTS reserva (
    codigo        CHAR(8) PRIMARY KEY,
    tipo          ENUM('CARPA','CABANA','CASA_RODANTE') NOT NULL,
    rut_huesped   VARCHAR(10) NOT NULL,
    fecha_llegada DATE NOT NULL,
    noches        TINYINT NOT NULL,
    personas      TINYINT NOT NULL,
    estado        ENUM('RESERVADA','EN_ESTADIA','FINALIZADA') NOT NULL DEFAULT 'RESERVADA',

    cantidad_carpas TINYINT NULL,  electricidad BOOLEAN NULL,
    dormitorios     TINYINT NULL,  tinaja       BOOLEAN NULL,
    largo_m         TINYINT NULL,  conexion ENUM('BASICA','COMPLETA') NULL,
    CONSTRAINT fk_reserva_huesped FOREIGN KEY (rut_huesped) REFERENCES huesped(rut),
    CONSTRAINT ck_noches   CHECK (noches   BETWEEN 1 AND 30),
    CONSTRAINT ck_personas CHECK (personas BETWEEN 1 AND 10)
);

INSERT IGNORE INTO huesped VALUES ('12345678-5','Camila Rojas Soto','912345678');
INSERT IGNORE INTO huesped VALUES ('11111111-1','Pedro Lagos Vera','987654321');
