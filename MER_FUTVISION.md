# Modelo Entidad-Relación Normalizado (3FN) — Sistema Futvision

## 1. Diagrama Entidad-Relación (Notación Crow's Foot)

```text
+-----------------------------------+          +---------------------------------------------+
|         CLIENTE_FUTVISION         |          |               VENTA_FUTVISION               |
+-----------------------------------+          +---------------------------------------------+
| PK | RUT           | VARCHAR2(15) | 1      N | PK | ID_VENTA        | NUMBER (IDENTITY)    |
|    | NOMBRE        | VARCHAR2(100)|----||---<| UK | CODIGO_ARTICULO | VARCHAR2(20)         |
|    | CORREO        | VARCHAR2(120)|          |    | NOMBRE_ARTICULO | VARCHAR2(100)        |
|    | TELEFONO      | VARCHAR2(20) |          |    | MARCA           | VARCHAR2(60)         |
+-----------------------------------+          |    | TIPO_ARTICULO   | VARCHAR2(20)         |
                                               |    | PRECIO_UNITARIO | NUMBER(10,2)         |
                                               |    | CANTIDAD        | NUMBER(5)            |
                                               |    | FECHA_VENTA     | DATE                 |
                                               |    | ESTADO          | VARCHAR2(20)         |
                                               |    | TALLA           | NUMBER(4,1)          |
                                               |    | TIPO_SUELA      | VARCHAR2(10)         |
                                               |    | NUMERO_BALON    | NUMBER(2)            |
                                               |    | MATERIAL        | VARCHAR2(50)         |
                                               | FK | RUT_CLIENTE     | VARCHAR2(15)         |
                                               +---------------------------------------------+