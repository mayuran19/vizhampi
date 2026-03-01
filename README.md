# Vizhampi

A platform for posting events, adverts, and other community-related content.

## Architecture

- **Backend**: Spring Boot 4.0.0, Java 25, Maven
- **Database**: PostgreSQL with Liquibase migrations
- **Database Access**: JOOQ 3.19.28 (no Hibernate/JPA)
- **Frontend**: React 18 + TypeScript + Vite + TailwindCSS + React Query
- **Authentication**: Spring Security with JWT (HttpOnly cookies + Bearer token fallback)

## Project Structure

```
vizhampi/
├── backend/          # Spring Boot application (port 8080)
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/vizhampi/
│   │   │   │   ├── config/          # Security, JOOQ config
│   │   │   │   ├── controller/      # REST controllers
│   │   │   │   ├── dto/             # Data transfer objects
│   │   │   │   ├── jooq/            # JOOQ generated (POJOs + DAOs) - gitignored
│   │   │   │   ├── security/        # JWT utilities, filters
│   │   │   │   ├── service/         # Business logic
│   │   │   │   └── VizhampiApplication.java
│   │   │   └── resources/
│   │   │       ├── db/changelog/    # Liquibase migrations
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
└── frontend/         # React application (port 5173)
    ├── src/
    │   ├── components/      # Reusable components
    │   ├── contexts/        # React contexts (Auth)
    │   ├── lib/             # Utilities (axios, queryClient)
    │   ├── pages/           # Page components
    │   ├── services/        # API services
    │   ├── App.tsx          # Main app with routing
    │   └── main.tsx         # Entry point
    └── package.json
```

## Prerequisites

- Java 25
- Maven 3.9+
- Docker (for JOOQ code generation via Testcontainers)
- PostgreSQL 16+ (for runtime)
- Node.js 20+
- pnpm (recommended) or npm

## Database Setup

1. Create PostgreSQL database and user:

```sql
CREATE DATABASE vizhampi;
CREATE USER vizhampi_app WITH PASSWORD 'password';
GRANT ALL PRIVILEGES ON DATABASE vizhampi TO vizhampi_app;
```

2. Update database credentials in `backend/src/main/resources/application.properties` if needed.

## Backend Setup

1. Navigate to the backend directory:
```bash
cd backend
```

2. Generate JOOQ classes using Testcontainers (requires Docker):
```bash
mvn clean compile -Pjooq-codegen
```

This command will:
- Start a PostgreSQL container using Testcontainers (via Groovy plugin)
- Run all Liquibase migrations in the container
- Generate JOOQ classes (POJOs + DAOs) from the migrated schema to `src/main/java/com/vizhampi/jooq/`
- Stop the container

**Note**: JOOQ generation only runs when the `jooq-codegen` profile is enabled. Normal `mvn compile` won't regenerate classes.

**Why Testcontainers?** This approach ensures JOOQ code generation is based only on tracked Liquibase migrations, preventing manual database changes from leaking into generated code.

3. Run Liquibase migrations against your development database:
```bash
mvn liquibase:update
```

4. Run the Spring Boot application:
```bash
mvn spring-boot:run
```

The backend will start on http://localhost:8080

### Maven Profiles

- **jooq-codegen**: Regenerate JOOQ classes from Liquibase migrations using Testcontainers
  ```bash
  mvn clean compile -Pjooq-codegen
  ```

### Backend API Endpoints

- **Public** (no auth): `/api/v1/public/**`
  - `GET /api/v1/public/health` - Health check
  - `GET /api/v1/public/events` - View approved events

- **Authentication**: `/api/v1/auth/**`
  - `POST /api/v1/auth/register` - Register new user
  - `POST /api/v1/auth/login` - Login
  - `POST /api/v1/auth/refresh` - Refresh access token
  - `POST /api/v1/auth/logout` - Logout

- **User** (authenticated): `/api/v1/user/**`
  - `GET /api/v1/user/profile` - Get user profile
  - `GET /api/v1/user/submissions` - Get user submissions
  - `POST /api/v1/user/events` - Create event

- **Platform Admin**: `/api/v1/platform-admin/**`
  - `GET /api/v1/platform-admin/users` - Get all users
  - `GET /api/v1/platform-admin/submissions` - Get all submissions
  - `PUT /api/v1/platform-admin/submissions/{id}/approve` - Approve submission
  - `DELETE /api/v1/platform-admin/submissions/{id}` - Delete submission

## Frontend Setup

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
pnpm install
# or
npm install
```

3. Run the development server:
```bash
pnpm dev
# or
npm run dev
```

The frontend will start on http://localhost:5173

### Frontend Routes

- `/` - Home page
- `/login` - Login page (supports USER and PLATFORM_ADMIN)
- `/register` - Registration page
- `/dashboard` - User dashboard (protected)
- `/admin` - Platform admin dashboard (protected, requires PLATFORM_ADMIN role)

## Database Conventions

All tables follow these conventions:

- **Audit columns**: All tables have `created_date`, `created_by`, `last_modified_date`, `last_modified_by`, `version`
- **Audit triggers**: Automatically update audit columns on INSERT/UPDATE
- **History tables**: Core tables have `_history` tables with DML tracking (INSERT/UPDATE/DELETE)
- **Primary keys**: UUID type
- **Timestamps**: All datetime fields use `timestamptz`
- **Versioning**: Version starts at 1, incremented automatically via triggers

## Authentication Strategy

- **Access Token**: 15 minutes (stored in HttpOnly cookie)
- **Refresh Token**: 7 days (stored in DB + HttpOnly cookie)
- **Cookie Settings**: HttpOnly, Secure (in production), SameSite=Strict
- **Fallback**: Bearer token in Authorization header for mobile apps

## Development Workflow

1. Ensure Docker is running (required for JOOQ code generation)
2. Start PostgreSQL database
3. Generate JOOQ classes (first time or after schema changes): `cd backend && mvn clean compile -Pjooq-codegen`
4. Run backend: `cd backend && mvn spring-boot:run`
5. Run frontend: `cd frontend && pnpm dev`
6. Access application at http://localhost:5173

**Note**: Only re-run `mvn clean compile -Pjooq-codegen` when you add or modify Liquibase migration files. Normal compilation with `mvn compile` won't regenerate JOOQ classes.

## Quick Reference

### Backend Commands
```bash
# Generate JOOQ classes (after schema changes)
mvn clean compile -Pjooq-codegen

# Run Liquibase migrations on dev database
mvn liquibase:update

# Start the backend
mvn spring-boot:run

# Normal build (won't regenerate JOOQ)
mvn clean install
```

### Frontend Commands
```bash
# Install dependencies
pnpm install

# Start dev server
pnpm dev

# Build for production
pnpm build
```

## TODO: Implementation Tasks

The project structure is set up, but several features need implementation:

### Backend
- [ ] Implement JOOQ repository layer for user and admin operations
- [ ] Complete AuthService methods with database integration
- [ ] Add event/submission domain models and tables
- [ ] Implement business logic for content submission and approval
- [ ] Add validation and error handling
- [ ] Add unit and integration tests

### Frontend
- [ ] Implement event creation forms
- [ ] Add event listing and filtering
- [ ] Create submission management UI
- [ ] Add admin approval interface
- [ ] Implement user profile management
- [ ] Add error boundaries and loading states
- [ ] Add form validation with proper error messages

## Environment Variables

### Backend (`application.properties`)
- Database URL, username, password
- JWT secret (change in production!)
- Cookie settings (secure=true in production)

### Frontend
- API proxy configured in `vite.config.ts`
- Production builds should update API base URL

## Deployment

For deployment to Railway/Render/fly.io:
1. Update `cookie.secure=true` in production
2. Update JWT secret
3. Configure environment variables
4. Build frontend: `pnpm build`
5. Serve frontend static files from Spring Boot or separate CDN

## License

Private project
