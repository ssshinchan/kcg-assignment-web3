# Assignment - Enterprise Web Application Development Platform

[![Version](https://img.shields.io/badge/version-3.2.1-blue.svg)](https://github.com)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.1.18-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-purple.svg)](https://kotlinlang.org)
[![Next.js](https://img.shields.io/badge/Next.js-14-black.svg)](https://nextjs.org)

A comprehensive full-stack enterprise web application development platform built with **Spring Boot + JPA** backend and **Next.js 14 + Ant Design Pro Components** frontend.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)
- [Development Guidelines](#development-guidelines)
- [Built-in Modules](#built-in-modules)

## Features

- **User Management**: User is the system operator. This function manages system user configuration.
- **Department Management**: Configure system organization structure (company, department, group), tree structure display with data permission support.
- **Position Management**: Configure positions held by system users.
- **Menu Management**: Configure system menus, operation permissions, and button permission identifiers.
- **Role Management**: Role menu permission assignment, data scope permission division by organization.
- **Dictionary Management**: Maintain relatively fixed data frequently used in the system.
- **Parameter Management**: Dynamic configuration of common system parameters.
- **Notice Announcement**: System notice and announcement information publishing and maintenance.
- **Operation Log**: System normal operation log recording and query; system exception information log recording and query.
- **Login Log**: System login log recording and query, including login exceptions.
- **Online Users**: Active user status monitoring in the current system.
- **System Interface**: Automatically generate API interface documentation based on business code (Swagger).
- **Server Monitoring**: Monitor current system CPU, memory, disk, stack and other information.
- **Connection Pool Monitoring**: Monitor current system database connection pool status, analyze SQL to identify system performance bottlenecks.

## Technology Stack

### Backend

| Technology | Version | Description |
|------------|---------|-------------|
| Kotlin | 2.0.21 | Primary programming language (JVM target: 1.8) |
| Spring Boot | 2.1.18.RELEASE | Application framework |
| Spring Security | - | Authentication and authorization |
| Spring Data JPA | - | ORM and data access |
| Hibernate | - | JPA implementation |
| Druid | 1.2.8 | Database connection pool |
| Redis | - | Cache and session storage |
| JWT | 0.9.1 | Token-based authentication |
| MySQL | - | Primary database |
| Swagger | 2.9.2 | API documentation |

### Frontend

| Technology | Version | Description |
|------------|---------|-------------|
| Next.js | 14.1.0 | React framework (App Router) |
| React | 18.x | UI library |
| Ant Design | 5.13.1 | UI component library |
| ProComponents | 2.6.48 | Advanced business components |
| TypeScript | 5.x | Type-safe JavaScript |
| Chart.js | 4.4.1 | Data visualization |
| Sass | 1.71.0 | CSS preprocessor |

## Project Structure

```
assignment-web3/
├── assignment-admin/          # Application entrypoint, REST controllers, Swagger config
│   └── src/main/
│       ├── kotlin/edu/kcg/m25w7497/
│       │   └── AssignmentApplication.kt
│       └── resources/
│           ├── application.yml
│           ├── application-dev.yml
│           └── application-test.yml
├── assignment-framework/      # Security, JWT, aspects (@DataScope, @Log, @WebLog)
│                               # Druid dynamic datasource, Redis, exception handling
├── assignment-system/         # System DAOs, services, entities
├── assignment-common/         # Shared utilities, annotations, DTOs
│                               # AjaxResult, TableDataInfo, BaseEntity
│                               # Core entities: SysUser, SysRole, SysMenu, etc.
├── assignment-business/       # Business modules (extend here for new features)
├── frontend/                  # Next.js 14 frontend application
│   ├── app/
│   │   ├── (business)/       # Authenticated pages
│   │   ├── login/            # Login page
│   │   └── _modules/         # Shared modules and utilities
│   ├── public/
│   └── package.json
├── sql/                       # Database initialization scripts
│   └── data.sql
└── docs/                      # Documentation and E2E test cases
```

### Module Dependencies

```
assignment-admin
    ├── assignment-framework
    │   └── assignment-common
    ├── assignment-system
    │   └── assignment-common
    └── assignment-business
        └── assignment-common
```

## Prerequisites

- **JDK 8** (project targets JVM 1.8, uses `javax.*` packages)
- **Node.js 18+** and npm
- **MySQL 5.7+**
- **Redis 5.0+**
- **Maven 3.6+** (or use IDE-embedded Maven)

> **Note**: The project uses `javax.persistence.*` and `javax.servlet.*` (Spring Boot 2.x), not `jakarta.*` (Spring Boot 3.x).

## Quick Start

### 1. Database Setup

```sql
-- Create database
CREATE DATABASE kcg_assignment_web3 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- Import initial data
USE kcg_assignment_web3;
SOURCE /path/to/sql/data.sql;
```

### 2. Backend Configuration

Set the following environment variables (or update `application-dev.yml`):

```bash
# Required
export DATABASE_IP_PORT=localhost:3306
export REDIS_HOST=localhost
export REDIS_PORT=6379

# Optional (defaults shown)
export DB_USERNAME=root
export DB_PASSWORD=root
export REDIS_PASSWORD=root
export CAPTCHA_ENABLED=false
export SERVER_PORT=8848
```

### 3. Build and Run Backend

**Using IDE (Recommended)**:
- Configure the run configuration for `AssignmentApplication.kt` with JDK 8
- Set environment variables in the run configuration

**Using Maven**:

```powershell
# Set JAVA_HOME to JDK 8 (if different from default)
$env:JAVA_HOME = "D:\programming\jdk-8"

# Set Maven path (if mvn not on PATH)
$mvn = "D:\programming\IntelliJ IDEA\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"

# Build all modules
& $mvn clean install

# Or build only the admin module with dependencies
& $mvn -pl assignment-admin -am package

# Run (from assignment-admin directory)
java -jar assignment-admin/target/assignment-admin-3.2.1.jar
```

The backend will start at `http://localhost:8848`.

### 4. Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Create environment file (optional, defaults to http://localhost:8848)
echo "BACKEND_URL=http://localhost:8848" > .env.local

# Development mode
npm run dev

# Production build
npm run build
npm run start
```

The frontend will start at `http://localhost:3000`.

### 5. Default Credentials

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | Administrator |

> **Important**: Change the default password immediately in production environments.

## Configuration

### Backend Configuration

| Configuration File | Purpose |
|-------------------|---------|
| `application.yml` | Active profile selection |
| `application-dev.yml` | Development environment configuration |
| `application-test.yml` | Test environment (hardcoded `127.0.0.1:13306/assignment`) |

#### Key Configuration Options

```yaml
# Server
server.port: 8848
server.servlet.context-path: /

# Database (Druid connection pool)
spring.datasource.druid.master.url: jdbc:mysql://localhost:3306/kcg_assignment_web3

# Redis
spring.redis.host: localhost
spring.redis.port: 6379

# JWT Token
token.expireTime: 30  # minutes

# Swagger
swagger.enabled: true
swagger.pathMapping: /dev-api
```

### Frontend Configuration

Create `frontend/.env.local`:

```bash
# Backend API URL (required for production)
BACKEND_URL=http://localhost:8848
```

## API Documentation

Access Swagger UI at: `http://localhost:8848/swagger-ui.html`

### Authentication

1. **Login**: `POST /login`
   ```json
   {
     "username": "admin",
     "password": "admin123"
   }
   ```
   Response:
   ```json
   {
     "code": 200,
     "msg": "success",
     "token": "eyJhbGciOiJIUzUxMiJ9..."
   }
   ```

2. **Authenticated Requests**: Include the token in the `Authorization` header:
   ```
   Authorization: Bearer <token>
   ```

### Common Response Format

```typescript
// Success response (AjaxResult)
{
  "code": 200,
  "msg": "success",
  "data": { /* ... */ }
}

// Paginated list (TableDataInfo)
{
  "code": 200,
  "msg": "success",
  "rows": [ /* ... */ ],
  "total": 100
}
```

## Development Guidelines

### Backend Conventions

1. **Kotlin Style**:
   - Entities use native `var` properties with explicit constructors, `equals`/`hashCode`/`toString`
   - Services use nullable `@Autowired private val service: Foo? = null` with `!!` at use sites
   - Validation annotations use getter targets: `@get:NotBlank`, `@get:Size`, `@get:Email`

2. **Service Layer**:
   - Interface: `I*Service` + Implementation: `*ServiceImpl`
   - Annotate class with `@Transactional(readOnly = true)`
   - Override with `@Transactional` for write operations

3. **DAO Layer**:
   - Extend `JpaRepository` (and `JpaSpecificationExecutor` for complex queries)
   - Use derived query methods, `@Query(nativeQuery = true)`, or Criteria API

4. **Authorization**:
   - Method-level: `@PreAuthorize("@ss.hasPermi('system:user:list')")`
   - Row-level: `@DataScope(deptAlias = "d", userAlias = "u")` on list methods

5. **Logging**:
   - Annotate mutating endpoints: `@Log(title = "User", businessType = BusinessType.INSERT)`

### Frontend Conventions

1. **Routing**:
   - App Router under `app/(business)/` for authenticated pages
   - Menu paths map to directory structure: `system/user` → `app/(business)/system/user/page.tsx`

2. **API Calls**:
   ```typescript
   import { fetchApi } from '@/_modules/func';
   
   const data = await fetchApi('/api/system/user/list', push, {
     method: 'POST',
     body: JSON.stringify(params)
   });
   
   if (data.code === 200) {
     // success
   }
   ```

3. **Components**:
   - Use `"use client"` directive
   - Prefer Ant Design ProComponents: `ProTable`, `ModalForm`, `PageContainer`
   - UI language is English

### Adding New Business Modules

1. Create package under `assignment-business/src/main/kotlin/edu/kcg/m25w7497/business/`
2. Implement Controller → Service → DAO layers
3. Add menu entries via database (`sys_menu` table)
4. Create corresponding frontend pages under `app/(business)/`

## License

This project is provided for educational purposes.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes following the conventions above
4. Submit a pull request

---

For detailed development guidelines, see [AGENTS.md](./AGENTS.md).
