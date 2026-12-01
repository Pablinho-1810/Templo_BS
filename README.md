# Templo Analytics

Base de datos relacional + API REST + interfaz web sobre las ventas de la sede nueva de **El Templo Tés e Infusiones SAS**. El análisis se centra en la **estacionalidad** (día de la semana y hora) y en la **canasta de compra** (qué se compra junto).

- **Curso:** Bases de Datos, Universidad Distrital Francisco José de Caldas
- **Docente:** René Alejandro Lobo Quintero
- **Autor:** Juan Pablo Gonzalez Castillo (código 20241020089), trabajo individual
- **Datos:** reporte real del POS, septiembre de 2026 (481 facturas, 1.391 líneas)

## Tecnología

| Capa | Herramienta |
|---|---|
| Base de datos | PostgreSQL 18 |
| API | Java 17, Spring Boot 3, `JdbcTemplate` (sin ORM), Maven |
| Interfaz | React + Vite + Recharts (consume solo la API) |

## Requisitos previos

- PostgreSQL 18 (el script también es compatible con 16)
- JDK 17
- Node.js 20.19 o superior (probado con Node 26)
- Git

## Estructura del repositorio

```
Templo_BS/                      <- carpeta con pom.xml (aquí se corren los comandos mvnw)
├── database/
│   └── templo_analytics_final.sql   script completo: tablas, datos, vistas, roles
├── docs/                       documentos y ERD
├── frontend/                   React + Vite + Recharts
│   └── src/  api.js · useApi.js · GraficaBarras.jsx · App.jsx
└── src/main/java/com/templo/templo_BS/
    ├── config/        CorsConfig
    ├── controller/    Categoria, Factura, Mesa, Producto, Usuario, Vista, Consulta, Analisis, Salud
    ├── error/         ManejadorErrores (errores globales en JSON)
    ├── model/         entidades y records
    ├── repository/    acceso a datos con JdbcTemplate
    └── TemploBsApplication.java
```

Arquitectura en capas: `controller → repository → PostgreSQL`. Los controladores no contienen SQL.

## Modelo de datos (8 tablas)

![ERD de Templo Analytics](docs/ERD_templo_analytics.drawio.png)

| Tabla | Descripción |
|---|---|
| `categoria` | Categorías de producto |
| `mesa` | Mesas y puntos de venta (incluye Caja) |
| `producto` | Catálogo con precio de lista e impuesto (INC, IVA o NINGUNO) |
| `factura` | Cabecera: número, fecha y hora, mesa |
| `detalle_factura` | Líneas de la factura (relación N:M entre factura y producto) |
| `usuario` | Usuarios con rol: gerente, mesero, analista, admin_bd |
| `historial_precio_lista` | Se llena automáticamente con el trigger `trg_historial_precio` |
| `carga_pos` | Registro de cargas masivas del reporte del POS |

**Vistas:** `vw_ventas_linea`, `vw_total_factura`, `vw_pares_productos`, `vw_pares_categorias`.

**Roles de base de datos:** `rol_gerente`, `rol_mesero`, `rol_analista`, `rol_admin_bd`, con logins `api_templo` (gerente, usado por la API) y `analista_lectura` (solo lectura).

## Puesta en marcha

### 1. Crear la base de datos

> En Windows, si `psql` no se reconoce, usa la ruta completa
> (`C:\Program Files\PostgreSQL\18\bin\psql.exe`) o ejecuta el script desde pgAdmin (Query Tool).
> Antes de correrlo define `$env:PGCLIENTENCODING = "UTF8"` para conservar las tildes.

```powershell
$psql = "C:\Program Files\PostgreSQL\18\bin\psql.exe"
$env:PGCLIENTENCODING = "UTF8"
& $psql -U postgres -c "CREATE DATABASE templo_prueba;"
```


```powershell
psql -U postgres -c "CREATE DATABASE templo_analytics;"
psql -v ON_ERROR_STOP=1 -U postgres -d templo_analytics -f database/templo_analytics_final.sql
```

El script se puede ejecutar desde cero las veces que sea necesario (empieza con `DROP`). Al terminar debe mostrar: categoria 27, mesa 15, producto 168, factura 481, detalle_factura 1391, usuario 5, carga_pos 1, historial 0.

Asignar una clave al login que usa la API (el script no incluye claves reales):

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -d templo_prueba -c "ALTER ROLE api_templo PASSWORD 'TU_CLAVE';"
```

### 2. Arrancar la API (puerto 8080)

Desde la carpeta que contiene `pom.xml`:

```powershell
$env:DB_PASSWORD="tu_clave"
.\mvnw spring-boot:run
```

La clave nunca se escribe en el código: se lee de la variable de entorno `DB_PASSWORD`.

### 3. Arrancar la interfaz (puerto 5173)

```powershell
cd frontend
npm install
npm run dev
```

Abrir `http://localhost:5173`. La insignia superior debe decir **API conectada**. La API autoriza solo ese origen mediante CORS (`CorsConfig`). Para apuntar a otra URL de API, definir `VITE_API_URL`.

## Endpoints

### Salud

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/salud` | Estado de la API y la base |

### CRUD (5 entidades)

Cada recurso ofrece `GET` (lista), `GET /{id}`, `POST`, `PUT /{id}` y `DELETE /{id}`.

| Recurso | Notas |
|---|---|
| `/api/categorias` | |
| `/api/mesas` | |
| `/api/productos` | Filtro `?categoria=` |
| `/api/usuarios` | |
| `/api/facturas` | Lista paginada (`?limite=100`, máx. 500; `?desplazamiento=0`) sin líneas. `GET /{id}` devuelve la factura con sus líneas. `POST` crea cabecera y líneas en **una sola transacción** y exige al menos una línea (RN-12). `PUT` reemplaza cabecera y líneas. `DELETE` borra líneas y cabecera |

### Vistas expuestas

| Método | Ruta | Vista |
|---|---|---|
| GET | `/api/vistas/total-factura` (`?limite`, `?desplazamiento`) | `vw_total_factura` |
| GET | `/api/vistas/total-factura/{id}` | `vw_total_factura` |
| GET | `/api/vistas/pares-productos?limite=10` (máx. 100) | `vw_pares_productos` |

### Subconsultas

| Método | Ruta | Subconsulta |
|---|---|---|
| GET | `/api/consultas/productos-sobre-el-promedio` | Escalar, no correlacionada |
| GET | `/api/consultas/productos-sin-ventas?desde=AAAA-MM-DD&hasta=AAAA-MM-DD` | `NOT EXISTS`, correlacionada (P10) |

### Funcionalidades propias: estacionalidad y canasta

| # | Método | Ruta | Pregunta |
|---|---|---|---|
| 1 | GET | `/api/analisis/ventas-por-dia` | P2 |
| 2 | GET | `/api/analisis/ventas-por-hora` | P3 |
| 3 | GET | `/api/analisis/top-productos?limite=10` | P5 |
| 4 | GET | `/api/analisis/pares-categorias?limite=10` | P7 |
| 5 | GET | `/api/analisis/lineas-promedio/por-dia` y `/por-mesa` | P8 y P9 |

### Formato de errores

Todos los errores responden JSON `{ "estado", "error", "mensaje" }`.

| Código | Causa |
|---|---|
| 404 | El recurso no existe |
| 400 | Validación, violación de `CHECK` (SQLState 23514) o `NOT NULL` (23502) |
| 409 | `UNIQUE` (23505) o llave foránea (23503) |

## Reglas de negocio relevantes

- **Valor vendido** = cantidad × precio unitario (con impuesto, **antes** de descuento).
- **Total de factura (RN-21):** `(cantidad × precio / (1 + tasa) − descuento) × (1 + tasa)`, con tasa INC 8 %, IVA 19 % y NINGUNO 0 %.
- No se calculan márgenes ni utilidad: el POS exporta el costo promedio en 0.

## Limitaciones conocidas

- Los datos cubren **solo septiembre de 2026**. La estacionalidad se analiza por día de la semana y hora; la mensual requiere más meses (la vista ya incluye la columna `mes`).
- La API usa un único rol de base de datos (`api_templo`, gerente) y no tiene autenticación; los roles mesero y analista existen solo en la base.
- RN-12 (toda factura con al menos una línea) se impone en la API, no en la base de datos.
- Editar o borrar facturas importadas del POS rompe la trazabilidad; en producción se haría por anulación.
- `carga_pos` no se relaciona con `factura`: no se puede saber de qué carga proviene cada factura.
- La interfaz es funcional pero básica.
