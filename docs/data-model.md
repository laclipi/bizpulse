# BizPulse — Arquitectura técnica

**Versión:** 2.3  
**Estado:** Arquitectura implementada parcialmente; documentación actualizada según las funcionalidades actuales y la planificación inmediata.  
**Stack:** Java 21, Spring Boot 4.2, PostgreSQL 17, React, TypeScript y Vite.

## 1. Visión del producto

BizPulse es una plataforma SaaS modular orientada a pequeños negocios. Su objetivo es centralizar la gestión operativa y los indicadores financieros en una única aplicación.

La arquitectura permite que cada empresa gestione sus propios datos, usuarios y módulos de forma independiente, manteniendo el aislamiento entre empresas.

El producto se desarrolla mediante un monolito modular, separando las responsabilidades por dominios funcionales.

## 2. Stack tecnológico

### Backend
- Java 21.
- Spring Boot 4.2.
- Spring Security.
- Spring Data JPA.
- Hibernate.
- Maven.
- PostgreSQL 17.
- Flyway para migraciones de base de datos.
- JWT para autenticación.

### Frontend
- React.
- TypeScript.
- Vite.
- Tailwind CSS.
- Recharts para visualización de datos.
- Axios para comunicación HTTP.

### Infraestructura y herramientas
- Docker para PostgreSQL en entorno local.
- Git y GitHub para control de versiones.
- Postman para pruebas manuales de API.

## 3. Arquitectura general

BizPulse utiliza una arquitectura de monolito modular.

El backend se organiza por dominios funcionales. Cada módulo contiene sus propias responsabilidades de controlador, servicio, repositorio y DTOs cuando corresponde.

El frontend utiliza una organización por funcionalidades, separando páginas, componentes, hooks, servicios y tipos.

La comunicación entre ambas capas se realiza mediante una API REST.

```text
bizpulse/
├── backend/
│   └── src/
│       ├── main/
│       │   ├── java/com/bizpulse/
│       │   └── resources/
│       └── test/
├── frontend/
│   └── src/
│       ├── app/
│       ├── components/
│       ├── features/
│       ├── layouts/
│       └── lib/
└── docs/
```

## 4. Organización del backend

Los paquetes principales se organizan por dominio:

```text
com.bizpulse/
├── auth/
├── user/
├── business/
├── membership/
├── module/
├── customer/
├── sale/
├── expense/
├── dashboard/
├── reports/
└── common/
```

### Responsabilidades

- `auth`: registro, inicio de sesión y autenticación.
- `user`: gestión de usuarios.
- `business`: gestión de empresas.
- `membership`: relaciones entre usuarios y empresas.
- `module`: catálogo y configuración de módulos.
- `customer`: gestión de clientes.
- `sale`: registro y gestión de ventas.
- `expense`: gestión de gastos y categorías.
- `dashboard`: indicadores generales del negocio.
- `reports`: generación de informes financieros y exportación CSV.
- `common`: componentes compartidos, excepciones, seguridad y contexto empresarial.

Cada módulo mantiene sus propias responsabilidades y evita dependencias innecesarias con otros dominios.

## 5. Organización del frontend

El frontend se organiza por funcionalidades para facilitar el mantenimiento y la ampliación progresiva de la aplicación.

Estructura principal:

```text
frontend/src/
├── app/
├── components/
├── features/
│   ├── auth/
│   ├── dashboard/
│   ├── customers/
│   ├── sales/
│   ├── expenses/
│   ├── reports/
│   ├── team/
│   └── settings/
├── layouts/
└── lib/
```

### Módulo de autenticación

Responsable de:
- Registro de usuarios.
- Inicio de sesión.
- Gestión del token JWT.
- Recuperación de la sesión.
- Consulta de empresas disponibles para el usuario.

### Módulo de clientes

Permite:
- Consultar el listado de clientes.
- Buscar clientes por nombre, apellidos, email o teléfono.
- Crear nuevos clientes.
- Consultar los datos de cada cliente.

### Módulo de ventas

Permite:
- Consultar las ventas registradas.
- Registrar nuevas ventas.
- Asociar una venta a un cliente cuando corresponda.
- Consultar los detalles de una venta.
- Cancelar ventas.

Las ventas canceladas permanecen registradas, pero no se consideran ingresos en los indicadores financieros.

### Módulo de gastos

Permite:
- Consultar el listado de gastos.
- Buscar gastos.
- Registrar nuevos gastos.
- Seleccionar categorías del catálogo disponible.
- Consultar los detalles de cada gasto.

### Módulo de informes

El módulo `reports` centraliza la visualización de los informes financieros del negocio.

Su estructura funcional contempla:

- `types/`: tipos y contratos de los datos de informes.
- `services/`: comunicación con los endpoints de informes.
- `hooks/`: gestión de consultas y estado de los datos.
- `pages/`: interfaz principal de informes.

La interfaz contempla:

- Indicadores de ingresos, gastos, beneficio neto, ticket medio y número de ventas.
- Filtros por fecha inicial y final.
- Gráficos de evolución mensual de ingresos y gastos.
- Visualización del beneficio neto y del número de ventas.
- Desglose de gastos por categoría.
- Exportación de informes en CSV.

La interfaz consumirá los datos calculados por el backend, sin implementar cálculos financieros independientes que puedan producir diferencias con los resultados de la API.

**Estado:** Módulo backend implementado. La integración de la interfaz React y sus visualizaciones corresponde a la siguiente fase de desarrollo.

### Módulo de equipo

Permite:
- Consultar los miembros de una empresa.
- Incorporar usuarios existentes mediante su email.
- Asignar el rol correspondiente dentro de la empresa.
- Consultar la información de membresía.

La gestión de miembros respeta las restricciones de acceso y la protección del último propietario.

### Módulo de configuración empresarial

Permite consultar y gestionar la configuración de la empresa y sus módulos disponibles, respetando los permisos definidos para cada rol.

## 6. Seguridad y autenticación

La autenticación se realiza mediante JWT.

El usuario obtiene un token al iniciar sesión y debe incluirlo en las peticiones protegidas.

El backend utiliza Spring Security para:
- Validar la autenticación.
- Proteger los endpoints.
- Aplicar restricciones de acceso.
- Comprobar los roles cuando una operación requiere permisos específicos.

Los roles disponibles son:

- `OWNER`
- `ADMIN`
- `EMPLOYEE`

Las contraseñas se almacenan mediante mecanismos de hash, nunca en texto plano.

## 7. Arquitectura multiempresa

BizPulse utiliza un modelo multiempresa basado en membresías.

Un usuario puede pertenecer a varias empresas y tener un rol diferente en cada una.

La empresa activa se identifica mediante la cabecera:

```http
X-Business-Id: 89
```

El backend valida que el usuario autenticado pertenece a la empresa solicitada antes de permitir el acceso a sus datos.

### BusinessContext

El contexto empresarial se gestiona mediante `BusinessContext`.

El filtro de contexto:
1. Obtiene el identificador de empresa de la petición.
2. Comprueba que el usuario está autenticado.
3. Valida que el usuario pertenece a la empresa.
4. Establece el contexto empresarial para la petición.

Los servicios utilizan este contexto para obtener el identificador de la empresa activa.

Las consultas de clientes, ventas, gastos, dashboard e informes financieros se limitan a ese identificador.

El frontend no determina por sí solo qué datos puede consultar un usuario. La autorización se realiza siempre en el backend.

## 8. Gestión de módulos

BizPulse dispone de un catálogo global de módulos y una configuración independiente para cada empresa.

La relación se representa mediante `BUSINESS_MODULE`.

Cada empresa dispone de un estado de activación por módulo.

La activación y desactivación de módulos está restringida al rol `OWNER`.

La arquitectura permite incorporar nuevos módulos sin modificar la estructura general de la aplicación.

## 9. Persistencia

La base de datos utiliza PostgreSQL 17.

La persistencia se gestiona mediante Spring Data JPA e Hibernate.

Flyway controla las migraciones y mantiene la evolución del esquema de base de datos.

Las entidades empresariales incluyen una referencia a `business_id` para garantizar el aislamiento de los datos.

Los importes financieros utilizan `NUMERIC(12,2)` y las fechas de negocio utilizan `DATE`.

Las relaciones entre ventas y clientes aplican integridad referencial compuesta para impedir asociaciones entre empresas diferentes.

Los informes financieros no generan entidades persistentes adicionales. Sus resultados se calculan bajo demanda a partir de las ventas, gastos y categorías existentes.

## 10. API REST

La API se organiza mediante rutas versionadas bajo `/api/v1`.

### Autenticación

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/auth/me`
- `GET /api/v1/auth/me/businesses`

### Empresas

Los endpoints empresariales permiten consultar y gestionar la información de las empresas a las que pertenece el usuario.

### Clientes

- `POST /api/v1/customers`
- `GET /api/v1/customers`
- `GET /api/v1/customers/{id}`

### Membresías y equipo

Los endpoints de membresías permiten consultar los miembros de una empresa e incorporar usuarios existentes respetando los roles y las restricciones de acceso.

### Módulos

Los endpoints del módulo permiten consultar y modificar la configuración de módulos de una empresa, con las restricciones correspondientes al rol `OWNER`.

### Ventas

- `POST /api/v1/sales`
- `GET /api/v1/sales`
- `GET /api/v1/sales/{id}`
- `PATCH /api/v1/sales/{id}/cancel`

Las ventas pueden asociarse opcionalmente a un cliente de la misma empresa.

Solo las ventas con estado `COMPLETED` computan como ingresos.

### Gastos

- `POST /api/v1/expenses`
- `GET /api/v1/expenses`
- `GET /api/v1/expenses/{id}`

Los gastos deben estar asociados a una categoría existente.

### Dashboard

- `GET /api/v1/dashboard`
- `GET /api/v1/dashboard?from=YYYY-MM-DD&to=YYYY-MM-DD`

El dashboard devuelve los indicadores financieros y los datos diarios del periodo seleccionado.

Cuando se utilizan fechas personalizadas, ambas deben proporcionarse.

### Informes financieros

Los informes financieros se exponen mediante dos endpoints:

- `GET /api/v1/reports?from=YYYY-MM-DD&to=YYYY-MM-DD`
- `GET /api/v1/reports/export?from=YYYY-MM-DD&to=YYYY-MM-DD`

Ambos requieren las fechas `from` y `to`.

La fecha inicial no puede ser posterior a la fecha final.

El endpoint principal devuelve:

- Periodo consultado.
- Resumen financiero.
- Evolución mensual.
- Desglose de gastos por categoría.

El resumen financiero incluye ingresos, gastos, beneficio neto, ticket medio y número de ventas completadas.

La evolución mensual agrupa ingresos, gastos, beneficio y número de ventas por año y mes. También incluye los meses sin movimientos con valores cero.

El desglose por categoría proporciona el importe y el porcentaje que representa cada categoría sobre el total de gastos.

Los cálculos excluyen las ventas canceladas.

La exportación CSV contiene tres secciones:
1. Resumen financiero.
2. Evolución mensual.
3. Gastos por categoría.

El archivo se genera en UTF-8 con BOM para facilitar su apertura en aplicaciones de hojas de cálculo.

La generación del CSV aplica escape de comillas y protección frente a fórmulas potencialmente peligrosas en los valores exportados.

Todas las consultas se limitan a la empresa activa mediante el contexto empresarial validado.

## 11. Comunicación frontend-backend

La comunicación se realiza mediante Axios.

El cliente HTTP centralizado se encuentra en:

```text
frontend/src/lib/api.ts
```

Su responsabilidad incluye:
- Configuración de la URL base.
- Inclusión del token JWT.
- Inclusión de `X-Business-Id` en las peticiones empresariales.
- Tratamiento centralizado de errores HTTP.

La URL base se configura mediante la variable de entorno `VITE_API_URL`.

El frontend separa las llamadas HTTP de la lógica de presentación mediante servicios por funcionalidad.

Los componentes no deben implementar directamente la lógica de acceso a la API.

## 12. Gestión del dashboard en frontend

El dashboard consume el endpoint `/api/v1/dashboard`.

La página presenta indicadores financieros y gráficos basados en los datos recibidos del backend.

Permite visualizar:
- Ingresos.
- Gastos.
- Beneficio neto.
- Ticket medio.
- Número de ventas.
- Número de clientes.
- Evolución diaria de los movimientos financieros.

Los datos se muestran para la empresa activa y el periodo seleccionado.

### Informes financieros en frontend

La interfaz de informes consumirá `/api/v1/reports` y permitirá consultar los resultados financieros para un periodo determinado.

Los indicadores y gráficos se construirán a partir de la respuesta del backend.

La descarga del informe CSV utilizará `/api/v1/reports/export`, manteniendo los filtros temporales seleccionados.

El frontend no persistirá resultados agregados ni duplicará la lógica de cálculo financiero.

**Estado:** Integración frontend pendiente de desarrollo.

## 13. Gestión de propietarios

BizPulse garantiza que cada empresa mantenga al menos un usuario con rol `OWNER`.

El usuario que registra una empresa recibe automáticamente ese rol.

La arquitectura impide eliminar o degradar al último propietario de una empresa.

La validación se realiza en la capa de servicio mediante transacciones y protección frente a operaciones concurrentes.

La transferencia de propiedad queda fuera del alcance actual.

## 14. Calidad y pruebas

El backend utiliza pruebas unitarias y de integración para validar las reglas de negocio y el comportamiento de los endpoints.

Las pruebas de integración verifican, entre otros aspectos:

- Registro y autenticación.
- Autorización por roles.
- Aislamiento multiempresa.
- Gestión de clientes.
- Gestión de ventas.
- Cancelación de ventas.
- Gestión de gastos.
- Indicadores del dashboard.
- Gestión de módulos.
- Gestión de membresías.
- Informes financieros.
- Exportación CSV.

### Pruebas de Reports

El módulo de informes dispone de nueve pruebas de integración que verifican:

1. Resumen financiero para el periodo seleccionado.
2. Inclusión de meses sin movimientos.
3. Exclusión de ventas canceladas.
4. Agrupación de gastos por categoría.
5. Filtrado por fechas.
6. Aislamiento entre empresas.
7. Rechazo de peticiones con una sola fecha.
8. Rechazo de peticiones sin autenticación.
9. Exportación del informe en CSV.

**Resultado de la última ejecución específica de Reports:** 9 pruebas superadas, sin fallos ni errores.

Las 85 pruebas existentes habían superado la última ejecución completa anterior a la incorporación de Reports. La validación conjunta de las 94 pruebas queda pendiente de ejecutar.

## 15. Estado actual de la arquitectura

La arquitectura contempla los siguientes dominios funcionales:

### Backend
- Autenticación y autorización.
- Gestión de usuarios y empresas.
- Membresías y roles.
- Gestión de módulos.
- Gestión de clientes.
- Gestión de ventas.
- Gestión de gastos.
- Dashboard financiero.
- Informes financieros y exportación CSV.

El backend de Reports está implementado y dispone de pruebas de integración específicas.

### Frontend
- Autenticación.
- Dashboard.
- Gestión de clientes.
- Gestión de ventas.
- Gestión de gastos.
- Gestión de equipo.
- Configuración empresarial.

La interfaz de informes está contemplada en la estructura funcional del frontend y constituye la siguiente fase de integración.

## 16. Evolución futura

La arquitectura permite ampliar BizPulse mediante nuevos módulos y funcionalidades.

Las posibles evoluciones incluyen:

- Gestión de productos y líneas de venta.
- Inventario.
- Facturación.
- Suscripciones y planes.
- Transferencia de propiedad empresarial.
- Categorías de gastos personalizadas.
- Ampliación de informes y visualizaciones financieras.
- Pruebas automatizadas del frontend.
- Pruebas end-to-end.

Estas funcionalidades se incorporarán progresivamente, manteniendo el aislamiento multiempresa y la separación por dominios.