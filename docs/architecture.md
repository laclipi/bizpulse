# BizPulse — Arquitectura técnica

**Versión:** 2.6  
**Estado:** Aprobado

## 1. Visión del producto

BizPulse es una plataforma SaaS modular para pequeños negocios. Permite gestionar operaciones y consultar indicadores de negocio desde un único lugar.

Su arquitectura modular permite incorporar funcionalidades progresivamente y mantener el aislamiento de datos entre empresas.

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
- React Router
- Axios
- Recharts
- Lucide React

### Infraestructura
- Docker
- Docker Compose
- Git y GitHub

## 3. Arquitectura

Se utiliza un monolito modular con backend y frontend separados dentro de un monorepo.

```text
bizpulse/
├── backend/
├── frontend/
├── docs/
├── docker-compose.yml
└── README.md
```

El backend expone una API REST versionada bajo `/api/v1`. El frontend consume esta API mediante Axios y presenta las funcionalidades disponibles según la sesión y el contexto empresarial activo.

## 4. Organización del backend

Paquetes organizados por funcionalidad:

- `auth`
- `user`
- `business`
- `membership`
- `module`
- `customer`
- `sale`
- `expense`
- `dashboard`
- `reports`
- `common`

Cada módulo agrupa sus propias entidades, repositorios, servicios, DTOs y controladores cuando corresponde.

El módulo `reports` centraliza la generación de informes financieros. Reutiliza los datos de ventas y gastos existentes y proporciona agregaciones calculadas bajo demanda, sin introducir nuevas entidades persistentes.

## 5. Organización del frontend

El frontend sigue una organización por funcionalidades, separando las responsabilidades compartidas de los módulos de negocio.

Estructura principal:

```text
frontend/src/
├── components/
│   ├── layout/
│   └── ui/
├── features/
│   ├── auth/
│   │   ├── context/
│   │   ├── pages/
│   │   ├── services/
│   │   └── types/
│   ├── dashboard/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── services/
│   │   └── types/
│   ├── customers/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── services/
│   │   └── types/
│   ├── sales/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── services/
│   │   └── types/
│   ├── expenses/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── services/
│   │   └── types/
│   ├── reports/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── services/
│   │   └── types/
│   ├── team/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── services/
│   │   └── types/
│   └── settings/
│       ├── hooks/
│       ├── pages/
│       ├── services/
│       └── types/
├── lib/
├── App.tsx
└── main.tsx
```

Responsabilidades principales:

- `components`: componentes visuales y estructura compartida de la aplicación.
- `features`: funcionalidades organizadas por dominio.
- `lib`: configuración e infraestructura compartida del cliente.
- `App.tsx`: configuración de rutas y proveedores globales.

Los servicios encapsulan las llamadas HTTP, los tipos TypeScript representan los contratos de la API y los hooks gestionan la obtención y el estado de los datos.

### Módulo de clientes

El módulo `features/customers` implementa la gestión completa de clientes desde el frontend y consume la API REST de clientes.

Sus responsabilidades se distribuyen entre:

- `customer.types.ts`: contratos TypeScript para clientes y solicitudes de creación y actualización.
- `customerService.ts`: comunicación con los endpoints de clientes.
- `useCustomers.ts`: carga de clientes, gestión del estado y operaciones CRUD.
- `CustomersPage.tsx`: presentación del listado, búsqueda, formulario de creación y edición y acciones sobre los clientes.

La página permite:

- Consultar los clientes de la empresa activa.
- Buscar clientes por nombre, apellidos, correo electrónico o teléfono.
- Crear nuevos clientes.
- Editar los datos de clientes existentes.
- Eliminar clientes.
- Actualizar el estado local después de crear, modificar o eliminar un cliente.
- Mostrar estados de carga y errores de las operaciones.

Las operaciones están limitadas a la empresa activa. El frontend adapta el listado después de cada operación satisfactoria y el backend valida la pertenencia del cliente a la empresa antes de permitir su modificación o eliminación.

La ruta `/customers` está integrada en la configuración de navegación de la aplicación.

### Módulo de ventas

El módulo `features/sales` implementa la gestión de ventas desde el frontend y consume la API REST de ventas.

Sus responsabilidades se distribuyen entre:

- `sale.types.ts`: contratos TypeScript para ventas, estados y solicitudes de creación.
- `saleService.ts`: comunicación con los endpoints de ventas.
- `useSales.ts`: carga de ventas, gestión del estado, creación y cancelación.
- `SalesPage.tsx`: presentación del listado, indicadores, búsqueda, formulario de creación y detalles.

La página permite:

- Consultar las ventas de la empresa activa.
- Buscar ventas por cliente, estado, importe o fecha.
- Registrar una venta con cliente opcional.
- Consultar los detalles de una venta.
- Cancelar ventas que estén completadas.
- Actualizar el listado después de crear o cancelar una venta.
- Consultar los ingresos procedentes de ventas completadas y el número total de ventas.

El indicador de ingresos excluye las ventas canceladas. La cancelación no elimina el registro, sino que actualiza su estado a `CANCELLED`.

La ruta `/sales` está integrada en la configuración de navegación de la aplicación.

### Módulo de gastos

El módulo `features/expenses` implementa la gestión completa de gastos desde el frontend y consume la API REST de gastos y categorías.

Sus responsabilidades se distribuyen entre:

- `expense.types.ts`: contratos TypeScript para gastos, categorías y solicitudes de creación y actualización.
- `expenseService.ts`: comunicación con los endpoints de gastos y categorías.
- `useExpenses.ts`: carga de gastos y categorías, gestión del estado y operaciones CRUD.
- `ExpensesPage.tsx`: presentación del listado, indicadores, búsqueda, formulario de creación y edición, detalles y acciones sobre los gastos.

La página permite:

- Consultar los gastos de la empresa activa.
- Consultar el catálogo compartido de categorías.
- Buscar gastos por descripción, categoría, importe o fecha.
- Crear gastos asociados a una categoría existente.
- Consultar los detalles de un gasto seleccionado.
- Editar gastos existentes.
- Eliminar gastos.
- Actualizar el listado y los indicadores después de crear, modificar o eliminar un gasto.

Los indicadores muestran el importe total de los gastos y el número de registros cargados.

Las operaciones de modificación y eliminación están limitadas a la empresa activa. El backend comprueba la pertenencia del gasto antes de permitir cualquier modificación o eliminación.

La ruta `/expenses` está integrada en la configuración de rutas de la aplicación.

### Módulo de informes financieros

El módulo `features/reports` proporciona la interfaz de consulta de informes financieros y consume la API REST de Reports.

Sus responsabilidades se distribuyen entre:

- `report.types.ts`: contratos TypeScript para la respuesta de los informes y sus datos agregados.
- `reportService.ts`: comunicación con los endpoints de informes y exportación CSV.
- `useReport.ts`: gestión de filtros, carga de informes y estado de la exportación.
- `ReportsPage.tsx`: presentación de indicadores financieros, gráficos y controles de consulta.

La interfaz permite:

- Consultar los ingresos, gastos y beneficio neto del periodo seleccionado.
- Visualizar el ticket medio y el número de ventas completadas.
- Consultar la evolución financiera mensual.
- Visualizar el desglose de gastos por categoría.
- Filtrar los informes mediante fechas de inicio y fin.
- Descargar los informes en formato CSV.

Las visualizaciones utilizan Recharts y consumen los datos agregados proporcionados por el backend.

La ruta `/reports` se integra en la navegación de la aplicación.

### Módulo de gestión del equipo

El módulo `features/team` implementa la gestión de los miembros de la empresa activa desde el frontend.

Sus responsabilidades se distribuyen entre:

- `team.types.ts`: contratos TypeScript para miembros, roles y solicitudes de incorporación o modificación de roles.
- `teamService.ts`: comunicación con los endpoints de gestión de membresías.
- `useTeam.ts`: carga de miembros, gestión del estado y operaciones de incorporación, modificación de roles y eliminación.
- `TeamPage.tsx`: presentación del listado de miembros y de las acciones disponibles según los permisos del usuario.

La página permite:

- Consultar los miembros de la empresa activa.
- Incorporar usuarios existentes mediante su correo electrónico.
- Modificar los roles de otros miembros entre `ADMIN` y `EMPLOYEE`, cuando el usuario tiene permisos.
- Eliminar membresías de usuarios `ADMIN` y `EMPLOYEE`, cuando el usuario tiene permisos.
- Actualizar el listado después de realizar operaciones correctamente.
- Mostrar estados de carga y errores de las operaciones.

La ruta `/team` está protegida para usuarios autenticados y está integrada en el menú lateral de navegación.

#### Permisos en frontend

Las acciones visibles dependen del rol del usuario en la empresa activa:

- `OWNER`: puede consultar, incorporar miembros, modificar roles y eliminar membresías.
- `ADMIN`: puede consultar e incorporar miembros.
- `EMPLOYEE`: puede consultar los miembros.

El frontend adapta la interfaz a estos permisos, pero no constituye una frontera de seguridad. El backend vuelve a validar el rol y la empresa activa en cada operación.

#### Comunicación con el backend

El módulo utiliza la instancia compartida de Axios configurada en `lib/api.ts`.

Consume los siguientes endpoints:

- `GET /api/v1/businesses/members`
- `POST /api/v1/businesses/members`
- `PATCH /api/v1/businesses/members/{membershipId}/role`
- `DELETE /api/v1/businesses/members/{membershipId}`

La incorporación se realiza mediante el email de un usuario existente. El backend asigna el rol inicial `EMPLOYEE`.

La eliminación de una membresía no elimina la cuenta del usuario.

### Módulo de configuración empresarial

El módulo `features/settings` permite consultar y administrar la configuración de la empresa activa.

Sus responsabilidades se distribuyen entre:

- `settings.types.ts`: contratos TypeScript para los datos de empresa, módulos y solicitudes de actualización.
- `settingsService.ts`: comunicación con los endpoints de configuración empresarial y gestión de módulos.
- `useSettings.ts`: carga de información empresarial y módulos, gestión del estado y operaciones de actualización.
- `SettingsPage.tsx`: presentación de la información empresarial y de los controles de gestión de módulos.

La página permite:

- Consultar el nombre de la empresa activa.
- Actualizar el nombre de la empresa.
- Consultar los módulos disponibles.
- Visualizar el estado de cada módulo.
- Activar y desactivar módulos.
- Mostrar estados de carga, errores y confirmaciones de actualización.

La ruta `/settings` está integrada en la configuración de rutas y en el menú lateral de navegación.

#### Permisos en frontend

Las acciones disponibles dependen del rol del usuario en la empresa activa:

- `OWNER`: puede consultar y modificar la configuración empresarial y los módulos.
- `ADMIN`: puede consultar la configuración, sin modificarla.
- `EMPLOYEE`: puede consultar la configuración, sin modificarla.

El frontend adapta los controles a los permisos del usuario. La autorización definitiva corresponde siempre al backend.

#### Comunicación con el backend

El módulo utiliza la instancia compartida de Axios configurada en `lib/api.ts`.

Consume los siguientes endpoints:

- `GET /api/v1/businesses/{businessId}`
- `PATCH /api/v1/businesses/{businessId}`
- `GET /api/v1/businesses/{businessId}/modules`
- `PATCH /api/v1/businesses/{businessId}/modules/{moduleCode}`

Las operaciones de modificación requieren el rol `OWNER`.

## 6. Seguridad y autenticación

### Backend

- Spring Security y JWT.
- Contraseñas almacenadas mediante hash seguro.
- Roles asociados a cada membresía empresarial.
- Validación de permisos en el backend.
- API sin estado de sesión mediante `SessionCreationPolicy.STATELESS`.

Roles iniciales:

- `OWNER`
- `ADMIN`
- `EMPLOYEE`

### Frontend

La autenticación se centraliza mediante `AuthContext`, que proporciona el estado de sesión al conjunto de la aplicación.

Responsabilidades:

- Ejecutar el inicio de sesión.
- Recuperar los datos del usuario autenticado.
- Consultar las empresas asociadas al usuario.
- Mantener la empresa activa.
- Restaurar la sesión al recargar la aplicación.
- Gestionar el cierre de sesión.

El access token JWT se almacena en `localStorage` y se incorpora automáticamente a las peticiones HTTP mediante un interceptor de Axios:

```http
Authorization: Bearer <accessToken>
```

El identificador de la empresa activa se almacena mediante `activeBusinessId` y se envía en las peticiones empresariales:

```http
X-Business-Id: <businessId>
```

Las rutas privadas se protegen mediante la comprobación del estado de autenticación. Los usuarios sin sesión son redirigidos a `/login`.

La autenticación y la autorización definitivas siempre se validan en el backend. La protección de rutas del frontend no sustituye los controles de seguridad de la API.

## 7. Arquitectura multiempresa

Se utiliza PostgreSQL con una base de datos y un esquema compartidos.

Cada registro empresarial tiene un `business_id` cuando corresponde.

El backend comprueba la membresía del usuario y limita las operaciones al contexto empresarial activo.

La empresa activa se comunica al backend mediante el encabezado HTTP `X-Business-Id`.

El filtro de contexto empresarial comprueba que el usuario autenticado tiene una membresía válida en la empresa solicitada. Si no pertenece a ella, el acceso se rechaza.

El backend no confía únicamente en el identificador enviado por el frontend: todas las consultas empresariales deben quedar limitadas al contexto validado.

Los módulos de clientes, ventas, gastos, dashboard, informes, membresías y configuración empresarial aplican este aislamiento mediante el contexto empresarial validado.

La autorización se refuerza mediante comprobaciones específicas de rol en las operaciones restringidas.

## 8. Gestión de módulos

El catálogo de módulos es común para todas las empresas.

La entidad `BusinessModule` representa la relación entre una empresa y un módulo, permitiendo administrar su estado de forma independiente para cada empresa.

Los módulos iniciales disponibles son:

| Código | Nombre |
|---|---|
| `CUSTOMERS` | Clientes |
| `SALES` | Ventas |
| `EXPENSES` | Gastos |
| `DASHBOARD` | Dashboard |

Cada relación empresarial mantiene, entre otros datos:

- Identificador de la relación.
- Empresa asociada.
- Módulo asociado.
- Estado de activación.
- Fecha de activación.

La gestión de módulos se realiza por empresa:

- `GET /api/v1/businesses/{businessId}/modules`: consulta los módulos y su estado. Requiere pertenecer a la empresa.
- `PATCH /api/v1/businesses/{businessId}/modules/{moduleCode}`: activa o desactiva un módulo. Solo puede ejecutarlo un usuario con rol `OWNER`.

La activación registra la fecha `activatedAt`. Al desactivar un módulo, esta fecha se establece a `null`.

El backend valida la pertenencia a la empresa y los permisos antes de permitir cualquier modificación.

La disponibilidad de módulos se administra de manera independiente por empresa. La incorporación de nuevos módulos requiere implementar previamente su funcionalidad correspondiente.

## 9. Persistencia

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

- `RENT`
- `SALARIES`
- `SUPPLIES`
- `MARKETING`
- `TRANSPORT`
- `OTHER`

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

### Módulos empresariales

La entidad `BusinessModule` representa la activación de un módulo para una empresa.

La relación permite almacenar el estado de habilitación y la fecha de activación, manteniendo una configuración independiente para cada empresa.

El catálogo de módulos se mantiene separado de las asignaciones empresariales.

### Informes financieros

Los informes financieros no introducen nuevas tablas ni entidades persistentes.

El módulo `reports` reutiliza las entidades y tablas existentes:

- `sales`: fuente de los ingresos y métricas de ventas.
- `expenses`: fuente de los gastos.
- `expense_categories`: catálogo utilizado para agrupar los gastos por categoría.

Los informes se calculan bajo demanda mediante consultas agregadas y operaciones realizadas en el servicio de Reports.

Las métricas incluyen:

- Ingresos procedentes de ventas completadas.
- Número de ventas completadas.
- Ticket medio.
- Gastos totales.
- Beneficio neto.
- Evolución financiera mensual.
- Distribución de gastos por categoría.

Las ventas con estado `CANCELLED` quedan excluidas de los cálculos de ingresos y métricas de ventas.

Los resultados se devuelven mediante DTOs y no se almacenan en la base de datos. La exportación CSV utiliza los mismos cálculos que la respuesta JSON.

## 10. API REST

Prefijo general: `/api/v1`.

Los endpoints se organizan por recurso funcional.

### Autenticación y usuarios

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/auth/me`
- `GET /api/v1/auth/me/businesses`

Los endpoints de registro e inicio de sesión son públicos. Los endpoints de información del usuario requieren autenticación JWT.

### Empresas

- `GET /api/v1/businesses/{businessId}` — Consultar los datos de una empresa.
- `PATCH /api/v1/businesses/{businessId}` — Actualizar el nombre de una empresa.

#### Consulta de empresa

El endpoint requiere autenticación JWT y pertenecer a la empresa solicitada.

La respuesta incluye:

- `businessId`: identificador de la empresa.
- `businessName`: nombre de la empresa.

#### Actualización de empresa

El endpoint `PATCH /api/v1/businesses/{businessId}` permite modificar el nombre de la empresa.

Solo el rol `OWNER` puede ejecutar esta operación.

El cuerpo de la petición contiene:

- `name`: nuevo nombre de la empresa.

Reglas de validación:

- El nombre es obligatorio y no puede estar vacío.
- La longitud máxima es de 150 caracteres.
- El backend valida el rol y la pertenencia a la empresa antes de realizar la actualización.
- La operación se ejecuta dentro de una transacción.

Respuestas y errores:

- `200 OK`: datos de la empresa actualizados correctamente.
- `400 Bad Request`: nombre vacío o superior a 150 caracteres.
- `401 Unauthorized`: usuario no autenticado.
- `403 Forbidden`: el usuario no tiene rol `OWNER` o no está autorizado para modificar la empresa.
- `404 Not Found`: la empresa no existe.

### Clientes

### Clientes

Endpoints disponibles:

- `POST /api/v1/customers` — Crear un cliente.
- `GET /api/v1/customers` — Listar los clientes de la empresa activa.
- `GET /api/v1/customers/{customerId}` — Consultar un cliente.
- `PUT /api/v1/customers/{customerId}` — Actualizar un cliente.
- `DELETE /api/v1/customers/{customerId}` — Eliminar un cliente.

#### Creación y consulta

Las operaciones de creación y consulta están limitadas a la empresa activa. El backend valida el contexto empresarial y evita el acceso a clientes pertenecientes a otras empresas.

#### Actualización

El endpoint `PUT /api/v1/customers/{customerId}` permite actualizar los datos de un cliente existente.

El cuerpo de la petición contiene:

- `name`: nombre obligatorio.
- `surname`: apellidos opcionales.
- `email`: correo electrónico opcional con formato válido.
- `phone`: teléfono opcional.
- `address`: dirección opcional.
- `taxId`: identificación fiscal opcional.
- `notes`: notas adicionales opcionales.

Reglas de negocio:

- El nombre es obligatorio y tiene una longitud máxima de 120 caracteres.
- Los campos opcionales respetan sus límites de longitud.
- El correo electrónico, cuando se proporciona, debe tener un formato válido.
- El cliente debe pertenecer a la empresa activa.
- La fecha de actualización se mantiene mediante el mecanismo `@PreUpdate`.

Respuestas y errores:

- `200 OK`: cliente actualizado correctamente.
- `400 Bad Request`: datos inválidos.
- `401 Unauthorized`: usuario no autenticado.
- `404 Not Found`: cliente inexistente o perteneciente a otra empresa.

#### Eliminación

El endpoint `DELETE /api/v1/customers/{customerId}` permite eliminar un cliente de la empresa activa.

Reglas de negocio:

- El cliente debe pertenecer a la empresa activa.
- No se permite eliminar clientes pertenecientes a otras empresas.
- La operación se ejecuta dentro de una transacción.

Respuestas y errores:

- `204 No Content`: cliente eliminado correctamente.
- `401 Unauthorized`: usuario no autenticado.
- `404 Not Found`: cliente inexistente o perteneciente a otra empresa.

Todas las operaciones de gestión de clientes respetan el aislamiento multiempresa mediante el contexto empresarial validado.

#### Consulta de miembros

El endpoint requiere autenticación JWT y un contexto empresarial válido mediante `X-Business-Id`.

Los roles `OWNER`, `ADMIN` y `EMPLOYEE` pueden consultar el listado.

La respuesta incluye:

- `membershipId`: identificador de la membresía.
- `userId`: identificador del usuario.
- `name`: nombre del usuario.
- `email`: correo electrónico.
- `role`: rol dentro de la empresa.
- `joinedAt`: fecha de incorporación.

La consulta devuelve exclusivamente las membresías de la empresa activa. No expone información sensible, como las contraseñas de los usuarios.

#### Incorporación de miembros

El endpoint `POST /api/v1/businesses/members` permite incorporar a un usuario que ya tenga una cuenta en BizPulse.

El cuerpo de la petición contiene `email`, correspondiente al correo electrónico del usuario existente.

El backend normaliza el correo electrónico antes de buscar al usuario y comprueba que exista.

Reglas de autorización:

- `OWNER`: puede incorporar miembros.
- `ADMIN`: puede incorporar miembros.
- `EMPLOYEE`: no puede incorporar miembros.

El nuevo miembro recibe automáticamente el rol `EMPLOYEE`. No se permite seleccionar otro rol ni crear cuentas nuevas o enviar invitaciones.

Respuestas y errores:

- `201 Created`: miembro incorporado correctamente.
- `400 Bad Request`: email inválido o vacío.
- `401 Unauthorized`: usuario no autenticado.
- `403 Forbidden`: el usuario no tiene permisos.
- `404 Not Found`: no existe ningún usuario con el email indicado.
- `409 Conflict`: el usuario ya pertenece a la empresa activa.

#### Modificación de roles

El endpoint `PATCH /api/v1/businesses/members/{membershipId}/role` permite modificar el rol de un miembro de la empresa activa.

Solo el rol `OWNER` puede ejecutar esta operación.

El cuerpo de la petición contiene:

- `role`: nuevo rol solicitado (`ADMIN` o `EMPLOYEE`).

Reglas de negocio:

- `OWNER` puede cambiar el rol de otros miembros entre `ADMIN` y `EMPLOYEE`.
- `ADMIN` y `EMPLOYEE` no pueden modificar roles.
- No se permite modificar el rol de ninguna membresía `OWNER`.
- No se permite asignar el rol `OWNER` mediante esta operación.
- La membresía debe pertenecer a la empresa activa.

Respuestas y errores:

- `200 OK`: rol actualizado correctamente.
- `400 Bad Request`: rol inválido o intento de modificar/asignar `OWNER`.
- `401 Unauthorized`: usuario no autenticado.
- `403 Forbidden`: el usuario no tiene permisos.
- `404 Not Found`: la membresía no existe o pertenece a otra empresa.

#### Eliminación de miembros

El endpoint `DELETE /api/v1/businesses/members/{membershipId}` permite eliminar la membresía de un usuario en la empresa activa, sin eliminar su cuenta de usuario.

Solo el rol `OWNER` puede ejecutar esta operación.

Reglas de negocio:

- Solo se pueden eliminar membresías con rol `ADMIN` o `EMPLOYEE`.
- No se permite eliminar ninguna membresía `OWNER`, aunque existan otros propietarios.
- La membresía debe pertenecer a la empresa activa.
- La operación se ejecuta dentro de una transacción.
- Se elimina únicamente la relación entre el usuario y la empresa. La cuenta del usuario permanece intacta.

Respuestas y errores:

- `204 No Content`: membresía eliminada correctamente.
- `400 Bad Request`: se intenta eliminar una membresía `OWNER`.
- `401 Unauthorized`: usuario no autenticado.
- `403 Forbidden`: el usuario autenticado no tiene rol `OWNER`.
- `404 Not Found`: la membresía no existe o pertenece a otra empresa.

### Módulos empresariales

Endpoints disponibles:

- `GET /api/v1/businesses/{businessId}/modules`
- `PATCH /api/v1/businesses/{businessId}/modules/{moduleCode}`

#### Consulta de módulos

El endpoint `GET /api/v1/businesses/{businessId}/modules` devuelve el catálogo de módulos y su estado para la empresa solicitada.

Requiere autenticación y pertenencia a la empresa.

La respuesta contiene:

- `id`: identificador de la relación empresarial.
- `code`: código del módulo.
- `name`: nombre del módulo.
- `description`: descripción.
- `enabled`: estado de activación.
- `activatedAt`: fecha de activación, o `null` cuando está deshabilitado.

#### Actualización del estado

El endpoint `PATCH /api/v1/businesses/{businessId}/modules/{moduleCode}` permite activar o desactivar un módulo.

Solo puede ejecutarlo un usuario con rol `OWNER`.

El cuerpo de la petición contiene:

- `enabled`: valor booleano que indica el nuevo estado.

Reglas de negocio:

- El módulo debe existir en el catálogo.
- La relación entre empresa y módulo debe existir.
- El usuario debe pertenecer a la empresa solicitada.
- Solo `OWNER` puede modificar el estado.
- La activación establece `activatedAt`.
- La desactivación establece `activatedAt` a `null`.

Las modificaciones se realizan dentro de una transacción.

### Ventas

- `POST /api/v1/sales` — Crear una venta.
- `GET /api/v1/sales` — Listar las ventas de la empresa activa.
- `GET /api/v1/sales/{saleId}` — Consultar una venta.
- `PATCH /api/v1/sales/{saleId}/cancel` — Cancelar una venta.

La creación recibe:

- `customerId`: identificador opcional del cliente.
- `amount`: importe obligatorio y positivo.
- `saleDate`: fecha obligatoria de la venta.

La respuesta de venta contiene el identificador, cliente asociado, nombre del cliente, importe, fecha, estado y fecha de creación.

Las ventas pueden asociarse opcionalmente a un cliente de la misma empresa.

Los estados iniciales contemplados son:

- `COMPLETED`
- `CANCELLED`

La cancelación conserva el registro de la venta y modifica su estado, sin eliminar físicamente los datos.

### Gastos

- `POST /api/v1/expenses` — Crear un gasto.
- `GET /api/v1/expenses` — Listar los gastos de la empresa activa.
- `GET /api/v1/expenses/{expenseId}` — Consultar un gasto.
- `PUT /api/v1/expenses/{expenseId}` — Actualizar un gasto.
- `DELETE /api/v1/expenses/{expenseId}` — Eliminar un gasto.
- `GET /api/v1/expense-categories` — Consultar el catálogo compartido de categorías.

#### Creación y consulta

Cada gasto debe estar asociado a una categoría existente y a la empresa activa.

Los importes deben ser mayores que cero y las fechas y descripciones son obligatorias.

#### Actualización

El endpoint `PUT /api/v1/expenses/{expenseId}` permite actualizar los datos de un gasto existente.

El cuerpo de la petición contiene:

- `categoryId`: identificador de la categoría.
- `description`: descripción obligatoria.
- `amount`: importe positivo.
- `expenseDate`: fecha del gasto.

El gasto debe pertenecer a la empresa activa y la categoría debe existir.

Respuestas y errores:

- `200 OK`: gasto actualizado correctamente.
- `400 Bad Request`: datos inválidos.
- `401 Unauthorized`: usuario no autenticado.
- `404 Not Found`: gasto inexistente o perteneciente a otra empresa, o categoría inexistente.

#### Eliminación

El endpoint `DELETE /api/v1/expenses/{expenseId}` permite eliminar un gasto de la empresa activa.

La operación se ejecuta dentro de una transacción y no permite eliminar gastos pertenecientes a otras empresas.

Respuestas y errores:

- `204 No Content`: gasto eliminado correctamente.
- `401 Unauthorized`: usuario no autenticado.
- `404 Not Found`: gasto inexistente o perteneciente a otra empresa.

Todas las operaciones de gestión de gastos respetan el aislamiento multiempresa mediante el contexto empresarial validado.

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

La respuesta organiza la información en los siguientes campos:

- `from`: fecha inicial del periodo.
- `to`: fecha final del periodo.
- `summary`: objeto con los indicadores agregados.
- `dailyData`: colección con los datos financieros diarios.

Los cálculos financieros utilizan `BigDecimal` y se realizan mediante consultas agregadas a la base de datos. Los resultados no se almacenan: se calculan bajo demanda.

Las ventas canceladas quedan excluidas de los indicadores financieros. El número total de clientes corresponde a toda la empresa, independientemente del periodo seleccionado.

Toda la información financiera queda limitada a la empresa activa mediante el contexto empresarial validado.

### Informes financieros

- `GET /api/v1/reports` — Consultar los informes financieros de la empresa activa.
- `GET /api/v1/reports/export` — Exportar los informes financieros en formato CSV.

Ambos endpoints requieren autenticación, un contexto empresarial activo mediante `X-Business-Id` y los parámetros obligatorios `from` y `to`, con formato `YYYY-MM-DD`.

La fecha inicial no puede ser posterior a la fecha final.

#### Respuesta de informes

El endpoint `GET /api/v1/reports` devuelve un objeto con los siguientes campos:

- `from`: fecha inicial del periodo.
- `to`: fecha final del periodo.
- `summary`: resumen financiero agregado.
- `monthlyData`: evolución financiera mensual.
- `expensesByCategory`: desglose de gastos por categoría.

El objeto `summary` contiene:

- `totalRevenue`: ingresos procedentes de ventas completadas.
- `totalExpenses`: gastos totales del periodo.
- `netProfit`: ingresos menos gastos.
- `averageTicket`: importe medio de las ventas completadas.
- `totalSales`: número de ventas completadas.

Las ventas canceladas quedan excluidas de los ingresos, del número de ventas y del ticket medio.

#### Evolución mensual

La colección `monthlyData` contiene los siguientes datos para cada mes:

- `year`: año.
- `month`: mes.
- `revenue`: ingresos.
- `expenses`: gastos.
- `netProfit`: beneficio neto.
- `totalSales`: número de ventas completadas.

Los meses sin movimientos se incluyen con valores cero para mantener una secuencia temporal completa.

#### Gastos por categoría

La colección `expensesByCategory` agrupa los gastos del periodo y contiene:

- `category`: nombre de la categoría.
- `amount`: importe acumulado.
- `percentage`: porcentaje sobre el total de gastos.

Las categorías se ordenan por importe descendente.

#### Exportación CSV

El endpoint `GET /api/v1/reports/export` devuelve un archivo CSV descargable con tres secciones:

1. Resumen financiero.
2. Evolución financiera mensual.
3. Gastos por categoría.

El archivo se entrega con codificación UTF-8 y nombre `bizpulse-reports.csv`.

La exportación reutiliza los cálculos del informe JSON y no almacena resultados en la base de datos.

Los campos CSV se escapan correctamente y se aplica sanitización a valores que podrían interpretarse como fórmulas en aplicaciones de hojas de cálculo.

#### Validación y aislamiento

- Los parámetros `from` y `to` son obligatorios.
- La fecha inicial no puede ser posterior a la fecha final.
- Todas las consultas se limitan a la empresa activa.
- Las ventas canceladas no se incluyen en las métricas de ventas.
- Los cálculos financieros utilizan `BigDecimal`.
- Los resultados se calculan bajo demanda y no se persisten.

## 11. Comunicación frontend-backend

El frontend utiliza Axios como cliente HTTP centralizado.

La configuración compartida se encuentra en `src/lib/api.ts` y contempla:

- URL base configurable mediante `VITE_API_URL`.
- Tiempo de espera de las peticiones.
- Envío automático del JWT.
- Envío de `X-Business-Id` en las peticiones empresariales.
- Exclusión de los endpoints de autenticación del encabezado empresarial.

Los módulos de frontend reutilizan esta instancia de Axios para mantener una configuración HTTP común y evitar duplicar interceptores o lógica de autenticación.

### Configuración CORS

El backend permite las peticiones del entorno de desarrollo frontend desde:

- `http://localhost:5173`
- `http://localhost:5174`

Se habilitan los métodos HTTP:

- GET
- POST
- PUT
- PATCH
- DELETE
- OPTIONS

Y los encabezados:

- Authorization
- Content-Type
- X-Business-Id

La configuración CORS se aplica a `/api/**`. Las peticiones OPTIONS se permiten para facilitar las solicitudes preflight del navegador.

La configuración actual está orientada al entorno de desarrollo. Los orígenes permitidos deberán adaptarse al entorno de despliegue.

## 12. Gestión del dashboard y los informes en frontend

### Dashboard

El módulo `features/dashboard` separa las responsabilidades:

- `dashboardService.ts`: comunicación con el endpoint del dashboard.
- `dashboard.types.ts`: contratos TypeScript de la respuesta.
- `useDashboard.ts`: carga y gestión del estado de los datos.
- `DashboardPage.tsx`: presentación de los indicadores y gráficos.

La página consume la respuesta del backend respetando su estructura anidada: los indicadores se obtienen de `summary` y la serie temporal de `dailyData`.

La visualización utiliza Recharts.

### Reports

El módulo `features/reports` separa las responsabilidades:

- `reportService.ts`: comunicación con los endpoints de informes y exportación CSV.
- `report.types.ts`: contratos TypeScript de los datos financieros.
- `useReport.ts`: gestión de filtros, carga de datos y estado de exportación.
- `ReportsPage.tsx`: presentación de indicadores, gráficos y controles de consulta.

La interfaz consume `GET /api/v1/reports` para recuperar los datos financieros agregados.

Los indicadores se obtienen de `summary`, la evolución mensual de `monthlyData` y el desglose de gastos de `expensesByCategory`.

La visualización utiliza Recharts para representar la evolución financiera y la distribución de gastos por categoría.

Los filtros de fechas permiten consultar distintos periodos. La descarga CSV utiliza `GET /api/v1/reports/export` y obtiene el archivo generado por el backend.

Ambos módulos utilizan la instancia compartida de Axios y respetan el contexto empresarial activo.

## 13. Gestión de propietarios

Al crear una empresa, el usuario creador recibe automáticamente el rol `OWNER`.

Toda empresa deberá tener al menos un propietario.

Las operaciones actuales de modificación de roles y eliminación de miembros no permiten modificar ni eliminar ninguna membresía con rol `OWNER`, independientemente de que existan otros propietarios.

Esta restricción se aplica tanto a la modificación de roles como a la eliminación de membresías:

- No se permite degradar a un `OWNER`.
- No se permite eliminar a un `OWNER`.
- No se permite asignar el rol `OWNER` mediante la operación de modificación de roles.

La transferencia de propiedad y la gestión de cambios de propietario quedan fuera del alcance de las funcionalidades actuales y se abordarán mediante una operación específica en el futuro.

## 14. Calidad

### Backend — Implementado

El proyecto dispone de pruebas unitarias y de integración para:

- Autenticación y registro.
- Autorización mediante Spring Security y JWT.
- Aislamiento multiempresa.
- Validación de datos de entrada.
- Gestión de clientes.
- Creación, consulta y listado de ventas.
- Cancelación de ventas.
- Asociación de clientes y ventas dentro de la misma empresa.
- Creación, consulta y listado de gastos.
- Actualización y eliminación de gastos.
- Catálogo de categorías de gastos.
- Validación de importes, categorías y datos de actualización.
- Aislamiento multiempresa para gastos, incluida su actualización y eliminación.
- Gestión centralizada de errores mediante `GlobalExceptionHandler`.
- Endpoint de dashboard.
- Cálculos financieros, exclusión de ventas canceladas y filtros por fechas.
- Aislamiento multiempresa y validación de parámetros temporales del dashboard.
- Listado de miembros, acceso según los tres roles y aislamiento multiempresa.
- Incorporación de miembros existentes por email.
- Autorización para consulta, incorporación y modificación de roles.
- Promoción de `EMPLOYEE` a `ADMIN` y degradación de `ADMIN` a `EMPLOYEE`.
- Rechazo de modificación y asignación del rol `OWNER`.
- Aislamiento multiempresa en la modificación de roles.
- Eliminación de membresías con rol `ADMIN` y `EMPLOYEE`.
- Protección de membresías `OWNER`.
- Aislamiento multiempresa en la eliminación de membresías.
- Consulta y actualización de datos de empresa.
- Validación del nombre de empresa y sus límites de longitud.
- Autorización para impedir actualizaciones por parte de `ADMIN` y `EMPLOYEE`.
- Consulta y modificación de módulos por empresa.
- Autorización y aislamiento multiempresa en la gestión de módulos.
- Cálculos del resumen financiero de Reports.
- Inclusión de meses sin movimientos en la evolución mensual.
- Exclusión de ventas canceladas en los informes.
- Agrupación de gastos por categoría.
- Filtrado de informes por fechas.
- Aislamiento multiempresa en los informes.
- Validación de parámetros temporales y autenticación.
- Exportación CSV.
- Actualización de clientes.
- Validación de los datos de actualización de clientes.
- Eliminación de clientes.
- Aislamiento multiempresa en actualización y eliminación de clientes.

**Estado de las pruebas de Reports:**

- 9 pruebas de integración específicas ejecutadas correctamente.
- 0 fallos.
- 0 errores.

**Estado de las pruebas de gastos (F18):**

- 16 pruebas de integración específicas ejecutadas correctamente.
- 0 fallos.
- 0 errores.

**Estado de la suite completa:**

- 105 pruebas ejecutadas correctamente.
- 0 fallos.
- 0 errores.
- 0 pruebas omitidas.
- BUILD SUCCESS.

```cmd
mvnw.cmd test
```

### Frontend — Implementado

Se ha validado el build de producción con TypeScript y Vite y la integración funcional de los módulos con el backend.

Funcionalidades implementadas:

- Integración del flujo de inicio de sesión.
- Gestión global de sesión y restauración de autenticación.
- Protección de rutas privadas.
- Integración con los endpoints de usuario y empresas.
- Comunicación autenticada con el backend.
- Integración del dashboard con datos reales.
- Listado y búsqueda de clientes.
- Creación de clientes.
- Edición de clientes existentes.
- Eliminación de clientes con confirmación previa.
- Actualización del listado después de crear, modificar o eliminar clientes.
- Gestión de estados de carga y errores en las operaciones CRUD.
- Listado y búsqueda de ventas.
- Creación de ventas con asociación opcional de clientes.
- Consulta de detalles de ventas.
- Cancelación de ventas completadas.
- Actualización de los indicadores de ingresos y número de ventas tras las operaciones.
- Listado y búsqueda de gastos.
- Consulta del catálogo de categorías.
- Creación de gastos.
- Consulta de detalles de gastos.
- Edición de gastos existentes.
- Eliminación de gastos.
- Actualización del listado y los indicadores de gastos tras las operaciones.
- Listado de miembros de la empresa activa.
- Incorporación de usuarios existentes mediante email.
- Modificación de roles entre `ADMIN` y `EMPLOYEE`.
- Eliminación de membresías `ADMIN` y `EMPLOYEE`.
- Presentación de acciones según los permisos del rol.
- Consulta de información de la empresa activa.
- Actualización del nombre de la empresa.
- Consulta de módulos disponibles.
- Activación y desactivación de módulos según permisos.
- Interfaz de informes financieros.
- Indicadores financieros y visualizaciones de evolución mensual y gastos por categoría.
- Filtros de fechas.
- Integración de la descarga de informes en CSV.

**Validaciones de Reports:**

- Build de producción satisfactorio mediante `npm run build`.
- Consulta de informes financieros desde el frontend.
- Visualización de indicadores y gráficos.
- Aplicación de filtros por fechas.
- Exportación y descarga funcional del informe en CSV.

**Validaciones realizadas:**

- Build de producción satisfactorio después de integrar los módulos de clientes, ventas, gastos y equipo.
- Inicio de sesión funcional desde el navegador.
- Recuperación de los datos del usuario y de sus empresas.
- Navegación entre las distintas funcionalidades.
- Integración de los módulos con los endpoints correspondientes.
- Verificación funcional de la configuración empresarial.
- Actualización del nombre de la empresa desde la interfaz.
- Activación y desactivación de los módulos desde la interfaz.
- Restricción visual de las acciones según el rol del usuario.
- Creación de clientes desde el navegador.
- Edición de datos de clientes y comprobación de su persistencia tras recargar la página.
- Eliminación de clientes y comprobación de su desaparición del listado.
- Creación de gastos desde el navegador.
- Consulta de detalles de gastos.
- Edición de gastos y comprobación de su actualización.
- Eliminación de gastos y comprobación de su desaparición del listado.

**Build de producción:** validado correctamente mediante `npm run build`.

Las pruebas automatizadas específicas del frontend están pendientes de ampliación. La validación actual incluye el build de producción y comprobaciones funcionales de las principales operaciones desde el navegador.

## 15. Estado de la arquitectura

BizPulse mantiene una arquitectura de monolito modular dentro de un monorepo.

Las funcionalidades actualmente integradas son:

- Autenticación y contexto empresarial.
- Gestión completa de clientes (CRUD).
- Gestión de ventas.
- Gestión completa de gastos (CRUD).
- Dashboard financiero.
- Informes financieros.
- Gestión de miembros y roles.
- Configuración empresarial.
- Gestión de módulos por empresa.

El backend dispone de pruebas automatizadas para los principales casos de uso, reglas de negocio, permisos y aislamiento multiempresa.

El módulo Reports proporciona agregaciones financieras bajo demanda, evolución mensual, desglose de gastos por categoría y exportación CSV. Reutiliza las entidades de ventas y gastos existentes, sin añadir tablas de informes.

El frontend consume los servicios del backend mediante una configuración HTTP compartida y organiza las funcionalidades por dominio.

La configuración empresarial permite administrar el nombre de la empresa y el estado de sus módulos. Las operaciones de modificación están restringidas al propietario de la empresa.

La arquitectura está preparada para incorporar nuevas funcionalidades manteniendo la separación de responsabilidades y el aislamiento de datos entre empresas.

## 16. Evolución futura

Las siguientes funcionalidades quedan fuera del alcance actual y podrán incorporarse progresivamente:

- Inventario y control de existencias.
- Facturación.
- Gestión de suscripciones.
- Transferencia de propiedad empresarial.
- Ampliación de las pruebas automatizadas del frontend.
- Pruebas end-to-end de los principales flujos de usuario.
- Mejoras adicionales en las visualizaciones e informes financieros.

Las nuevas funcionalidades deberán respetar la arquitectura modular, los mecanismos de autorización y el aislamiento multiempresa existentes.