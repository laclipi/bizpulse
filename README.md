# BizPulse

**Your business, under control.**

BizPulse is a modular business management platform designed for small businesses. It brings essential business operations and performance insights together in one place.

The goal is to provide a clear, practical and extensible tool to help business owners manage their day-to-day operations and make better-informed decisions.

## Project goals

- Manage customers, sales and expenses.
- Monitor business performance through a dashboard with key metrics and charts.
- Support multiple businesses per user.
- Provide role-based access control for each business.
- Enable modules independently as the platform evolves.
- Maintain strict data isolation between businesses.

## MVP features

- User registration and authentication.
- Business creation and membership management.
- Business selection and switching.
- Role-based permissions.
- Customer management.
- Sales management.
- Expense management.
- Dashboard with KPIs, charts and date filters.

## Technology stack

### Backend
- Java 21
- Spring Boot
- Spring Security
- JWT authentication
- Spring Data JPA
- PostgreSQL
- Flyway
- Maven Wrapper

### Frontend
- React
- TypeScript
- Vite
- Tailwind CSS
- Recharts

### Infrastructure
- Docker
- Docker Compose

## Architecture

BizPulse follows a **modular monolith architecture** within a monorepo.

The application uses a shared PostgreSQL database with business-level data isolation. Each user can belong to multiple businesses, with a specific role in each one.

See the project documentation:

- [Architecture](docs/architecture.md)
- [Data model](docs/data-model.md)

## Authentication

The backend provides stateless authentication using Spring Security and JWT.

Available endpoints:

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/v1/auth/register` | Public | Register a user and create their business |
| POST | `/api/v1/auth/login` | Public | Authenticate and receive an access token |
| GET | `/api/v1/auth/me` | Authenticated | Retrieve the current user's information |
| GET | `/api/v1/auth/me/businesses` | Authenticated | Retrieve the businesses associated with the current user, including their roles |

### Registration

Example request:

```json
{
  "name": "BizPulse Test",
  "email": "test@bizpulse.local",
  "password": "TestPassword123",
  "businessName": "BizPulse Demo"
}
```

Registration creates the user, their business, an OWNER membership and the initial business module assignments in a single transaction.

| GET | `/api/v1/businesses/{businessId}` | Business member | Retrieve a business by ID. |

### Login

Example request:

```json
{
  "email": "test@bizpulse.local",
  "password": "TestPassword123"
}
```

A successful login returns a JWT access token. Use it in subsequent requests:

```http
Authorization: Bearer <accessToken>
```

The default token expiration is 15 minutes.

### Current user

`GET /api/v1/auth/me` requires a valid Bearer token and returns the authenticated user's ID, name and email.

### User businesses

`GET /api/v1/auth/me/businesses` requires a valid Bearer token and returns all businesses associated with the authenticated user, including their business ID, name and membership role.

Example response:

```json
[
  {
    "businessId": 9,
    "businessName": "BizPulse Demo",
    "role": "OWNER"
  }
]
```

The user ID is extracted from the JWT. The endpoint only returns businesses where the authenticated user has a membership.


### Business access and authorization

`GET /api/v1/businesses/{businessId}` requires a valid Bearer token and an active business context.

The active business is selected through the `X-Business-Id` HTTP header.

Example request:

```http
GET /api/v1/businesses/9
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

The backend:

- Extracts the authenticated user ID from the validated JWT.
- Validates that the user has a membership in the selected business.
- Loads the user's role for that membership.
- Establishes the active business context for the request.
- Verifies that the business ID in the URL matches the active business ID.
- Clears the context after the request to prevent data leaking between requests.

Access rules:

- OWNER, ADMIN and EMPLOYEE members can retrieve their business information.
- Requests without an active business header receive `400 Bad Request`.
- Users who do not belong to the selected business receive `403 Forbidden`.
- Requests where the URL business ID differs from the active business ID receive `403 Forbidden`.
- Requests without a valid JWT receive `401 Unauthorized`.

Authentication and business-selection endpoints do not require an active business context.

The active business context is maintained per request using `ThreadLocal`. Role-based authorization is handled by the business authorization service.


### Configuration

The backend requires a Base64-encoded JWT secret of at least 32 bytes, provided through the `JWT_SECRET` environment variable.

Optional configuration:

| Variable | Default | Description |
|---|---|---|
| `JWT_SECRET` | Required | Base64-encoded signing secret |
| `JWT_EXPIRATION_MS` | `900000` | Token lifetime in milliseconds |
| `DB_URL` | `jdbc:postgresql://localhost:5433/bizpulse` | Database connection URL |
| `DB_USERNAME` | `bizpulse` | Database username |
| `DB_PASSWORD` | `bizpulse_dev` | Database password |

**Security:** Never commit real secrets, passwords or access tokens to the repository. Use environment variables for sensitive configuration.

## Running the backend

Start PostgreSQL from the project root:

```bash
docker compose up -d
```

Then, from the `backend` directory, configure `JWT_SECRET` and start the application:

```bash
./mvnw spring-boot:run
```

On Windows CMD, use:

```cmd
.\mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080`.

Flyway manages database migrations and Hibernate validates the resulting schema.

## API testing with Postman

The native Postman collection is versioned under:

```text
backend/postman/collection/
```

It currently includes:

- Register
- Login
- Get Current User
- Get My Businesses
- Get Business

The Login request stores the returned JWT in the `accessToken` environment variable. Authenticated requests use this variable for Bearer authentication.

The environment example is located at:

```text
backend/postman/environments/
```

Use a local environment for actual credentials and tokens. Do not commit local secrets.



## Project structure

```text
bizpulse/
├── backend/
│   ├── src/
│   └── postman/
│       ├── collection/
│       └── environments/
├── frontend/
├── docs/
│   ├── architecture.md
│   └── data-model.md
├── docker-compose.yml
└── README.md
```

## Project status


## Project status

The initial backend infrastructure, PostgreSQL integration, Flyway database migrations and JWT authentication flow are implemented.

User registration, login, current-user retrieval and authenticated business listing are implemented and tested.

Multi-business authorization and active business context are implemented, including:
- Business membership validation.
- Role-based access control (OWNER, ADMIN and EMPLOYEE).
- Active business selection through the `X-Business-Id` HTTP header.
- Protection against cross-business access.
- Automated integration tests covering authentication, authorization and business isolation.

The backend currently has 14 passing automated tests (0 failures).

Frontend development and the remaining MVP modules are pending.


## Future development

The platform is designed to grow through additional modules, such as inventory, invoicing, advanced reporting and subscription management.

These features are outside the initial MVP scope.