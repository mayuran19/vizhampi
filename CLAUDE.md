# Project: Vizhampi(Platform for posting events, adverts and other community related stuffs)

## Architecture
- Backend: Spring Boot 4.0.0, Java 25, Maven
- Database: PostgreSQL with Liquibase migrations
- Database access: JOOQ 3.19.28 with code generation via Testcontainers (mvn -Pjooq-codegen), no hibernate and JPA
- Frontend: React 18 + TypeScript + Vite + TailwindCSS + React Query
- Auth: Spring security. Refere to Auth Strategy
- Deployment: Railway / Render / fly.io (single cheap server)

## Project Structure
- /backend  -> Spring Boot app (port 8080)
- /frontend -> React app (port 5173)

## API Conventions
- /api/v1/public/**       -> unauthenticated, read-only approved content
- /api/v1/user/**         -> authenticated USER and above, own submissions
- /api/v1/platform-admin/**     -> PLATFORM_ADMIN only, manage tenants

## Frontend
- Single React app, role-based routing
- Calls API endpoints based on authenticated role
- Axios interceptor adds cookie automatically

## Database convention
- All tables to have audit columns created_date, created_by, last_modified_date, last_modified_by, version
- Audit columns will be updated using database triggers
- Version will be updated by database triggers.
- When inserted version will be 1 and this will be available in history table as well
- core tables to have _history tables
- History table will be populated by trigger with having extra column dml_type(INSERT/UPDATE/DELETE), history_created_date
- History table will not have any constraints
- All table primary key column will use UUID type
- all datatime type will use timestamptz

## Key Conventions for API
- REST API versioned at /api/v1
- All DB changes via Liquibase migration files
- DTOs use records as much as possible, just beans ok also
- Frontend calls backend via /api proxy (Vite config)

## Domain Models
- user: public user
- platform_admin: platform admin user

## Auth Strategy
- JWT stored in HttpOnly, Secure, SameSite=Strict cookie for web
- Also accept Bearer token in Authorization header for future mobile
- JwtAuthFilter checks cookie first, then Authorization header fallback
- Refresh token stored in DB (revocable) also in HttpOnly cookie
- Access token: 15min, Refresh token: 7 days