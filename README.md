# BizPulse

**Your business, under control.**

BizPulse is a modular business management platform designed for small businesses. It brings essential business operations and performance insights together in one place.

The goal is to provide a clear, practical and extensible tool to help business owners manage their day-to-day operations and make better-informed decisions.

## Project goals

- Manage customers, sales and expenses.
- Monitor business performance through dashboards and financial reports.
- Support multiple businesses per user.
- Provide role-based access control for each business.
- Enable modules independently as the platform evolves.
- Maintain strict data isolation between businesses.

## MVP features

- User registration and JWT authentication.
- Business creation and membership management.
- Business selection and switching.
- Role-based permissions.
- Customer management.
- Sales management, including sale cancellation.
- Expense management with predefined categories.
- Financial dashboard with KPIs, charts and date filters.
- Financial reports with monthly breakdowns and expense categories.
- CSV export for financial reports.
- Reports interface with financial indicators, charts, date filters and CSV download.
- Team management: list members, add existing users, update roles and remove members.
- Business settings and module management.
- Frontend authentication and protected routes.
- Frontend integration with real backend data.

## Technology stack

### Backend

- Java 21
- Spring Boot 4.2.0
- Spring Security
- JWT authentication
- Spring Data JPA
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

### Infrastructure

- Docker
- Docker Compose
- Git and GitHub

## Architecture

BizPulse follows a **modular monolith architecture** within a monorepo.

The backend exposes a versioned REST API. The frontend consumes this API through a centralized Axios client.

The application uses a shared PostgreSQL database with business-level data isolation. Each user can belong to multiple businesses, with a specific role in each one.

See the project documentation:

- [Architecture](docs/architecture.md)
- [Data model](docs/data-model.md)

## Frontend

The frontend is organized by features, separating shared UI components, application layout and business functionality.

Main structure:

```text
frontend/src/
├── components/
│   ├── layout/
│   └── ui/
├── features/
│   ├── auth/
│   ├── dashboard/
│   ├── customers/
│   ├── sales/
│   ├── expenses/
│   ├── reports/
│   ├── team/
│   └── settings/
├── lib/
├── App.tsx
└── main.tsx
```

Each feature separates its pages, services, hooks and TypeScript types where applicable.

### Authentication

The frontend provides a login flow backed by the Spring Security JWT authentication system.

- Session state is managed centrally through `AuthContext`.
- The authenticated user's information and business memberships are loaded from the API.
- The active business is maintained through `activeBusinessId`.
- The JWT is stored in `localStorage` and attached to API requests through an Axios interceptor.
- Private routes redirect unauthenticated users to `/login`.
- Session restoration is performed when the application starts.

### API communication

The Axios client is configured in `frontend/src/lib/api.ts`.

It automatically sends:

```http
Authorization: Bearer <accessToken>
X-Business-Id: <businessId>
```

The business header is omitted from authentication endpoints.

The frontend API URL can be configured through `VITE_API_URL`.

### Dashboard

The dashboard consumes `GET /api/v1/dashboard` and displays real business data.

The response contains:

- `from` and `to`: selected date range.
- `summary`: aggregated financial indicators and customer count.
- `dailyData`: daily revenue, expenses and profit.

The frontend uses Recharts for financial data visualization.

### Customer management

The customer management feature supports:

- Listing customers belonging to the active business.
- Searching by name, surname, email or phone.
- Creating new customers.
- Refreshing the customer list after creation.

### Sales management

The sales management feature supports:

- Listing and searching sales.
- Creating sales with an optional customer association.
- Viewing sale details.
- Cancelling completed sales.
- Updating the displayed financial information after operations.

### Expense management

The expense management feature supports:

- Listing and searching expenses belonging to the active business.
- Retrieving the shared expense category catalog.
- Creating expenses.
- Viewing expense details.
- Editing existing expenses, including their category, description, amount and date.
- Deleting expenses.
- Refreshing the expense list and financial indicators after creating, updating or deleting expenses.

All expense operations are scoped to the active business and integrated with the backend REST API.

### Reports

The Reports page provides a financial overview based on the dedicated Reports REST API.

It supports:

- Selecting a custom reporting period through start and end date filters.
- Displaying total revenue, total expenses and net profit.
- Displaying average ticket and completed sales count.
- Visualizing monthly revenue, expenses and net profit.
- Comparing financial performance across months.
- Displaying an expense breakdown by category.
- Exporting the selected report as a CSV file.

The page uses Recharts for financial data visualization and retrieves report data from `GET /api/v1/reports`.

CSV downloads use `GET /api/v1/reports/export` and respect the currently selected date range.

All report information is scoped to the active business through the existing business context.

### Team management

The team management page is available at `/team` for authenticated business members.

It supports:

- Listing members of the active business.
- Adding existing users by email.
- Updating member roles between ADMIN and EMPLOYEE.
- Removing ADMIN and EMPLOYEE memberships.

Frontend actions follow the business role permissions:

- **OWNER:** view, add, update roles and remove members.
- **ADMIN:** view and add members.
- **EMPLOYEE:** view members only.

The backend remains responsible for enforcing authorization and business isolation.

### Business settings

The settings feature allows users to:

- View information about the active business.
- Update the business name.
- Retrieve the available business modules.
- Activate and deactivate modules according to role permissions.

Changes to the business name and module configuration are restricted to the OWNER role.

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

## Business access and authorization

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

## Customer management

BizPulse provides customer management through a business-scoped REST API.

Each customer belongs to a business and contains the following information:

- Name and surname.
- Email and phone.
- Address.
- Tax ID (NIF/CIF).
- Internal notes.
- Creation and update timestamps.

All customer endpoints require authentication and an active business context.

The active business is selected through the `X-Business-Id` header. Customer queries are always scoped to the active business.

### Customer endpoints

Base path: `/api/v1/customers`

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/v1/customers` | Business member | Create a customer |
| GET | `/api/v1/customers` | Business member | List customers belonging to the active business |
| GET | `/api/v1/customers/{customerId}` | Business member | Retrieve a customer by ID within the active business |

### Create customer

Example request:

```http
POST /api/v1/customers
Authorization: Bearer <accessToken>
X-Business-Id: 9
Content-Type: application/json
```

```json
{
  "name": "Laura",
  "surname": "García",
  "email": "laura@example.com",
  "phone": "600123456",
  "address": "Barcelona",
  "taxId": "12345678Z",
  "notes": "Customer notes"
}
```

A successful request returns `201 Created` with the created customer, including its ID, business ID and timestamps.

### List customers

```http
GET /api/v1/customers
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

Returns the customers associated with the active business. If the business has no customers, the endpoint returns an empty array.

### Retrieve a customer

```http
GET /api/v1/customers/1
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

The customer must belong to the active business. A customer belonging to another business is not exposed and returns `404 Not Found`.

### Customer validation and isolation

- Customer names are required.
- Email addresses are validated when provided.
- Field lengths are constrained through request validation.
- Customer queries use both the customer ID and active business ID.
- Cross-business customer access is prevented at service and repository level.

## Sales management

BizPulse provides sales management through a business-scoped REST API.

Each sale belongs to a business and can optionally be associated with a customer from the same business.

A sale contains:

- Optional customer association.
- Sale amount.
- Sale date.
- Sale status.
- Creation timestamp.

All sales endpoints require authentication and an active business context.

### Sale endpoints

Base path: `/api/v1/sales`

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/v1/sales` | Business member | Create a sale |
| GET | `/api/v1/sales` | Business member | List sales belonging to the active business |
| GET | `/api/v1/sales/{saleId}` | Business member | Retrieve a sale by ID within the active business |
| PATCH | `/api/v1/sales/{saleId}/cancel` | Business member | Cancel a sale |

### Create sale

Example request:

```http
POST /api/v1/sales
Authorization: Bearer <accessToken>
X-Business-Id: 9
Content-Type: application/json
```

```json
{
  "customerId": 1,
  "amount": 150.50,
  "saleDate": "2026-12-09"
}
```

The `customerId` field is optional. A sale can be created without an associated customer.

A successful request returns `201 Created` with the created sale, including its ID, customer information when available, amount, date and status.

### List sales

```http
GET /api/v1/sales
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

Returns the sales associated with the active business.

### Retrieve a sale

```http
GET /api/v1/sales/1
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

The sale must belong to the active business. A sale belonging to another business is not exposed and returns `404 Not Found`.

### Cancel sale

```http
PATCH /api/v1/sales/1/cancel
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

The cancellation operation changes the sale status to `CANCELLED` without physically deleting the record.

The available statuses are:

- `COMPLETED`: sale registered and completed.
- `CANCELLED`: sale cancelled.

A successful cancellation returns `200 OK` with the updated sale.

Cancelling an already cancelled sale leaves its status unchanged.

### Sales validation and isolation

- Sale amounts are required and must be greater than zero.
- Sale dates are required.
- Customer associations are optional.
- If a customer is provided, they must belong to the active business.
- Sales queries use both the sale ID and active business ID.
- Cross-business sale access and cancellation are prevented at service and repository level.
- Database constraints protect customer-business relationships.

Only `COMPLETED` sales count as revenue for dashboard and report calculations.

## Expense management

BizPulse provides expense management through a business-scoped REST API.

Each expense belongs to a business and must be associated with a predefined expense category.

An expense contains:

- Expense category.
- Description.
- Amount.
- Expense date.
- Creation timestamp.

Expense categories are stored in a shared catalog and are available to all businesses. The catalog is initially populated through Flyway database migrations.

All expense endpoints require authentication and an active business context.

### Expense endpoints

Base path: `/api/v1/expenses`

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/v1/expenses` | Business member | Create an expense |
| GET | `/api/v1/expenses` | Business member | List expenses belonging to the active business |
| GET | `/api/v1/expenses/{expenseId}` | Business member | Retrieve an expense by ID within the active business |
| PUT | `/api/v1/expenses/{expenseId}` | Business member | Update an existing expense |
| DELETE | `/api/v1/expenses/{expenseId}` | Business member | Delete an expense |
| GET | `/api/v1/expense-categories` | Authenticated business member | Retrieve the shared expense category catalog |

### Available expense categories

The initial catalog contains six predefined categories:

| Code | Name |
|---|---|
| `RENT` | Alquiler |
| `SALARIES` | Salarios |
| `SUPPLIES` | Suministros |
| `MARKETING` | Marketing |
| `TRANSPORT` | Transporte |
| `OTHER` | Otros |

Categories are global reference data and are not owned by individual businesses.

### Create expense

Example request:

```http
POST /api/v1/expenses
Authorization: Bearer <accessToken>
X-Business-Id: 9
Content-Type: application/json
```

```json
{
  "categoryId": 1,
  "description": "Alquiler del local",
  "amount": 850.50,
  "expenseDate": "2026-12-09"
}
```

A successful request returns `201 Created` with the created expense, including its ID, category information, amount, date and creation timestamp.

### List expenses

```http
GET /api/v1/expenses
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

Returns the expenses associated with the active business. If the business has no expenses, the endpoint returns an empty array.

### Retrieve an expense

```http
GET /api/v1/expenses/1
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

The expense must belong to the active business. An expense belonging to another business is not exposed and returns `404 Not Found`.

### Retrieve expense categories

```http
GET /api/v1/expense-categories
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

Returns the shared expense category catalog.

### Expense validation and isolation

- Expense categories are required and must exist in the shared catalog.
- Descriptions are required and cannot exceed 255 characters.
- Expense amounts are required and must be greater than zero.
- Expense dates are required.
- Expense queries use both the expense ID and active business ID.
- Cross-business expense access is prevented at service and repository level.
- Database constraints enforce positive amounts and valid business and category relationships.

## Dashboard

BizPulse provides a financial dashboard with aggregated business metrics and daily financial data.

### Dashboard endpoint

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/v1/dashboard` | Business member | Retrieve dashboard metrics for the current month or a selected date range |

### Date filters

The endpoint accepts two optional query parameters:

- `from`: Start date, using `YYYY-MM-DD`.
- `to`: End date, using `YYYY-MM-DD`.

If neither parameter is provided, the dashboard uses the current calendar month.

Both dates must be provided when filtering by a custom period. The start date cannot be later than the end date.

Example request:

```http
GET /api/v1/dashboard?from=2026-12-01&to=2026-12-31
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

### Dashboard metrics

The `summary` object includes:

- `totalRevenue`: Sum of completed sales within the selected period.
- `totalExpenses`: Sum of expenses within the selected period.
- `netProfit`: Revenue minus expenses.
- `averageTicket`: Average amount per completed sale.
- `totalSales`: Number of completed sales within the selected period.
- `totalCustomers`: Total customers belonging to the active business.

Cancelled sales are excluded from revenue, sales count and average ticket calculations.

### Daily financial data

The `dailyData` collection contains a daily breakdown with:

- `date`
- `revenue`
- `expenses`
- `profit`

Every date in the selected period is included, even when no financial movements occurred on that day.

### Dashboard calculations and isolation

- Monetary calculations use `BigDecimal`.
- Aggregations are performed through database queries.
- Daily results are grouped by date and completed with missing calendar days in the service layer.
- Dashboard data is calculated on demand and is not persisted.
- Financial information is always scoped to the active business.
- Customer count represents all customers belonging to the active business, independently of the selected date range.

## Financial reports

BizPulse provides a dedicated backend API and frontend interface for financial reports.

Reports reuse the existing sales and expense data. They do not introduce additional database entities or persisted report records.

### Reports endpoint

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/v1/reports` | Business member | Retrieve financial reports for a selected period |
| GET | `/api/v1/reports/export` | Business member | Export financial reports as CSV |

Both endpoints require the `from` and `to` query parameters in `YYYY-MM-DD` format and an active business context.

Example request:

```http
GET /api/v1/reports?from=2026-12-01&to=2026-12-31
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

### Financial summary

The report summary includes:

- `totalRevenue`: Total revenue from completed sales.
- `totalExpenses`: Total expenses.
- `netProfit`: Revenue minus expenses.
- `averageTicket`: Average completed sale amount.
- `totalSales`: Number of completed sales.

Cancelled sales are excluded from financial calculations.

### Monthly breakdown

The `monthlyData` collection provides:

- Year and month.
- Revenue.
- Expenses.
- Net profit.
- Number of completed sales.

Months without movements are included with zero values.

### Expense categories

The `expensesByCategory` collection provides:

- Category name.
- Total amount.
- Percentage of total expenses for the selected period.

Categories are ordered by descending expense amount.

### CSV export

The export endpoint returns a UTF-8 CSV file containing three sections:

1. Financial summary.
2. Monthly financial breakdown.
3. Expenses by category.

Example request:

```http
GET /api/v1/reports/export?from=2026-12-01&to=2026-12-31
Authorization: Bearer <accessToken>
X-Business-Id: 9
```

The response is provided as a downloadable file named `bizpulse-reports.csv`.

The export uses the same calculations as the JSON report and does not persist report results.

### Reports frontend

The Reports page integrates with the backend reporting endpoints and provides:

- Financial KPI cards for revenue, expenses, net profit, average ticket and completed sales.
- Date-range filters to select the reporting period.
- Monthly charts comparing revenue, expenses and net profit.
- Expense category visualization.
- CSV download for the currently selected period.
- Loading and error states when retrieving report data.

The frontend uses Recharts for data visualization and the centralized Axios client for API communication.

### Reports validation and isolation

- Both date parameters are mandatory.
- The start date cannot be later than the end date.
- All report queries are scoped to the active business.
- Cancelled sales are excluded from revenue and sales metrics.
- CSV fields are escaped and potentially dangerous spreadsheet formula prefixes are sanitized.

**Backend:** Financial reporting, date filtering, business isolation and CSV export are implemented and covered by integration tests.

**Frontend:** Reports interface, financial indicators, charts, date filters and CSV download integration are included in the application.

## Team management

BizPulse provides business membership management through a business-scoped REST API.

### Team endpoints

Base path: `/api/v1/businesses/members`

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/v1/businesses/members` | OWNER, ADMIN, EMPLOYEE | List members of the active business |
| POST | `/api/v1/businesses/members` | OWNER, ADMIN | Add an existing user by email |
| PATCH | `/api/v1/businesses/members/{membershipId}/role` | OWNER | Update a member's role |
| DELETE | `/api/v1/businesses/members/{membershipId}` | OWNER | Remove a member from the active business |

### Membership rules

- Users can only be added if they already have a BizPulse account.
- Adding a member assigns the `EMPLOYEE` role.
- A user cannot be added twice to the same business.
- Only OWNER can change roles between ADMIN and EMPLOYEE.
- OWNER cannot assign or modify another OWNER membership through the role-management operation.
- Only OWNER can remove ADMIN and EMPLOYEE memberships.
- The OWNER membership cannot be removed through the member-removal operation.
- Removing a membership does not delete the user's account.
- All operations enforce active-business isolation.

### Role permissions

| Operation | OWNER | ADMIN | EMPLOYEE |
|---|---:|---:|---:|
| List members | Yes | Yes | Yes |
| Add existing users | Yes | Yes | No |
| Change member roles | Yes | No | No |
| Remove members | Yes | No | No |

The frontend exposes the corresponding actions through the team management page at `/team`. Backend authorization remains authoritative.

## Business settings and modules

BizPulse allows business owners to manage basic business information and module availability.

### Business endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/v1/businesses/{businessId}` | Business member | Retrieve business information |
| PATCH | `/api/v1/businesses/{businessId}` | OWNER | Update business information |

The business update operation allows the OWNER to change the business name.

### Business module endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/v1/businesses/{businessId}/modules` | Business member | Retrieve available modules and their status |
| PATCH | `/api/v1/businesses/{businessId}/modules/{moduleCode}` | OWNER | Enable or disable a business module |

The module catalog is shared, while each business has its own module configuration.

The initial module catalog includes:

- `CUSTOMERS`
- `SALES`
- `EXPENSES`
- `DASHBOARD`

Module activation records the activation date. When a module is disabled, its `activatedAt` value is set to `null`.

The backend validates business membership and role permissions before allowing changes.

## Error handling

The API uses structured `ProblemDetail` responses for handled errors.

| HTTP status | Error code | Description |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Request validation failed |
| 400 | `INVALID_REQUEST` | Invalid request parameters or date range |
| 401 | `INVALID_CREDENTIALS` | Invalid login credentials |
| 404 | `RESOURCE_NOT_FOUND` | Requested resource does not exist or is not accessible within the active business |
| 409 | `EMAIL_ALREADY_EXISTS` | Email address is already registered |

Responses include a descriptive title, detail and application-specific error code.

## Configuration

The backend requires a Base64-encoded JWT secret of at least 32 bytes, provided through the `JWT_SECRET` environment variable.

Optional configuration:

| Variable | Default | Description |
|---|---|---|
| `JWT_SECRET` | Required | Base64-encoded signing secret |
| `JWT_EXPIRATION_MS` | `900000` | Token lifetime in milliseconds |
| `DB_URL` | `jdbc:postgresql://localhost:5433/bizpulse` | Database connection URL |
| `DB_USERNAME` | `bizpulse` | Database username |
| `DB_PASSWORD` | `bizpulse_dev` | Database password |
| `VITE_API_URL` | `http://localhost:8080/api/v1` | Frontend API base URL |

**Security:** Never commit real secrets, passwords or access tokens to the repository. Use environment variables for sensitive configuration.

## Running the application

### 1. Start PostgreSQL

From the project root:

```bash
docker compose up -d
```

### 2. Start the backend

From the `backend` directory, configure `JWT_SECRET` and start the application:

```bash
./mvnw spring-boot:run
```

On Windows CMD:

```cmd
mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080`.

Flyway manages database migrations and Hibernate validates the resulting schema.

### 3. Start the frontend

From the `frontend` directory, install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

The frontend is available at the local Vite development URL.

The development environment uses:

```env
VITE_API_URL=http://localhost:8080/api/v1
```

To generate a production build:

```bash
npm run build
```

### CORS

The backend allows development requests from:

- `http://localhost:5173`
- `http://localhost:5174`

The allowed request headers include Authorization, Content-Type and X-Business-Id.

For deployment, configure the allowed frontend origins according to the target environment.

## API testing with Postman

The Postman collection is versioned through the project's Git synchronization workflow.

The collection includes requests for:

- Authentication and user information.
- Business information and configuration.
- Customer management.
- Sales management.
- Expense management and categories.
- Dashboard queries.
- Team and membership management.
- Business module configuration.
- Financial reports and CSV export.

Authenticated requests use the JWT access token returned by Login.

The active business is selected using the `businessId` collection or environment variable, sent through the `X-Business-Id` header.

Use a local environment for actual credentials and tokens. Do not commit local secrets.

## Project structure

```text
bizpulse/
├── backend/
│   ├── src/
│   └── postman/
├── frontend/
│   ├── src/
│   └── package.json
├── docs/
│   ├── architecture.md
│   └── data-model.md
├── docker-compose.yml
└── README.md
```

## Project status

### Backend

The initial backend infrastructure, PostgreSQL integration, Flyway database migrations and JWT authentication flow are implemented.

User registration, login, current-user retrieval and authenticated business listing are implemented and tested.

Multi-business authorization and active business context are implemented, including:

- Business membership validation.
- Role-based access control (OWNER, ADMIN and EMPLOYEE).
- Active business selection through the `X-Business-Id` HTTP header.
- Protection against cross-business access.
- Automated integration tests covering authentication, authorization and business isolation.

Customer management is implemented, including:

- Customer creation.
- Customer listing by active business.
- Customer retrieval by ID.
- Request validation.
- Cross-business customer isolation.
- Automated integration tests.

Sales management is implemented, including:

- Sale creation with or without an associated customer.
- Sale listing by active business.
- Sale retrieval by ID.
- Sale cancellation without physical deletion.
- Sale status management (`COMPLETED` and `CANCELLED`).
- Request validation.
- Cross-business sale and customer isolation.
- Automated integration tests.

Expense management is implemented, including:

- Expense creation using predefined categories.
- Expense listing by active business.
- Expense retrieval by ID.
- Shared expense category catalog.
- Positive amount and required field validation.
- Cross-business expense isolation.
- Automated integration tests.

The financial dashboard is implemented, including:

- Aggregated revenue, expenses and net profit.
- Average ticket and completed sales count.
- Customer count.
- Daily financial breakdown.
- Custom date-range filtering.
- Multi-business data isolation.
- Automated integration tests.

Team and membership management is implemented, including:

- Listing business members.
- Adding existing users by email.
- Updating member roles with OWNER authorization.
- Removing memberships with OWNER authorization.
- Protection of OWNER memberships and user accounts.
- Active-business isolation.
- Automated integration tests.

Business settings and module management are implemented, including:

- Business information retrieval.
- Business name updates.
- Module catalog retrieval.
- Per-business module activation and deactivation.
- OWNER authorization and business isolation.

Financial reports backend is implemented, including:

- Financial summary calculations.
- Monthly revenue, expenses and net profit.
- Completed sales count and average ticket.
- Expense breakdown by category.
- Date-range filtering.
- Exclusion of cancelled sales.
- Active-business data isolation.
- CSV export with UTF-8 encoding.
- Automated integration tests.

### Frontend

The frontend foundation and backend integration are implemented, including:

- React and TypeScript application setup.
- Shared UI components and application layout.
- Login page.
- Centralized authentication state through `AuthContext`.
- JWT-based API communication.
- User and business membership retrieval.
- Active business selection.
- Session restoration.
- Protected application routes.
- Dashboard integration with real backend data.
- Financial metrics and chart visualization.
- Customer listing, search and creation.
- Sales listing, search, creation and cancellation.
- Sale details.
- Expense listing, search, creation and details.
- Expense category selection.
- Reports page with financial indicators.
- Reports date-range filters.
- Monthly financial charts.
- Expense category visualization.
- CSV report download.
- Team member listing and management.
- Role updates and member removal according to permissions.
- Business information and name management.
- Business module activation and deactivation.

**Frontend validation:** production build completed successfully using `npm run build`, with functional checks of the main integrated features.

### Remaining development

- Further automated frontend unit and integration tests.
- End-to-end validation of the main user workflows.
- Additional usability and production-readiness improvements.

## Future development

The platform is designed to grow through additional modules and capabilities, such as:

- Inventory and stock management.
- Invoicing.
- Subscription management.
- Business ownership transfer.
- Custom expense categories.
- Expanded frontend automated testing.
- End-to-end testing.

These features can be introduced progressively while preserving the modular architecture, authorization mechanisms and business data isolation.