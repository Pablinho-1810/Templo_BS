# Templo Analytics

Base de datos relacional y API REST para analizar la **estacionalidad de las ventas** y la **canasta de compra** de la sede nueva de *El Templo Tés e Infusiones SAS*.

> Proyecto final de **Bases de Datos** · Ingeniería de Sistemas · Universidad Distrital Francisco José de Caldas
> Docente: René Alejandro Lobo Quintero

| | |
|---|---|
| **Integrante** | Juan Pablo Gonzalez Castillo |
| **Código** | 20241020089 |
| **Motor de base de datos** | PostgreSQL 16 |
| **Backend** | Java 17 · Spring Boot 3 · JdbcTemplate (sin ORM) |

---

## 1. El problema

La sede nueva factura en un sistema de punto de venta (POS). Para analizar un mes se exporta el reporte de utilidad en Excel, con una fila por cada producto vendido en cada factura, y se revisa a mano. Eso tiene cuatro limitaciones:

- Cada fila repite los datos de la factura, la mesa y la categoría, y nada impide registrar inconsistencias.
- Cada mes es un archivo aparte, así que comparar meses exige unir archivos manualmente.
- Saber qué productos se piden juntos obliga a cruzar las filas de cada factura a mano.
- El costo promedio llega en 0 en todas las filas, por lo que el reporte muestra un margen de 100 %. Por eso **este proyecto no calcula márgenes ni utilidad**.

## 2. La solución

Una base de datos relacional que integra facturas, productos, categorías y mesas con restricciones de integridad, y una API REST que responde las preguntas de negocio.

```mermaid
flowchart LR
    A[Reporte POS<br/>Excel] -->|carga masiva| B[(PostgreSQL)]
    B -->|vistas y consultas SQL| C[API REST<br/>Spring Boot + JdbcTemplate]
    C -->|JSON| D[Interfaz web]
```

La interfaz consume únicamente la API. Nunca se conecta directamente a la base de datos.

## 3. Modelo de datos

Ocho tablas:

| Tabla | Para qué sirve |
|---|---|
| `categoria` | Categorías de productos (código del POS y nombre) |
| `mesa` | Mesas y caja donde se emiten las facturas |
| `producto` | Catálogo: categoría, precio de lista y tipo de impuesto |
| `factura` | Número, fecha y hora, y mesa |
| `detalle_factura` | Tabla intermedia N:M entre factura y producto |
| `usuario` | Usuarios del sistema y su rol |
| `historial_precio_lista` | Cambios de precio de lista, registrados por un trigger |
| `carga_pos` | Registro de cada carga masiva del reporte del POS |

![ERD de Templo Analytics](docs/ERD_TemploAnalytics.png)

> El ERD de `docs/` muestra las cinco tablas del núcleo del modelo. Las tablas `usuario`, `historial_precio_lista` y `carga_pos` se agregaron después.

### Datos cargados (septiembre de 2026)

| Tabla | Filas |
|---|---|
| categoria | 27 |
| mesa | 15 |
| producto | 168 |
| factura | 481 |
| detalle_factura | 1.391 |
| usuario | 5 |
| carga_pos | 1 |
| historial_precio_lista | 0 |

Los datos son del reporte real del POS de la sede nueva, usados con autorización del negocio. **No contienen datos de clientes.**

### Integridad

- Todas las restricciones tienen nombre explícito (`pk_`, `uq_`, `fk_`, `chk_`).
- Las llaves foráneas declaran `ON DELETE` y `ON UPDATE`: una categoría, un producto o una mesa con historial no se pueden borrar (`RESTRICT`), y al anular una factura se eliminan sus líneas (`CASCADE`).
- Los `CHECK` validan precios y cantidades positivos, descuentos válidos, nombres no vacíos y tipos de impuesto permitidos (`INC`, `IVA`, `NINGUNO`).
- Un **trigger** guarda en `historial_precio_lista` cada cambio de `precio_lista`.

### Vistas

| Vista | Qué entrega |
|---|---|
| `vw_ventas_linea` | Valor vendido por línea, con día, hora, mes, mesa, categoría y producto |
| `vw_pares_productos` | Pares de productos que aparecen juntos en la misma factura |
| `vw_pares_categorias` | Pares de categorías que se compran juntas |
| `vw_total_factura` | Total de cada factura según la regla RN-21 |

### Roles de base de datos

| Rol | Permisos |
|---|---|
| `rol_gerente` | Catálogo, precios, facturas y consultas |
| `rol_mesero` | Consulta el catálogo, registra facturas y líneas, modifica cantidades y elimina líneas. **No modifica precios** |
| `rol_analista` | Solo lectura |
| `rol_admin_bd` | Control total |

## 4. Preguntas de negocio

| # | Pregunta |
|---|---|
| P1 | ¿Cuánto dinero se vendió en cada categoría, de mayor a menor? |
| P2 | ¿Cuántas facturas y cuánto dinero se vendieron en cada día de la semana? |
| P3 | ¿Cuántas facturas se emiten en cada hora del día? |
| P4 | ¿Cuántas facturas y cuánto dinero se vendieron en cada mes? |
| P5 | ¿Cuáles son los diez productos que aparecen en más facturas distintas? |
| P6 | ¿Qué pares de productos aparecen juntos en más facturas? |
| P7 | ¿Qué pares de categorías se compran juntas en más facturas? |
| P8 | ¿Cuántas líneas tiene en promedio una factura en cada día de la semana? |
| P9 | ¿Cuál es el valor promedio de una factura en cada mesa? |
| P10 | ¿Qué productos del catálogo no se vendieron en un periodo dado? |

*Dinero vendido* = cantidad × precio unitario, con impuesto incluido y antes de descuentos.
Con un solo mes cargado, P4 devuelve un único mes.

## 5. Estructura del repositorio

```
Templo_BS/
├── README.md
├── docs/        Entregas del proyecto y ERD
├── database/    Script SQL final (tablas, datos, vistas, trigger y roles)
└── backend/     API REST con Spring Boot
```

## 6. Cómo ejecutarlo

### Requisitos

- PostgreSQL 16
- JDK 17 o superior (Spring Boot 3 no funciona con Java 8)
- Maven (el proyecto incluye `mvnw`, así que no necesitas instalarlo)

### Paso 1. Crear la base de datos

```bash
psql -U postgres -c "CREATE DATABASE templo_analytics;"
psql -U postgres -d templo_analytics -v ON_ERROR_STOP=1 -f database/templo_analytics_final.sql
```

> ⚠️ El script **borra y vuelve a crear** todas las tablas del proyecto. No lo ejecutes sobre una base con datos que quieras conservar.

Al terminar, la última consulta del script debe mostrar los conteos de la tabla de la sección 3.

### Paso 2. Asignar las claves de los roles

El script crea los usuarios `api_templo` y `analista_lectura` con una clave de ejemplo. Cámbialas antes de usarlos:

```sql
ALTER ROLE api_templo PASSWORD 'tu_clave_segura';
ALTER ROLE analista_lectura PASSWORD 'otra_clave_segura';
```

### Paso 3. Ejecutar la API

La API lee la clave de la base de datos desde la variable de entorno `DB_PASSWORD`. Las claves nunca se escriben en el código.

**Windows (PowerShell)**

```powershell
cd backend
$env:DB_PASSWORD = "tu_clave_segura"
.\mvnw spring-boot:run
```

**Linux / macOS**

```bash
cd backend
export DB_PASSWORD="tu_clave_segura"
./mvnw spring-boot:run
```

### Paso 4. Verificar

Abre <http://localhost:8080/api/salud>. Debe responder:

```json
{"estado":"ok","facturas":481}
```

## 7. Endpoints

| Método | Ruta | Descripción | Estado |
|---|---|---|---|
| GET | `/api/salud` | Verifica la conexión con la base de datos | ✅ Listo |
| — | CRUD de 5 entidades | Categorías, productos, mesas, facturas y líneas | ⏳ En desarrollo |
| — | Consultas con subconsulta | Dos consultas expuestas como endpoints | ⏳ En desarrollo |
| — | Reportes P1 a P10 | Estacionalidad y canasta de compra | ⏳ En desarrollo |
| — | Funcionalidades propias | Cinco funcionalidades adicionales | ⏳ En desarrollo |

## 8. Avance del proyecto

- [x] Entrega 1: definición, requerimientos y reglas de negocio
- [x] ERD, diccionario de datos y DDL con restricciones nombradas
- [x] Carga de las 481 facturas de septiembre de 2026
- [x] Vistas, trigger de historial y roles de base de datos
- [x] Proyecto Spring Boot conectado a PostgreSQL
- [ ] CRUD de cinco entidades
- [ ] Subconsultas y vistas expuestas por la API
- [ ] Cinco funcionalidades propias
- [ ] Interfaz que consume la API
- [ ] Validación de totales contra el POS (RNF-02)

## 9. Alcance y limitaciones

- Cubre únicamente la **sede nueva** y un mes de datos.
- **No calcula utilidad ni márgenes**, porque el POS exporta el costo promedio en 0.
- No registra al mesero que atendió ni el medio de pago, porque el reporte no los exporta.
- No emite facturas con validez legal ni reemplaza al POS: la facturación diaria sigue en el POS.
- El reporte no indica la unidad de la cantidad. Por eso las consultas usan número de facturas o valor vendido, y no suman cantidades entre productos distintos.

## 10. Documentación

| Documento | Contenido |
|---|---|
| `docs/Entrega1_TemploAnalytics.docx` | Definición, alcance, requerimientos, reglas de negocio y preguntas |
| `docs/LabLibre_TemploAnalytics.docx` | ERD y tres subconsultas |
| `docs/Semana3_Diccionario_DDL_TemploAnalytics.docx` | Diccionario de datos, FK con lógica de negocio y pruebas de integridad |
| `docs/ERD_TemploAnalytics.png` | Diagrama entidad-relación |

## 11. Seguridad

- No se suben contraseñas al repositorio. La clave llega por la variable de entorno `DB_PASSWORD`.
- Los marcadores `CAMBIAR_CLAVE_...` del script SQL son solo de ejemplo.
- La API usa un usuario con permisos acotados, no el superusuario `postgres`.