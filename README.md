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

## Project structure

```text
bizpulse/
├── backend/
├── frontend/
├── docs/
│   ├── architecture.md
│   └── data-model.md
├── docker-compose.yml
└── README.md
```

## Project status

<em>Initial project setup and architecture documentation in progress.</em>

## Future development

The platform is designed to grow through additional modules, such as inventory, invoicing, advanced reporting and subscription management.

These features are outside the initial MVP scope.</em>
