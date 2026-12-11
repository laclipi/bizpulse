# BizPulse

**Plataforma SaaS modular para la gestión de pequeños negocios.**

BizPulse centraliza la gestión operativa y los indicadores financieros de pequeños negocios en una única aplicación. Su arquitectura modular permite incorporar funcionalidades de forma progresiva, manteniendo el aislamiento de datos entre empresas.

## Funcionalidades

### Autenticación y gestión empresarial
- Registro e inicio de sesión.
- Autenticación mediante JWT.
- Gestión de empresas y membresías.
- Roles de usuario: OWNER, ADMIN y EMPLOYEE.
- Contexto empresarial activo y aislamiento multiempresa.

### Clientes
- Listado de clientes.
- Búsqueda por datos del cliente.
- Creación de clientes.
- Asociación de clientes con ventas.

### Ventas
- Listado y búsqueda de ventas.
- Registro de nuevas ventas.
- Asociación opcional de clientes.
- Consulta de detalles.
- Cancelación de ventas.
- Control de ingresos procedentes de ventas completadas.

### Gastos
- Listado y búsqueda de gastos.
- Registro de nuevos gastos.
- Asociación con categorías predefinidas.
- Consulta del catálogo compartido de categorías.
- Consulta de detalles de gastos.

### Dashboard
- Ingresos procedentes de ventas completadas.
- Gastos totales.
- Beneficio neto.
- Ticket medio.
- Número de ventas completadas.
- Evolución diaria de ingresos, gastos y beneficio.
- Filtros por periodo.

## Stack tecnológico

| Área | Tecnologías |
|---|---|
| Backend | Java 21, Spring Boot 4.2.0 |
| API | Spring Web, Spring Security, Spring Data JPA |
| Seguridad | Spring Security, JWT |
| Base de datos | PostgreSQL 17 |
| Migraciones | Flyway |
| Frontend | React, TypeScript, Vite |
| Estilos | Tailwind CSS |
| Navegación | React Router |
| Comunicación HTTP | Axios |
| Gráficos | Recharts |
| Iconografía | Lucide React |
| Infraestructura | Docker, Docker Compose |
| Control de versiones | Git, GitHub |

## Arquitectura

BizPulse utiliza una arquitectura de monolito modular dentro de un monorepo.

```text
bizpulse/
├── backend/
│   ├── src/
│   └── pom.xml
├── frontend/
│   ├── src/
│   └── package.json
├── docs/
│   ├── architecture.md
│   └── data-model.md
├── docker-compose.yml
└── README.md
```

El backend expone una API REST versionada bajo `/api/v1`.

El frontend está organizado por funcionalidades (`features`), separando páginas, hooks, servicios y tipos TypeScript.

### Aislamiento multiempresa

La aplicación permite que un usuario pertenezca a distintas empresas.

Las peticiones empresariales incluyen el encabezado:

```http
X-Business-Id: <businessId>
```

El backend valida la membresía del usuario y limita las operaciones al contexto empresarial autorizado.

La autorización se aplica en el backend y no depende únicamente de los controles visuales del frontend.

## Requisitos previos

Para ejecutar el proyecto en desarrollo se necesita:

- Java 21.
- Node.js y npm.
- Docker Desktop.
- Git.

## Configuración y ejecución

### 1. Clonar el repositorio

```bash
git clone <REPOSITORY_URL>
cd bizpulse
```

Sustituye `<REPOSITORY_URL>` por la URL del repositorio Git.

### 2. Iniciar PostgreSQL

Desde la raíz del proyecto:

```bash
docker compose up -d
```

El servicio de base de datos se configura mediante `docker-compose.yml`.

### 3. Iniciar el backend

Desde la carpeta `backend`:

En Windows:

```cmd
mvnw.cmd spring-boot:run
```

En Linux/macOS:

```bash
./mvnw spring-boot:run
```

Flyway gestiona las migraciones de base de datos durante el arranque.

### 4. Iniciar el frontend

Desde la carpeta `frontend`:

```bash
npm install
npm run dev
```

Vite mostrará la dirección local de desarrollo en la terminal, normalmente:

```text
http://localhost:5173
```

### 5. Build de producción

Desde `frontend`:

```bash
npm run build
```

El comando ejecuta la comprobación de TypeScript y genera la versión de producción en `frontend/dist`.

## API REST

Prefijo general:

```text
/api/v1
```

Principales recursos disponibles:

| Recurso | Endpoint | Operaciones |
|---|---|---|
| Autenticación | `/auth` | Registro, login y usuario actual |
| Clientes | `/customers` | Crear, listar y consultar |
| Ventas | `/sales` | Crear, listar, consultar y cancelar |
| Gastos | `/expenses` | Crear, listar y consultar |
| Categorías | `/expense-categories` | Consultar catálogo |
| Dashboard | `/dashboard` | Indicadores financieros |

La documentación detallada de endpoints, contratos y reglas de negocio se encuentra en `docs/architecture.md`.

## Calidad y pruebas

### Backend

El proyecto dispone de pruebas unitarias y de integración para:

- Autenticación y autorización.
- Aislamiento multiempresa.
- Gestión de clientes.
- Creación y cancelación de ventas.
- Gestión de gastos y categorías.
- Cálculos del dashboard y filtros temporales.

**Último estado documentado:** 50 pruebas automatizadas superadas.

Para ejecutar las pruebas desde `backend`:

```cmd
mvnw.cmd test
```

### Frontend

Se ha validado el build de producción con TypeScript y Vite, así como la integración funcional de los módulos con el backend.

Funcionalidades comprobadas desde la interfaz:

- Autenticación y recuperación de la sesión.
- Carga y creación de clientes.
- Listado, búsqueda, creación y cancelación de ventas.
- Carga de gastos y categorías.
- Listado, búsqueda y creación de gastos.
- Consulta de detalles de ventas y gastos.
- Actualización de indicadores tras las operaciones correspondientes.

Las pruebas automatizadas específicas del frontend están pendientes de ampliación.

## Documentación técnica

La carpeta `docs/` contiene la documentación de referencia del proyecto:

- `architecture.md`: arquitectura, stack, módulos, API, seguridad y decisiones técnicas.
- `data-model.md`: entidades, relaciones y estructura de persistencia.

## Estado del proyecto

BizPulse se encuentra en desarrollo evolutivo.

Funcionalidades integradas:

- Autenticación y contexto empresarial.
- Gestión de clientes.
- Gestión de ventas.
- Gestión de gastos.
- Dashboard financiero.

Las funcionalidades futuras se incorporarán progresivamente siguiendo la arquitectura modular existente.