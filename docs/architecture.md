# BizPulse — Arquitectura técnica

**Versión:** 1.0  
**Estado:** Aprobado

## 1. Visión del producto

BizPulse es una plataforma SaaS modular para pequeños negocios. Permite gestionar operaciones y consultar indicadores de negocio desde un único lugar.

## 2. Stack tecnológico

### Backend
- Java 21
- Spring Boot
- Spring Web
- Spring Security
- Spring Data JPA
- Bean Validation
- PostgreSQL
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

## 7. Gestión de módulos

El catálogo de módulos será común.

La entidad `BusinessModule` permitirá activar o desactivar módulos por empresa.

Las funcionalidades futuras podrán mostrarse como «Próximamente», pero no estarán activables hasta su implementación.

## 8. Persistencia

- PostgreSQL.
- Spring Data JPA.
- Flyway para migraciones.
- Hibernate `ddl-auto=validate`.
- `BigDecimal` en Java.
- `NUMERIC(12,2)` en PostgreSQL.
- Claves primarias `BIGINT` autoincrementales y tipo `Long` en Java.

Las relaciones entre entidades empresariales utilizan restricciones de integridad referencial para evitar asociaciones entre registros de distintas empresas.

## 9. API REST

Prefijo general: `/api/v1`.

Los endpoints se organizan por recurso funcional.

### Autenticación y usuarios
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/auth/me`
- `GET /api/v1/auth/me/businesses`

### Clientes
- `POST /api/v1/customers`
- `GET /api/v1/customers`
- `GET /api/v1/customers/{customerId}`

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

### Funcionalidades previstas
- Gastos: `/api/v1/expenses`
- Dashboard: `/api/v1/dashboard`

Las operaciones empresariales utilizan el encabezado `X-Business-Id` para identificar la empresa activa. El backend valida que el usuario autenticado pertenece a dicha empresa antes de permitir el acceso.

Los módulos de gastos y dashboard se implementarán en sus respectivas fases.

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
- Gestión centralizada de errores mediante `GlobalExceptionHandler`.

### Estado actual

- 33 pruebas automatizadas superadas.
- 0 fallos.
- 0 errores.

### Pendiente de ampliar

- Pruebas de integridad de base de datos para los módulos futuros.
- Pruebas de gastos y dashboard cuando estén implementados.
- Ampliación de las pruebas de concurrencia y autorización según evolucionen las funcionalidades.

## 12. Alcance del MVP

Incluido:
- Autenticación.
- Empresas y membresías.
- Roles.
- Activación de módulos.
- Clientes.
- Ventas y cancelación de ventas.
- Gastos.
- Dashboard y filtros temporales.

Fuera del MVP:
- Inventario.
- Facturación legal.
- Nóminas.
- Gestión avanzada de proyectos.
- Stripe y suscripciones.
- Permisos personalizados.
- Categorías de gastos personalizadas.