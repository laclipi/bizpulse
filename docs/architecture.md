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

## 7. Selección de empresa

Flujo:

1. Inicio de sesión.
2. Recuperación de las empresas del usuario.
3. Selección de empresa.
4. Acceso al panel correspondiente.
5. Posibilidad de cambiar de empresa.

## 8. Gestión de módulos

El catálogo de módulos será común.

La entidad `BusinessModule` permitirá activar o desactivar módulos por empresa.

Las funcionalidades futuras podrán mostrarse como «Próximamente», pero no estarán activables hasta su implementación.

## 9. Persistencia

- PostgreSQL.
- Spring Data JPA.
- Flyway para migraciones.
- Hibernate `ddl-auto=validate`.
- `BigDecimal` en Java.
- `NUMERIC(12,2)` en PostgreSQL.
- Claves primarias `BIGINT` autoincrementales y tipo `Long` en Java.

## 10. API REST

Prefijo: `/api/v1`.

Ejemplos:

- `/api/v1/auth`
- `/api/v1/me/businesses`
- `/api/v1/businesses/{businessId}/customers`
- `/api/v1/businesses/{businessId}/sales`
- `/api/v1/businesses/{businessId}/expenses`
- `/api/v1/businesses/{businessId}/dashboard`

## 11. Gestión de propietarios

Al crear una empresa, el usuario creador recibirá automáticamente el rol `OWNER`.

Toda empresa deberá tener al menos un propietario.

No se permitirá eliminar ni degradar al último propietario.

Las operaciones de gestión de propietarios se protegerán mediante transacciones para evitar inconsistencias concurrentes.

## 12. Calidad

Se incorporarán:
- Pruebas unitarias.
- Pruebas de integración.
- Pruebas de autorización.
- Pruebas de aislamiento entre empresas.
- Validaciones de integridad de base de datos.

## 13. Alcance del MVP

Incluido:
- Autenticación.
- Empresas y membresías.
- Roles.
- Activación de módulos.
- Clientes.
- Ventas.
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