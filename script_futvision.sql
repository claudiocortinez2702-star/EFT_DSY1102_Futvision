-- ============================================================================
-- SCRIPT DE BASE DE DATOS ORACLE - SISTEMA FUTVISION (EFT DSY1102)
-- ============================================================================

-- 1. Creación de tabla padre: CLIENTE
CREATE TABLE CLIENTE (
                         RUT_CLIENTE     VARCHAR2(15)  PRIMARY KEY,
                         NOMBRE_COMPLETO VARCHAR2(100) NOT NULL,
                         TELEFONO        VARCHAR2(20),
                         CORREO          VARCHAR2(100)
);

-- 2. Creación de tabla hija: VENTA_ARTICULO (soporta ZapatillaFutbol y BalonFutbol)
CREATE TABLE VENTA_ARTICULO (
                                ID_VENTA        NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                FECHA_VENTA     DATE          DEFAULT SYSDATE NOT NULL,
                                RUT_CLIENTE     VARCHAR2(15)  NOT NULL,
                                TIPO_ARTICULO   VARCHAR2(20)  NOT NULL CHECK (TIPO_ARTICULO IN ('ZAPATILLA', 'BALON')),
                                CODIGO_ARTICULO VARCHAR2(20)  NOT NULL,
                                NOMBRE_ARTICULO VARCHAR2(100) NOT NULL,
                                MARCA           VARCHAR2(50)  NOT NULL,
                                PRECIO_NETO     NUMBER(10)    NOT NULL CHECK (PRECIO_NETO > 0),
                                CANTIDAD        NUMBER(5)     NOT NULL CHECK (CANTIDAD > 0),
                                ESTADO          VARCHAR2(15)  DEFAULT 'ACTIVA' NOT NULL CHECK (ESTADO IN ('ACTIVA', 'ANULADA')),
    -- Atributos específicos de ZapatillaFutbol
                                TALLA           NUMBER(4,1),
                                TIPO_SUELA      VARCHAR2(20),
    -- Atributos específicos de BalonFutbol
                                NUMERO_BALON    NUMBER(2),
                                MATERIAL        VARCHAR2(50),
                                CONSTRAINT FK_VENTA_CLIENTE FOREIGN KEY (RUT_CLIENTE) REFERENCES CLIENTE(RUT_CLIENTE)
);

-- 3. Inserción de clientes iniciales del sistema
INSERT INTO CLIENTE (RUT_CLIENTE, NOMBRE_COMPLETO, TELEFONO, CORREO)
VALUES ('19.876.543-K', 'Camila Rojas', '+56987654321', 'camila.rojas@email.cl');

INSERT INTO CLIENTE (RUT_CLIENTE, NOMBRE_COMPLETO, TELEFONO, CORREO)
VALUES ('18.234.567-8', 'Matías González', '+56912345678', 'matias.gonzalez@email.cl');

INSERT INTO CLIENTE (RUT_CLIENTE, NOMBRE_COMPLETO, TELEFONO, CORREO)
VALUES ('20.456.789-1', 'Valentina Soto', '+56955443322', 'valentina.soto@email.cl');

COMMIT;

-- ============================================================================
-- 4. CONSULTAS DE VERIFICACIÓN (SELECT simples por tabla)
-- ============================================================================
SELECT * FROM CLIENTE;

SELECT * FROM VENTA_ARTICULO ORDER BY ID_VENTA;