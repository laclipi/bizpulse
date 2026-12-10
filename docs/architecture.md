# BizPulse — Arquitectura técnica

**Versión:** 1.1  
**Estado:** Aprobado

## 1. Visión del producto

BizPulse es una plataforma SaaS modular para pequeños negocios. Permite gestionar operaciones y consultar indicadores de negocio desde un único lugar.

## 2. Stack tecnológico

### Backend
- Java 21
- Spring Boot 4.2.0
- Spring Web
- Spring Security
- Spring Data JPA
- Bean Validation
- PostgreSQL 17
- Flyway
- Maven Wrapper

### Frontend
- React
- TypeScript
- Vite
- Tailwind CSS
- Recharts

### Infraestructura
- Docker
- Docker Compose
- Git y GitHub

## 3. Arquitectura

Se utilizará un monolito modular con backend y frontend separados dentro de un monorepo.

```text
bizpulse/
├── backend/
├── frontend/
├── docs/
├── docker-compose.yml
└── README.md
```

## 4. Organización del backend

Paquetes organizados por funcionalidad:

- auth
- user
- business
- membership
- module
- customer
- sale
- expense
- dashboard
- common

Cada módulo agrupa sus propias entidades, repositorios, servicios, DTOs y controladores cuando corresponde.

## 5. Seguridad

- Spring Security y JWT.
- Contraseñas almacenadas mediante hash seguro.
- Roles asociados a cada membresía empresarial.
- Validación de permisos en el backend.

Roles iniciales:
- OWNER
- ADMIN
- EMPLOYEE

## 6. Arquitectura multiempresa

Se utilizará PostgreSQL con una base de datos y un esquema compartidos.

Cada registro empresarial tendrá un `business_id`.

El backend comprobará la membresía del usuario y limitará todas las consultas a la empresa activa.

Las restricciones de base de datos impedirán referencias entre registros de empresas diferentes.

La empresa activa se comunica al backend mediante el encabezado HTTP `X-Business-Id`.

El filtro de contexto empresarial comprueba que el usuario autenticado tiene una membresía válida en la empresa solicitada. Si no pertenece a ella, el acceso se rechaza.

El backend no confía únicamente en el identificador enviado por el frontend: todas las consultas empresariales deben quedar limitadas al contexto validado.

Los módulos de clientes, ventas y gastos aplican este aislamiento mediante consultas limitadas por el identificador de la empresa activa.

## 7. Gestión de módulos

El catálogo de módulos será común.

La entidad `BusinessModule` permitirá activar o desactivar módulos por empresa.

Las funcionalidades futuras podrán mostrarse como «Próximamente», pero no estarán activables hasta su implementación.

## 8. Persistencia

- PostgreSQL 17.
- Spring Data JPA.
- Flyway para migraciones.
- Hibernate `ddl-auto=validate`.
- `BigDecimal` en Java.
- `NUMERIC(12,2)` en PostgreSQL.
- Claves primarias `BIGINT` autoincrementales y tipo `Long` en Java.

Las relaciones entre entidades empresariales utilizan restricciones de integridad referencial para evitar asociaciones entre registros de distintas empresas.

### Catálogo de categorías de gastos

Las categorías de gastos se almacenan en `expense_categories` como datos de referencia compartidos por todas las empresas.

El catálogo inicial se inserta mediante Flyway e incluye:

- RENT
- SALARIES
- SUPPLIES
- MARKETING
- TRANSPORT
- OTHER

Las categorías no pertenecen a una empresa individual. Cada gasto referencia una categoría existente mediante `category_id`.

### Gastos

La tabla `expenses` almacena los gastos de cada empresa.

Cada registro contiene:
- Empresa propietaria (`business_id`).
- Categoría (`category_id`).
- Descripción.
- Importe.
- Fecha del gasto.
- Fecha de creación.

La base de datos exige importes positivos y mantiene las relaciones con empresas y categorías mediante claves foráneas.

## 9. API REST

Prefijo general: `/api/v1`.

Los endpoints se organizan por recurso funcional.

### Autenticación y usuarios
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/auth/me`
- `GET /api/v1/auth/me/businesses`

### Clientes
- `POST /api/v1/customers` — Crear un cliente.
- `GET /api/v1/customers` — Listar los clientes de la empresa activa.
- `GET /api/v1/customers/{customerId}` — Consultar un cliente.

### Ventas
- `POST /api/v1/sales` — Crear una venta.
- `GET /api/v1/sales` — Listar las ventas de la empresa activa.
- `GET /api/v1/sales/{saleId}` — Consultar una venta.
- `PATCH /api/v1/sales/{saleId}/cancel` — Cancelar una venta.

Las ventas pueden asociarse opcionalmente a un cliente de la misma empresa.

Los estados iniciales contemplados son:
- `COMPLETED`
- `CANCELLED`

La cancelación conserva el registro de la venta y modifica su estado, sin eliminar físicamente los datos.

### Gastos
- `POST /api/v1/expenses` — Crear un gasto.
- `GET /api/v1/expenses` — Listar los gastos de la empresa activa.
- `GET /api/v1/expenses/{expenseId}` — Consultar un gasto.
- `GET /api/v1/expense-categories` — Consultar el catálogo compartido de categorías.

Cada gasto debe estar asociado a una categoría existente y a la empresa activa.

Los importes deben ser mayores que cero y las fechas y descripciones son obligatorias.

Las consultas y operaciones sobre gastos se limitan a la empresa activa. Los registros pertenecientes a otras empresas no son accesibles y devuelven `404 Not Found`.

El catálogo de categorías es compartido y de solo lectura desde la API actual.

### Dashboard

- `GET /api/v1/dashboard` — Consultar los indicadores financieros de la empresa activa.

El endpoint admite los parámetros opcionales `from` y `to`, con formato `YYYY-MM-DD`, para consultar un periodo personalizado.

Si no se especifica ningún parámetro, se utiliza el mes natural actual. Para consultar un periodo personalizado deben proporcionarse ambas fechas y la fecha inicial no puede ser posterior a la final.

El dashboard proporciona los siguientes indicadores:

- Ingresos totales procedentes de ventas completadas.
- Gastos totales.
- Beneficio neto (ingresos menos gastos).
- Ticket medio.
- Número de ventas completadas.
- Número total de clientes de la empresa.

También devuelve una serie temporal diaria con ingresos, gastos y beneficio. Incluye todos los días del periodo, incluso aquellos sin movimientos.

Los cálculos financieros utilizan `BigDecimal` y se realizan mediante consultas agregadas a la base de datos. Los resultados no se almacenan: se calculan bajo demanda.

Las ventas canceladas quedan excluidas de los indicadores financieros. El número total de clientes corresponde a toda la empresa, independientemente del periodo seleccionado.

Toda la información financiera queda limitada a la empresa activa mediante el contexto empresarial validado.
## 10. Gestión de propietarios

Al crear una empresa, el usuario creador recibirá automáticamente el rol `OWNER`.

Toda empresa deberá tener al menos un propietario.

No se permitirá eliminar ni degradar al último propietario.

Las operaciones de gestión de propietarios se protegerán mediante transacciones para evitar inconsistencias concurrentes.

## 11. Calidad

### Implementado

- Pruebas unitarias de servicios.
- Pruebas de integración de autenticación y registro.
- Pruebas de autorización mediante Spring Security y JWT.
- Pruebas de aislamiento multiempresa.
- Pruebas de validación de datos de entrada.
- Pruebas de los endpoints de gestión de clientes.
- Pruebas de creación, consulta y listado de ventas.
- Pruebas de cancelación de ventas.
- Pruebas de asociación de clientes y ventas dentro de la misma empresa.
- Pruebas de creación, consulta y listado de gastos.
- Pruebas del catálogo de categorías de gastos.
- Pruebas de validación de importes y categorías.
- Pruebas de aislamiento multiempresa para gastos.
- Gestión centralizada de errores mediante `GlobalExceptionHandler`.
- Pruebas de integración del endpoint de dashboard.
- Pruebas de cálculos financieros, exclusión de ventas canceladas y filtros por fechas.
- Pruebas de aislamiento multiempresa y validación de parámetros temporales del dashboard.

### Estado actual

- **50 pruebas automatizadas superadas.**
- **0 fallos.**
- **0 errores.**

### Pendiente de ampliar

- Pruebas de integridad de base de datos para los módulos futuros.
- Ampliación de las pruebas de concurrencia y autorización según evolucionen las funcionalidades.

## 12. Alcance del MVP

Incluido:
- Autenticación.
- Empresas y membresías.
- Roles.
- Activación de módulos.
- Clientes.
- Ventas y cancelación de ventas.
- Gastos y categorías predefinidas.
- Dashboard y filtros temporales.

Fuera del MVP:
- Inventario.
- Facturación legal.
- Nóminas.
- Gestión avanzada de proyectos.
- Stripe y suscripciones.
- Permisos personalizados.
- Categorías de gastos personalizadas.