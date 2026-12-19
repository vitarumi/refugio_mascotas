CREATE TABLE MASCOTA (
    id_mascota NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo     VARCHAR2(50) NOT NULL,
    nombre     VARCHAR2(100) NOT NULL,
    tipo       VARCHAR2(20) NOT NULL,
    peso_kl    NUMBER(5, 2)
);

-- Datos iniciales de prueba
INSERT INTO MASCOTA (codigo, nombre, tipo, peso_kl) VALUES ('0001', 'Dante', 'Gato', 4.50);
INSERT INTO MASCOTA (codigo, nombre, tipo, peso_kl) VALUES ('0002', 'Estrella', 'Perro', 12.00);

COMMIT;