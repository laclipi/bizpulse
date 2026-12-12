# BizPulse — Frontend

Aplicación web de BizPulse, una plataforma SaaS modular para la gestión de pequeños negocios.

El frontend proporciona una interfaz para gestionar la actividad diaria de una empresa, consultar sus indicadores financieros y administrar sus miembros y configuración.

## Stack tecnológico

| Área | Tecnología |
|---|---|
| Framework | React |
| Lenguaje | TypeScript |
| Entorno de desarrollo y build | Vite |
| Estilos | Tailwind CSS |
| Navegación | React Router |
| Comunicación HTTP | Axios |
| Gráficos | Recharts |
| Iconografía | Lucide React |

## Funcionalidades

### Autenticación
- Inicio de sesión.
- Registro de usuarios y empresas.
- Recuperación de la sesión.
- Gestión del usuario autenticado.
- Selección y contexto de la empresa activa.

### Dashboard
- Visualización de indicadores financieros.
- Ingresos y gastos.
- Beneficio neto.
- Ticket medio.
- Número de ventas completadas.
- Evolución diaria de los datos.
- Filtros por periodo.

### Clientes
- Listado de clientes.
- Búsqueda de clientes.
- Creación de nuevos clientes.
- Asociación de clientes con ventas.

### Ventas
- Listado y búsqueda de ventas.
- Registro de ventas.
- Asociación opcional de clientes.
- Consulta de detalles.
- Cancelación de ventas.

### Gastos
- Listado y búsqueda de gastos.
- Registro de gastos.
- Selección de categorías.
- Consulta de detalles.
- Edición de gastos existentes.
- Eliminación de gastos.
- Actualización del listado y de los indicadores financieros tras crear, editar o eliminar gastos.

### Gestión del equipo
- Listado de miembros de la empresa activa.
- Incorporación de usuarios existentes mediante email.
- Modificación de roles según permisos.
- Eliminación de membresías.
- Adaptación de las acciones disponibles al rol del usuario.

### Configuración empresarial
- Consulta de la información de la empresa activa.
- Actualización del nombre de la empresa.
- Consulta de los módulos disponibles.
- Activación y desactivación de módulos.
- Restricción de las modificaciones al rol OWNER.

## Estructura del proyecto

El frontend está organizado por funcionalidades, separando páginas, hooks, servicios y tipos.

```text
frontend/
├── src/
│   ├── features/
│   │   ├── auth/
│   │   ├── customers/
│   │   ├── dashboard/
│   │   ├── expenses/
│   │   ├── sales/
│   │   ├── settings/
│   │   └── team/
│   ├── components/
│   ├── contexts/
│   ├── lib/
│   ├── App.tsx
│   └── main.tsx
├── package.json
└── README.md
```

### Organización de las funcionalidades

Cada módulo mantiene separadas sus responsabilidades:

- `pages`: páginas y componentes principales de la funcionalidad.
- `hooks`: lógica de estado y operaciones de la interfaz.
- `services`: comunicación con los endpoints del backend.
- `types`: interfaces y tipos TypeScript.

Los componentes compartidos, el contexto de autenticación y la configuración de Axios se mantienen fuera de los módulos funcionales.

## Navegación

Las principales rutas de la aplicación son:

| Ruta | Funcionalidad |
|---|---|
| `/login` | Inicio de sesión |
| `/register` | Registro |
| `/dashboard` | Indicadores financieros |
| `/customers` | Gestión de clientes |
| `/sales` | Gestión de ventas |
| `/expenses` | Gestión de gastos |
| `/team` | Gestión del equipo |
| `/settings` | Configuración empresarial |

Las funcionalidades empresariales se muestran dentro del espacio de trabajo de la empresa activa.

## Integración con el backend

El frontend se comunica con la API REST de BizPulse mediante Axios.

La instancia compartida se encuentra en:

```text
src/lib/api.ts
```

La URL base se configura mediante la variable de entorno `VITE_API_URL`. Si no está definida, se utiliza:

```text
http://localhost:8080/api/v1
```

### Autenticación y contexto empresarial

Las peticiones autenticadas incorporan el token JWT:

```http
Authorization: Bearer <token>
```

Las operaciones vinculadas a una empresa incluyen también:

```http
X-Business-Id: <businessId>
```

La configuración de Axios gestiona estos encabezados automáticamente, excepto en las peticiones de autenticación.

El backend valida la identidad, la membresía y los permisos del usuario. La interfaz adapta las acciones disponibles según el rol, pero la autorización efectiva corresponde siempre al servidor.

## Roles y permisos

BizPulse contempla tres roles:

| Rol | Descripción |
|---|---|
| OWNER | Propietario y administrador principal de la empresa |
| ADMIN | Administrador de la empresa |
| EMPLOYEE | Miembro con permisos operativos |

La interfaz adapta las operaciones disponibles según el rol y la funcionalidad.

Las restricciones visuales no sustituyen las validaciones de seguridad del backend.

## Configuración y ejecución

### Requisitos previos

- Node.js.
- npm.
- Backend de BizPulse en ejecución.
- PostgreSQL disponible a través de la infraestructura del proyecto.

### Instalación

Desde esta carpeta:

```bash
npm install
```

### Desarrollo

```bash
npm run dev
```

Vite mostrará en la terminal la dirección local de la aplicación.

### Build de producción

```bash
npm run build
```

El comando ejecuta la comprobación de TypeScript y genera los archivos de producción en:

```text
dist/
```

### Variables de entorno

| Variable | Descripción |
|---|---|
| `VITE_API_URL` | URL base de la API REST |

Si no se define `VITE_API_URL`, la aplicación utiliza la dirección local predeterminada del backend.

Se ha validado la integración funcional de las principales funcionalidades con el backend:

- Autenticación y recuperación de sesión.
- Gestión de clientes, incluyendo creación, edición y eliminación.
- Gestión de ventas, incluyendo creación y cancelación.
- Gestión de gastos, incluyendo creación, edición y eliminación.
- Visualización del dashboard.
- Gestión de miembros y roles.
- Configuración empresarial.
- Activación y desactivación de módulos.

**Build de producción:** validado correctamente mediante `npm run build`.

Las pruebas automatizadas específicas del frontend están pendientes de ampliación.

## Documentación relacionada

La documentación general y técnica del proyecto se encuentra en:

- `../README.md`: presentación general y puesta en marcha de BizPulse.
- `../docs/architecture.md`: arquitectura, API, seguridad y decisiones técnicas.
- `../docs/data-model.md`: entidades, relaciones y estructura de persistencia.