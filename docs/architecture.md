# BizPulse — Arquitectura técnica

**Versión:** 1.9  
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
│   └── expenses/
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

El módulo `features/customers` implementa la gestión de clientes desde el frontend.

Sus responsabilidades se distribuyen entre:

- `customer.types.ts`: contratos TypeScript para clientes y solicitudes de creación.
- `customerService.ts`: comunicación con los endpoints de clientes.
- `useCustomers.ts`: carga, gestión del estado y creación de clientes.
- `CustomersPage.tsx`: presentación del listado, búsqueda y formulario de creación.

La página permite:

- Consultar los clientes de la empresa activa.
- Buscar clientes por nombre, apellidos, correo electrónico o teléfono.
- Crear nuevos clientes.
- Actualizar el listado local después de una creación satisfactoria.

La edición y eliminación de clientes no están disponibles en esta versión, ya que el backend todavía no expone esas operaciones.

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

El módulo `features/expenses` implementa la gestión de gastos desde el frontend y consume la API REST de gastos y categorías.

Sus responsabilidades se distribuyen entre:

- `expense.types.ts`: contratos TypeScript para gastos, categorías y solicitudes de creación.
- `expenseService.ts`: comunicación con los endpoints de gastos y categorías.
- `useExpenses.ts`: carga de gastos y categorías, gestión del estado y creación de gastos.
- `ExpensesPage.tsx`: presentación del listado, indicadores, búsqueda, formulario de creación y detalles.

La página permite:

- Consultar los gastos de la empresa activa.
- Consultar el catálogo compartido de categorías.
- Buscar gastos por descripción, categoría, importe o fecha.
- Crear gastos asociados a una categoría existente.
- Consultar los detalles de un gasto seleccionado.
- Actualizar el listado y los indicadores después de crear un gasto.

Los indicadores muestran el importe total de los gastos y el número de registros cargados.

La edición y eliminación de gastos no están disponibles en esta versión.

La ruta `/expenses` está integrada en la configuración de rutas de la aplicación.

### Módulo de membresías

El módulo `membership` gestiona las relaciones entre usuarios y empresas, así como la administración de los miembros de cada empresa.

Las operaciones disponibles son:

- Consulta de los miembros de la empresa activa.
- Incorporación de usuarios existentes mediante su correo electrónico.
- Modificación del rol de los miembros por parte del propietario de la empresa.
- Eliminación de membresías de usuarios por parte del propietario de la empresa.

Sus responsabilidades se distribuyen entre:

- `BusinessMembershipController`: expone los endpoints de consulta, incorporación, modificación de roles y eliminación de membresías.
- `BusinessMembershipService`: gestiona las operaciones sobre las membresías utilizando el contexto empresarial activo.
- `BusinessMembershipRepository`: proporciona consultas de membresías limitadas por identificador de empresa.
- `MembershipResponse`: DTO de respuesta con los datos públicos de cada membresía.
- `AddMemberRequest`: DTO de entrada para incorporar un usuario existente mediante su email.
- `UpdateMemberRoleRequest`: DTO de entrada para solicitar un cambio de rol.

Todas las operaciones utilizan el `BusinessContext` validado por el backend. No aceptan un identificador de empresa proporcionado por el cliente como criterio de autorización.

#### Consulta de miembros

Los roles `OWNER`, `ADMIN` y `EMPLOYEE` pueden consultar los miembros de la empresa activa.

#### Incorporación de miembros

Los roles `OWNER` y `ADMIN` pueden incorporar usuarios que ya tengan una cuenta en BizPulse. El usuario debe existir previamente y recibe automáticamente el rol `EMPLOYEE`.

La aplicación normaliza el correo electrónico y comprueba que no exista ya una membresía para ese usuario y empresa. La restricción única de base de datos protege también frente a duplicados concurrentes.

#### Modificación de roles

El rol `OWNER` puede modificar el rol de otros miembros de su empresa entre `ADMIN` y `EMPLOYEE`.

Restricciones:

- `OWNER`: puede modificar los roles de otros miembros.
- `ADMIN`: no puede modificar roles.
- `EMPLOYEE`: no puede modificar roles.
- No se permite modificar el rol de ningún miembro `OWNER`.
- No se permite asignar el rol `OWNER` mediante esta operación.

La modificación se realiza sobre una membresía perteneciente a la empresa activa. Si la membresía no pertenece a esa empresa, la API responde con `404 Not Found`.

#### Eliminación de miembros

El rol `OWNER` puede eliminar las membresías de usuarios con rol `ADMIN` o `EMPLOYEE` de su empresa.

Restricciones:

- `OWNER`: puede eliminar membresías de `ADMIN` y `EMPLOYEE`.
- `ADMIN`: no puede eliminar miembros.
- `EMPLOYEE`: no puede eliminar miembros.
- No se permite eliminar ninguna membresía con rol `OWNER`.
- La membresía debe pertenecer a la empresa activa.

La operación elimina únicamente la relación entre el usuario y la empresa. La cuenta del usuario permanece en BizPulse y puede seguir perteneciendo a otras empresas.

La eliminación se ejecuta dentro de una transacción. Si la membresía no pertenece a la empresa activa, la API responde con `404 Not Found`. Los intentos de eliminar un `OWNER` responden con `400 Bad Request`.

La transferencia de propiedad y la gestión de cambios de propietario quedan fuera del alcance de esta funcionalidad.

## 6. Seguridad y autenticación

### Backend

- Spring Security y JWT.
- Contraseñas almacenadas mediante hash seguro.
- Roles asociados a cada membresía empresarial.
- Validación de permisos en el backend.
- API sin estado de sesión mediante `SessionCreationPolicy.STATELESS`.

Roles iniciales:

- OWNER
- ADMIN
- EMPLOYEE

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

Cada registro empresarial tendrá un `business_id`.

El backend comprobará la membresía del usuario y limitará todas las consultas a la empresa activa.

Las restricciones de base de datos impedirán referencias entre registros de empresas diferentes.

La empresa activa se comunica al backend mediante el encabezado HTTP `X-Business-Id`.

El filtro de contexto empresarial comprueba que el usuario autenticado tiene una membresía válida en la empresa solicitada. Si no pertenece a ella, el acceso se rechaza.

El backend no confía únicamente en el identificador enviado por el frontend: todas las consultas empresariales deben quedar limitadas al contexto validado.

Los módulos de clientes, ventas, gastos y dashboard aplican este aislamiento mediante consultas limitadas por el identificador de la empresa activa.

## 8. Gestión de módulos

El catálogo de módulos será común.

La entidad `BusinessModule` permitirá activar o desactivar módulos por empresa.

Las funcionalidades futuras podrán mostrarse como «Próximamente», pero no estarán activables hasta su implementación.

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

## 10. API REST

Prefijo general: `/api/v1`.

Los endpoints se organizan por recurso funcional.

### Autenticación y usuarios

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/auth/me`
- `GET /api/v1/auth/me/businesses`

Los endpoints de registro e inicio de sesión son públicos. Los endpoints de información del usuario requieren autenticación JWT.

### Clientes

- `POST /api/v1/customers` — Crear un cliente.
- `GET /api/v1/customers` — Listar los clientes de la empresa activa.
- `GET /api/v1/customers/{customerId}` — Consultar un cliente.

Las operaciones de consulta y creación están limitadas a la empresa activa. El backend valida el contexto empresarial y evita el acceso a clientes pertenecientes a otras empresas.

La API actual no contempla endpoints de edición ni eliminación de clientes.

### Membresías y equipo

Endpoints disponibles:

- `GET /api/v1/businesses/members`
- `POST /api/v1/businesses/members`
- `PATCH /api/v1/businesses/members/{membershipId}/role`
- `DELETE /api/v1/businesses/members/{membershipId}`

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

La respuesta organiza la información en los siguientes campos:

- `from`: fecha inicial del periodo.
- `to`: fecha final del periodo.
- `summary`: objeto con los indicadores agregados.
- `dailyData`: colección con los datos financieros diarios.

Los cálculos financieros utilizan `BigDecimal` y se realizan mediante consultas agregadas a la base de datos. Los resultados no se almacenan: se calculan bajo demanda.

Las ventas canceladas quedan excluidas de los indicadores financieros. El número total de clientes corresponde a toda la empresa, independientemente del periodo seleccionado.

Toda la información financiera queda limitada a la empresa activa mediante el contexto empresarial validado.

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

## 12. Gestión del dashboard en frontend

El módulo `features/dashboard` separa las responsabilidades:

- `dashboardService.ts`: comunicación con el endpoint del dashboard.
- `dashboard.types.ts`: contratos TypeScript de la respuesta.
- `useDashboard.ts`: carga y gestión del estado de los datos.
- `DashboardPage.tsx`: presentación de los indicadores y gráficos.

La página consume la respuesta del backend respetando su estructura anidada: los indicadores se obtienen de `summary` y la serie temporal de `dailyData`.

La visualización utiliza Recharts.

## 13. Gestión de propietarios

Al crear una empresa, el usuario creador recibirá automáticamente el rol `OWNER`.

Toda empresa deberá tener al menos un propietario.

Las operaciones actuales de modificación de roles y eliminación de miembros no permiten modificar ni eliminar ninguna membresía con rol `OWNER`, independientemente de que existan otros propietarios.

Esta restricción se aplica tanto a la modificación de roles como a la eliminación de membresías:

- No se permite degradar a un `OWNER`.
- No se permite eliminar a un `OWNER`.
- No se permite asignar el rol `OWNER` mediante la operación de modificación de roles.

La transferencia de propiedad y la gestión de cambios de propietario quedan fuera del alcance de las funcionalidades actuales y se abordarán mediante una operación específica en el futuro.

## 14. Calidad

### Backend — Implementado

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
- Pruebas de integración del listado de miembros, acceso según los tres roles y aislamiento multiempresa.
- Pruebas de integración de incorporación de miembros existentes por email.
- Pruebas de autorización para consulta, incorporación y modificación de roles.
- Pruebas de promoción de EMPLOYEE a ADMIN y degradación de ADMIN a EMPLOYEE.
- Pruebas de rechazo de modificación y asignación del rol OWNER.
- Pruebas de aislamiento multiempresa en la modificación de roles.
- Pruebas de eliminación de membresías con rol ADMIN y EMPLOYEE.
- Pruebas de autorización para impedir eliminaciones por parte de ADMIN y EMPLOYEE.
- Pruebas de protección de membresías OWNER.
- Pruebas de aislamiento multiempresa en la eliminación de membresías.

**Estado de la suite backend:**

- 73 pruebas automatizadas superadas.
- 0 fallos.
- 0 errores.

### Frontend — Implementado

- Build de producción con TypeScript y Vite.
- Integración del flujo de inicio de sesión.
- Gestión global de sesión y restauración de autenticación.
- Protección de rutas privadas.
- Integración con los endpoints de usuario y empresas.
- Comunicación autenticada con el backend.
- Integración del dashboard con datos reales.
- Integración del módulo Customers con la API.
- Listado y búsqueda de clientes.
- Creación de clientes y actualización del listado tras guardar.
- Integración del módulo Sales con la API.
- Listado y búsqueda de ventas.
- Creación de ventas con asociación opcional de clientes.
- Consulta de detalles de ventas.
- Cancelación de ventas completadas.
- Actualización de los indicadores de ingresos y número de ventas tras las operaciones.
- Integración del módulo Expenses con la API.
- Listado y búsqueda de gastos.
- Consulta del catálogo de categorías.
- Creación de gastos y actualización del listado tras guardar.
- Visualización de detalles de gastos.
- Actualización de los indicadores de gastos y número de registros tras la creación.
- Integración de las rutas `/customers`, `/sales` y `/expenses` en la aplicación.
- Equipo: consulta de miembros de la empresa activa.

**Validaciones realizadas:**

- Build de producción satisfactorio después de integrar Customers.
- Build de producción satisfactorio después de integrar Sales.
- Build de producción satisfactorio después de integrar Expenses.
- Inicio de sesión funcional desde el navegador.
- Recuperación de los datos del usuario y sus empresas.
- Carga y creación de clientes comprobadas desde la interfaz.
- Carga de ventas reales desde el backend.
- Creación de una venta comprobada desde la interfaz.
- Cancelación de una venta comprobada desde la interfaz.
- Verificación de que las ventas canceladas no se incluyen en los ingresos mostrados.
- Carga de gastos y categorías comprobada desde el navegador.
- Creación de gastos comprobada desde la interfaz.
- Búsqueda y visualización de detalles de gastos comprobadas desde la interfaz.

### Pendiente de ampliar

- Pruebas unitarias y de integración del frontend.
- Pruebas de interacción de autenticación y navegación.
- Pruebas de integridad de base de datos para los módulos futuros.
- Ampliación de las pruebas de concurrencia y autorización según evolucionen las funcionalidades.

## 15. Alcance del MVP

Incluido:

- Autenticación.
- Empresas y membresías.
- Roles.
- Activación de módulos.
- Clientes: consulta, búsqueda y creación.
- Ventas: consulta, búsqueda, creación, detalle y cancelación.
- Gastos: consulta, búsqueda, creación y detalle.
- Categorías de gastos predefinidas.
- Dashboard y filtros temporales.
- Inicio de sesión en frontend.
- Rutas protegidas.
- Dashboard frontend conectado a datos reales.
- Módulo Customers frontend conectado a datos reales.
- Módulo Sales frontend conectado a datos reales.
- Módulo Expenses frontend conectado a datos reales.
- Gestión de equipo en frontend: consulta de miembros de la empresa activa.
- Gestión de equipo en backend: consulta e incorporación de usuarios existentes.
- Gestión de equipo en backend: modificación de roles por parte del OWNER.
- Gestión de equipo en backend: eliminación de membresías ADMIN y EMPLOYEE por parte del OWNER.

Fuera del MVP:

- Inventario.
- Facturación legal.
- Nóminas.
- Gestión avanzada de proyectos.
- Stripe y suscripciones.
- Permisos personalizados.
- Categorías de gastos personalizadas.