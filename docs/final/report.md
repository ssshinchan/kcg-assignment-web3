# Enterprise Web Application Development Platform

## Cover Page

**Research Title:** Enterprise Web Application Development Platform<br>
**Submission Date:** January 10, 2027<br>
**Affiliation:** Kyoto College of Graduate Studies for Informatics, Department of Applied Information Technology, Web Business Technology Major<br>
**Student ID:** M25W7497<br>
**Name:** Shen Puming<br>
**Specialization:** Web System Development<br>
**Enrollment Date:** October 2025

---

## Abstract

**Title:** Enterprise Web Application Development Platform<br>
**Student ID and Name:** M25W7497 / Shen Puming

**Purpose, Context, and Background:** Enterprise web applications (such as HR systems, expense reimbursement, sales management, customer management, accounting/finance management, inventory management, production management, and recruitment management) commonly require similar functions across most projects, including login, user management, authorization, operation logs, and system monitoring. However, developing these functions from scratch for each project reduces the time available for building business-specific features. Therefore, this study aims to construct a development platform that consolidates these common functions to streamline the development of business features. In particular, this study investigated the implementation status and remaining issues of authentication and authorization, system management, log management, system monitoring, and the mechanism for adding business-specific modules.

**Implementation and Method:** The backend uses Kotlin 2.0.21 targeting JVM 1.8 and Spring Boot 2.1.18, with Spring Security, Spring Data JPA/Hibernate, Druid, MySQL, and Redis. Login state is maintained by combining JWT with Redis. The authorization system separately verifies operational permissions via roles and data scope restrictions based on department or user ownership. The frontend is a TypeScript application using Next.js 14 (App Router), React 18, and Ant Design 5 with ProComponents; menus are generated dynamically from the `sys_menu` table. Common functions implemented include authentication and authorization, management of users/roles/menus/departments/posts/dictionaries/parameters/notices, notice read tracking per user, operation logs and login history, online user management, Druid monitoring, server monitoring, and cache information. A separate `assignment-business` module provides a controller-service-DAO example for project-specific development. For deployment, a multi-stage `Dockerfile` builds the backend on a JDK 8 Maven image and runs it on a JRE 8 image as a non-root user. A GitHub Actions workflow builds and pushes the image to Docker Hub and deploys it to a server over SSH. These implementations were verified by examining code and configuration files, and manual E2E test-case documents were prepared for the main screens. Future plans include upgrading to supported framework versions, completing partially connected endpoints, adding automated tests, and migrating deployment to Kubernetes.

**Results and Conclusion:** Implementation covers management of users, roles, menus, departments, posts, dictionaries, parameters, notices, operation logs, login history, online users, Druid, server status, and cache information. These share a common authentication and authorization foundation, and notice read status is stored per user in `sys_notice_read`. Role-based operation permissions are enforced on the server with `@PreAuthorize`, while row-level visibility is applied with the `@DataScope` aspect and SQL conditions. The frontend builds its menu and routes from the `/getRouters` response, and the `assignment-business` module demonstrates how a new business function is added without modifying the platform modules. Deployment files for Docker and GitHub Actions were created and verified. At the same time, several frontend screens (cache list, user-role assignment, role-user assignment, and cache refresh) call endpoints that are not present in the current backend, and automated tests have not been implemented. These points are reported as remaining issues rather than as completed functions.

**Keywords:** management system, RBAC, data scope, Kotlin, Spring Boot, Spring Data JPA, Next.js, Docker

## Table of Contents

- Abstract
- Chapter 1: Introduction
  - 1.1 Background and Problem
  - 1.2 Purpose and Scope
  - 1.3 Structure of This Report and Results
- Chapter 2: Literature Review
  - 2.1 Functions Required for Management Platform
    - 2.1.1 Definition and Necessity of Common Functions
    - 2.1.2 Framework-Provided vs Developer-Implemented Functions
  - 2.2 Login, Data Visibility, and Menu/Notice Handling
    - 2.2.1 Role-Based Permissions and Data Scope
    - 2.2.2 Dynamic Menus and Routes from the Database
    - 2.2.3 Notice Read Status per User
  - 2.3 Technologies Used for Deployment
- Chapter 3: Research Methodology
  - 3.1 Development and Evaluation Methods
  - 3.2 Evaluation Criteria
- Chapter 4: Implementation and Results
  - 4.1 Overall Architecture, Data, and Login
  - 4.2 System Management
    - 4.2.1 User Management
    - 4.2.2 Role Management
    - 4.2.3 Menu Management
    - 4.2.4 Department Management and Post Management
    - 4.2.5 Dictionary Management and Parameter Settings
    - 4.2.6 Notices and Notifications
    - 4.2.7 Profile Management
  - 4.3 Log Management
  - 4.4 System Monitoring
  - 4.5 Business Extension Module
  - 4.6 Data Relationships and Deployment Results
- Chapter 5: Discussion and Limitations
  - 5.1 Key Findings
  - 5.2 Comparison with Design Goals
  - 5.3 Scope and Limitations of Investigation
  - 5.4 Future Verification Procedures
- Chapter 6: Conclusion
- References

---

## Chapter 1: Introduction

### 1.1 Background and Problem

When developing enterprise web applications, functions such as login, user management, menu management, authorization, and operation logging are required in almost all systems. However, rebuilding these for each project reduces the time available for developing the core business functions. From my experience working as a backend engineer in China, I felt that such repetitive work decreases development efficiency. Therefore, I aimed to create a development platform that provides common management functions, creating an environment where developers can focus on new business features.

Enterprise web applications refer to systems where company employees, managers, and partners register, view, and approve business data through browsers. The content varies by company and department.

Examples of enterprise web applications include: HR systems handling employee information, hiring/resignation/transfers, salary/bonuses, attendance, leave requests and approvals, performance evaluations, and year-end adjustments. Expense reimbursement systems handling transportation and entertainment expense requests, receipt attachments, approvals, and integration with accounting systems. Workflow and approval systems handling application creation, approval routing, approval/rejection, proxy approval, and progress tracking. Accounting and financial management systems handling journal entries, general ledgers, receivables/payables, monthly closing, and budget management.

Sales management systems managing customers, quotations, orders, inventory, billing, and sales aggregation. Purchasing and procurement systems handling purchase requests, quotation comparisons, ordering, delivery, inspection, and payment. Inventory management systems handling receiving/shipping, stock quantities, inventory counts, warehouses, and reorder point management. Production management systems handling production planning, bills of materials (BOM), process management, actual results, and quality management.

Customer relationship management (CRM) systems recording customer information, negotiations, inquiries, and response history, with analysis capabilities. Document management systems handling document registration, version control, approval, full-text search, and access control. Project management systems managing projects, tasks, progress, man-hours, costs, and resource planning. Recruitment management systems supporting job postings, applicants, selection processes, interviews, offers, and onboarding. Corporate portals providing announcements, bulletin boards, schedules, internal documents, and application menus.

While these systems handle different business operations, they commonly require user login, organization and user management, role-based operational permissions, data scope based on department or user, operation logging, announcements, and monitoring for failures. This study aims to provide these common components as a platform, with business functions like HR systems and expense reimbursement to be added and modified by each user.

Managing corporate information requires managing not only users but also departments, posts, roles, menus, and data visibility scope. When system problems occur, operation logs, login history, currently logged-in users, database connection status, server status, and cache status need to be investigated. This project aimed to make these management and monitoring functions available from a single management screen, and to define a clear place where project-specific business functions can be added.

A management screen alone does not protect data. Simply hiding menus from the screen does not prevent direct API calls, and a user who is allowed to open a screen is not necessarily allowed to see all records on that screen. Therefore, screens, APIs, data storage, and deployment methods need to be investigated together.

### 1.2 Purpose and Scope

This study aims to compare design goals with current implementation for authentication/authorization, system management, log management, and system monitoring, and to organize remaining issues. Specific target functions include user management, role management, menu management, department management, post management, dictionary management, parameter settings, notices/notifications with read status, operation logs, login history, online users, Druid data monitoring, server monitoring, and cache information.

The deployment configuration consists of a multi-stage Docker build, Docker Hub, a Linux server reached over SSH, MySQL, and Redis. The frontend is built with Next.js and communicates with the backend through a rewrite rule configured by `BACKEND_URL`. Reverse proxy, TLS certificate, and DNS configuration are not stored in the repository, so they are outside the scope of code-level verification.

The system assumed in this study has a configuration where employees enter through a common login screen, use business functions and common functions with menus according to their permissions, and administrators manage users, permissions, logs, and monitoring. Figure 1-1 shows the relationship between assumed users and functions. Common functions and management/monitoring functions are provided by the platform, while business functions like HR systems and expense reimbursement are parts developed and modified by each user.

```mermaid
usecase-beta
direction LR

actor Employee("Employee / Approver")
actor SystemAdmin("System Administrator")

systemBoundary CommonBoundary["Common Functions: Platform"]
  Login("Login and use menus according to permissions")
  Profile("Update own profile and password")
end

systemBoundary BusinessBoundary["Business Functions: Developed/Modified per User"]
  Business("Use business functions: HR, Expenses, Sales, etc.")
end

systemBoundary AdminBoundary["Management/Monitoring Functions: Platform"]
  OrgAdmin("Manage users, roles, menus, departments, posts, dictionaries, parameters, notices")
  Audit("View operation logs, login history, online users, and monitoring information")
end

Employee --> Login
Employee --> Profile
Employee --> Business
SystemAdmin --> OrgAdmin
SystemAdmin --> Audit
```

**Figure 1-1: Use Case Diagram of the Assumed System**

Figure 1-2 shows the module structure of the system as an architecture diagram. The foundation consists of frameworks like Kotlin, Spring Boot, Spring Security, Spring Data JPA, Next.js, middleware like MySQL and Redis, and execution/deployment infrastructure like Docker and GitHub Actions. The platform part consists of common functions developed in this study, while project-specific development parts are business-specific functions. Arrows between representative services represent the relationship where business parts use platform parts, and platform parts use foundation parts.

```mermaid
architecture-beta
group foundation(cloud)[Foundation: Frameworks / Middleware]
group platform(cloud)[Platform: Generic Parts from This Study]
group business(cloud)[User-Specific Development/Modification Parts]

service spring(server)[Kotlin / Spring Boot / Security] in foundation
service data(database)[JPA / MySQL / Redis] in foundation
service frontend(server)[Next.js 14 / React / Ant Design] in foundation
service deploy(cloud)[Docker / GitHub Actions] in foundation

service auth(server)[Authentication / Permissions / Data Scope] in platform
service admin(server)[Organization / Management / Audit] in platform
service monitor(server)[Monitoring / Cache / Online Users] in platform
service ui(server)[Common Screens] in platform

service biz(server)[Business Functions: HR, Expenses, Sales] in business

junction j1 in platform
junction j2 in platform
junction j3 in platform
junction j4 in platform
junction j_data in foundation

biz:B --> T:j1
j1:B --> T:auth
j1:R -- L:j2
j2:R -- L:j3
j3:R -- L:j4
j4:B --> T:ui

auth:B --> T:spring
deploy:R --> L:spring
spring:R --> L:data
admin:B --> T:data
data:R -- L:j_data
monitor:B --> T:j_data
ui:B --> T:frontend
```

**Figure 1-2: Module Structure of Foundation, Platform, and Business Parts (Architecture Diagram)**

This study examines these functions and deployment configurations at the code level.

### 1.3 Structure of This Report and Results

Section 1.2 presented the use cases and module structure of the assumed system. Chapter 2 explains the functions required for the management platform and the technologies used. In particular, it describes what common functions are, why they are needed, and what Spring Boot, Spring Security, Spring Data JPA, and Next.js provide versus what developers must implement. It also explains how menus are generated from the database and how notice read status is stored, and it covers the deployment method using Docker and GitHub Actions. Chapter 3 explains the development and research methods. Chapter 4 presents implementation details and verification results for each function. Chapter 5 discusses what was achieved and remaining issues, and Chapter 6 concludes.

## Chapter 2: Literature Review

### 2.1 Functions Required for Management Platform

This project uses Kotlin 2.0.21 (JVM target 1.8), Spring Boot 2.1.18, Spring Security, Spring Data JPA/Hibernate, JWT, MySQL, Redis, and Druid for the backend, and Next.js 14, React 18, TypeScript, Ant Design 5, and Ant Design ProComponents for the frontend [4]. This allows user management, department management, logs, monitoring, and notices to be integrated into a single platform.

The management platform handles not only basic information like users, roles, departments, and posts, but also system settings, announcements, operation logs, login history, and monitoring information. "Which operations are allowed" is determined by roles. Meanwhile, "which data is visible" is determined by department or user ownership. Since these two have different roles, what to verify in screens, APIs, and data searches must be separated.

#### 2.1.1 Definition and Necessity of Common Functions

Common functions here refer to functions used similarly across many business systems. The common functions in this project can be organized into six categories: authentication/authorization, organization management, system settings, auditing, monitoring, and business extension support. These functions exist in any company or organization, regardless of business content varying by project.

The main common functions in this system can be organized into the following six categories:

- **Authentication/Authorization category:** Login/logout (username and password verification with BCrypt, JWT issuance, storing login information in Redis), permission management (mapping roles to menus/operations, API permission verification), data scope (limiting search results by department or user), and profile management (nickname, password, avatar).
- **Organization management category:** User/department/post management (registration, modification, deletion of organizational information and users, including parent-child department relationships).
- **System settings category:** Role/menu/dictionary/parameter management (management of permission units, screen configuration, selection options, and system configuration values).
- **Auditing category:** Operation logs and login history (recording who did what operation when, and login success/failure), including export and deletion.
- **Monitoring category:** Online users, Druid, server, and cache (investigating current status, with forced logout when necessary).
- **Business extension category:** A separate module and a sample tree table demonstrating how a project-specific controller, service, DAO, and domain are added while reusing platform authentication, permissions, Excel export, and logging.

The reasons why these common functions are necessary can be explained from three perspectives:

First, improving development efficiency. Login verification, permission checking, and operation logging are always needed in any system. Implementing these from scratch every time results in similar code repeated across many projects, wasting developer time. By preparing a common platform, developers can focus on core business functions.

Second, ensuring quality and consistency. If login verification methods vary by screen or developer, verification may be missed on some screens. If log and error formats are not unified, investigation becomes difficult when problems occur. Using a common platform ensures security mechanisms are maintained at a certain level, and maintenance personnel only need to understand fixed patterns.

Third, ease of long-term maintenance. Enterprise systems are typically used for years. If common functions are unified, security updates, responses to legal changes, and introduction of new technologies can be done without individually modifying all affected projects. Improving common functions automatically benefits all systems using them.

Without this, similar code increases, and implementation methods vary by developer. By establishing common rules in advance, quality can be maintained consistently, and long-term maintenance becomes easier.

#### 2.1.2 Framework-Provided vs Developer-Implemented Functions

While Spring Boot, Spring Security, Spring Data JPA, and Next.js are used to improve development efficiency, simply installing them does not create a complete management system. What each framework provides versus what developers must implement themselves is as follows:

**Spring Boot provides:** dependency management, auto-configuration, embedded Tomcat, logging infrastructure, transaction infrastructure, and configuration binding. In this project, `DataSourceAutoConfiguration` is explicitly excluded and a `DynamicDataSource` is created manually, because the connection pool and master/slave datasource selection are configured by the application rather than by auto-configuration.

**Developers must implement:** domains like users/departments/roles, JPA repositories and specifications, native SQL for joins and data scope, service registration/update/deletion rules, API path design, unified response and error format (`AjaxResult`, `TableDataInfo`, `GlobalExceptionHandler`), operation log recording processing, and menu-to-route conversion.

**Spring Security provides:** the HTTP request authentication/authorization framework, method-level permission verification with `@EnableGlobalMethodSecurity`, and secure password storage via `BCryptPasswordEncoder`.

**Developers must implement:** JWT issuance and verification filters, storing login information in Redis, the `@ss.hasPermi(...)` permission bean, defining which operations are permitted for which roles, building SQL for data scope restrictions, and ownership checks such as "only update my own profile" (which the current profile endpoint does not yet enforce; see Section 4.2.7).

**Spring Data JPA provides:** repository interfaces, derived query methods, pagination and sorting, transaction management, and Criteria/Specification support [2].

**Developers must implement:** entity mapping and table/column names, `Specification` objects for conditional searches, native queries with `Transformers.aliasToBean` for multi-table pagination, conversion of native scalar types (for example `BigInteger` to `Long`), and appending the data scope SQL fragment to custom queries.

**Next.js provides:** the App Router, server and client components, route-based code splitting, and rewrite rules that proxy `/api/*` to the backend [3].

**Developers must implement:** reading the token cookie and redirecting unauthenticated users, fetching `/getInfo` and `/getRouters` after login, building the ProLayout menu from the response, mapping menu paths to directories, a common `fetchApi` wrapper that attaches the Bearer token and handles `code == 401`, and form validation and table configuration.

Spring Boot automatically configures based on selected libraries, but business data and processing flow are designed by developers. REST API path design, unified error format, and operation log recording are not automatically done by Spring Boot. Spring Security provides the authentication/authorization framework, but JWT issuance and verification, storing and invalidating login information in Redis, and building SQL to limit search results by department are implemented by developers. Spring Data JPA reduces boilerplate for simple CRUD, but the multi-table user search and the data scope condition are written as native SQL. Next.js provides routing, but post-login menu retrieval, dynamic menu construction, and handling when login expires are implemented by developers.

Therefore, when using common functions, the framework's provided scope must be correctly understood, and missing parts must be supplemented.

### 2.2 Login, Data Visibility, and Menu/Notice Handling

#### 2.2.1 Role-Based Permissions and Data Scope

This system adopts RBAC (Role-Based Access Control), assigning roles to users and determining permissions through roles. Roles have configurable menus and operations. User-role and role-menu relationships are stored in the database. Menus are selected on screens, and operation permissions are verified on the server. Data visibility by department is restricted by adding conditions to search criteria.

Spring Security's official documentation separates HTTP request permission verification from process-level permission verification [1]. This system adds processing to narrow search results by department or user scope. Being able to use a function is not the same as being able to view all data for that function. The data scope values used here are: all data, custom departments, own department, own department and below, and self only. For a user with multiple roles, the conditions are combined with `OR`, and the presence of a role with "all data" removes the restriction.

In this implementation, the data scope is produced by an AOP aspect and written into the request object's `params["dataScope"]`. The user list query is a native SQL query, so it must explicitly append that fragment; otherwise the scope would be calculated but not applied. This is a fragile point: every new custom query that backs a scoped list must remember to include the fragment.

#### 2.2.2 Dynamic Menus and Routes from the Database

The frontend does not hard-code the management menu. After login, it calls `/getRouters`, which returns a tree of `RouterVo` objects built from `sys_menu` rows visible to the user's roles. Each menu has a type: directory (`M`), menu (`C`), or button (`F`). Only directories and menus become routes; buttons contribute permission strings such as `system:user:add`.

Because the App Router uses the file system, the frontend must keep a directory whose path matches the parent and child menu `path` values. For example, a menu with `path = user` under a parent with `path = system` requires `app/(business)/system/user/page.tsx`. If the database and the directory structure diverge, the menu appears but navigation fails. Icons are mapped by name after removing hyphens, so a new icon must also be added to `IconMap`.

This design makes menu changes possible without redeploying the frontend, but it creates a coupling between database rows and directory names that is not checked at build time.

#### 2.2.3 Notice Read Status per User

Notices are global records in `sys_notice`, while read state is per user in `sys_notice_read`. The read table has a unique constraint on `(user_id, notice_id)`, and insertion uses `INSERT IGNORE`, so repeated reads do not create duplicates. The header displays the five newest active notices with an `isRead` flag and allows marking one or all as read. Deleting a notice also deletes its read records.

The unread count shown in the header is computed from the five displayed notices, not from all active notices. The repository contains a separate count query for all unread notices, but the current controller does not use it. Therefore, the badge means "unread among the five newest", which must be explained on screen or changed to the full count.

### 2.3 Technologies Used for Deployment

The backend is packaged as a Spring Boot JAR and containerized with a multi-stage Docker build [5]. The build stage uses `maven:3.9-eclipse-temurin-8`, and the runtime stage uses `eclipse-temurin:8-jre-jammy`. This choice is deliberate: the older `maven:3.8-openjdk-8-slim` and `openjdk:8-jre-slim` images are no longer maintained or no longer exist on Docker Hub. The runtime image creates a non-root user, prepares the log and upload directories, sets `SERVER_PORT=8080`, and starts the JAR with container-aware JVM options.

CI/CD uses GitHub Actions [6]. A push to the `master` branch (excluding frontend, docs, and Markdown changes) starts a build job that compiles with JDK 8, packages the JAR, and uploads it as an artifact. A separate deploy job builds the Docker image from the repository, pushes `latest` and the commit SHA tags to Docker Hub, then connects to the deployment host over SSH, pulls the image, removes the old container, and starts a new one with an environment file.

The frontend uses Next.js rewrites: `/api/:path*` is forwarded to `${BACKEND_URL}/:path*`, with a special rule for `/api/system/user` because the backend endpoint ends with a slash. `BACKEND_URL` is read from `frontend/.env.local` and falls back to `http://localhost:8848` with a warning. The repository does not contain Nginx, TLS, DNS, or Vercel configuration, so those parts are not verified here.

## Chapter 3: Research Methodology

### 3.1 Development and Evaluation Methods

Management functions, log functions, monitoring functions, and the business extension module were developed using Kotlin 2.0.21, Spring Boot 2.1.18, and Next.js 14. Code was examined for screens, APIs, and data processing, comparing with design goals. Investigation proceeded in the following order:

First, each function (authentication, system management, log management, system monitoring, business extension) was categorized. Next, the flow from screen operations to API responses and database access was verified. Then, permission verification, operation logs, data visibility scope, and transaction processing for registration and updates were investigated. Furthermore, storage locations for login information, notice read state, and cache were verified. Finally, the Dockerfile, GitHub Actions workflow, and frontend rewrite rules were compared with deployment goals.

In addition to reading code, manual E2E test-case documents were prepared under `docs/e2e/`. Each document lists preconditions, steps, and expected results for a screen (for example, the notice page, user page, role page, menu page, monitoring pages, and profile page). These documents describe how the screens should behave, but they are not executable tests and there is no record in the repository that all cases were executed.

This investigation confirmed not just the existence of screens, but also API permission settings, data storage methods, and deployment configuration.

### 3.2 Evaluation Criteria

Implementation status was evaluated using three criteria. "Implementation confirmed" when screens or APIs and main processing exist in code with verified data flow. "Partial confirmation" when processing exists but a planned method or security cannot be fully verified, or when a screen calls an endpoint that does not exist. "Unconfirmed" when stated in goals but cannot be verified from code or deployment results. Reading code alone cannot determine if APIs actually succeed, operate stably for long periods, or are successfully deployed to a server. Therefore, these are distinguished in descriptions.

## Chapter 4: Implementation and Results

### 4.1 Overall Architecture, Data, and Login

The backend is a multi-module Maven project written in Kotlin. `assignment-admin` contains the runnable application and REST controller layer, `assignment-framework` contains authentication/authorization/JWT/Redis/Druid configuration, aspects, and exception handling, `assignment-system` contains system domains, DAOs, and services, `assignment-common` contains shared annotations, constants, utilities, DTOs, and core entities, and `assignment-business` contains business-specific code. The frontend is a TypeScript application using Next.js 14 App Router, React 18, Ant Design 5, and ProComponents, with a common `fetchApi` wrapper for API communication.

Figure 4-1 shows the main processing flow verifiable in code. MySQL and Redis are configured connection destinations, not indicating operation on a specific cloud.

```mermaid
flowchart TD
    U["User"] --> V["Next.js Management Screen"]
    V --> A["Spring Boot API"]
    A --> S["System / Business Services"]
    S --> M[("MySQL")]
    A --> R[("Redis: login state, cache, captcha")]
    A --> D["Druid / OSHI monitoring"]
    A --> X["Excel export / file upload"]
```

**Figure 4-1: Relationship of Screens, APIs, Storage, and Monitoring in Current Code**

Login verification uses Spring Security. `JwtAuthenticationTokenFilter` examines the JWT in requests, and `TokenService` uses the identifier in the JWT to retrieve login information from Redis. Then authorization rules set in `SecurityConfig` and method-level permission verification via `@PreAuthorize` are applied. Data visibility scope (department or user) is added to search conditions via AOP using the `@DataScope` annotation.

The following shows the process of obtaining the login user in `JwtAuthenticationTokenFilter`:

```kotlin
override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
    val loginUser = tokenService!!.getLoginUser(request)
    if (isNotNull(loginUser) && isNull(getAuthentication())) {
        tokenService.verifyToken(loginUser!!)
        val authenticationToken = UsernamePasswordAuthenticationToken(loginUser, null, loginUser.authorities)
        authenticationToken.details = WebAuthenticationDetailsSource().buildDetails(request)
        SecurityContextHolder.getContext().authentication = authenticationToken
    }
    chain.doFilter(request, response)
}
```

The following shows the process of retrieving login information from Redis using the JWT identifier in `TokenService`:

```kotlin
fun getLoginUser(request: HttpServletRequest): LoginUser? {
    val token = getToken(request)
    if (isNotEmpty(token)) {
        try {
            val claims = parseToken(token)
            val uuid: String? = claims.get(Constants.LOGIN_USER_KEY) as? String
            if (uuid == null) {
                return null
            }
            val userKey = getTokenKey(uuid)
            return redisCache!!.getCacheObject<LoginUser>(userKey)
        } catch (e: Exception) {
            return null
        }
    }
    return null
}
```

`TokenService` stores the login object under `login_tokens:<uuid>` with a 30-minute expiration and refreshes it when less than 20 minutes remain. The JWT itself contains only the UUID key, so deleting the Redis entry invalidates the token even if the JWT signature is still valid.

Figure 4-2 shows the login and token issuance flow.

```mermaid
sequenceDiagram
    participant U as Browser
    participant C as SysLoginController
    participant S as SysLoginService
    participant A as AuthenticationManager
    participant D as UserDetailsServiceImpl
    participant T as TokenService
    participant R as Redis
    participant M as MySQL

    U->>C: POST /login (username, password, captcha)
    C->>S: login(username, password, code, uuid)
    alt Captcha enabled
        S->>R: Read and delete captcha_codes:<uuid>
        R-->>S: Captcha value
    end
    S->>A: authenticate(UsernamePasswordAuthenticationToken)
    A->>D: loadUserByUsername
    D-->>A: LoginUser with BCrypt password and authorities
    alt Password mismatch
        A-->>S: BadCredentialsException
        S->>M: Record login failure asynchronously
        S-->>C: UserPasswordNotMatchException
    else Password matches
        A-->>S: Authenticated LoginUser
        S->>M: Record login success asynchronously
        S->>T: createToken(loginUser)
        T->>R: Set login_tokens:<uuid> (30 minutes)
        T-->>S: Signed JWT containing the UUID
        S-->>C: JWT
    end
    C-->>U: AjaxResult { token }
```

**Figure 4-2: Login and Token Issuance Flow**

In `SecurityConfig`, login and captcha are anonymous, static resources, profile files, downloads, Swagger, and Druid are permitted, while other requests require authentication. CSRF is disabled and the session policy is stateless because authentication is token-based.

```kotlin
httpSecurity
    .csrf().disable()
    .exceptionHandling().authenticationEntryPoint(unauthorizedHandler).and()
    .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
    .authorizeRequests()
    .antMatchers("/login", "/captchaImage").anonymous()
    .antMatchers(HttpMethod.GET, "/*.html", "/**/*.html", "/**/*.css", "/**/*.js").permitAll()
    .antMatchers("/profile/**").anonymous()
    .antMatchers("/common/download**").anonymous()
    .antMatchers("/swagger-ui.html", "/swagger-resources/**", "/webjars/**", "/*/api-docs").anonymous()
    .antMatchers("/druid/**").anonymous()
    .anyRequest().authenticated()
    .and()
    .headers().frameOptions().disable()
```

If login information stored in Redis disappears, even a valid JWT cannot determine login status. Therefore, Redis failures and administrator-initiated forced logouts need to be tested separately from normal screen errors.

Figure 4-3 shows the flow of processing for APIs requiring login.

```mermaid
sequenceDiagram
    participant U as User Screen
    participant A as JWT Filter / TokenService
    participant R as Redis
    participant F as Requested Function
    U->>A: Request with Bearer token
    A->>A: Verify JWT and extract UUID
    alt JWT invalid or not specified
        A-->>U: Reject as unauthenticated
    else JWT can be verified
        A->>R: Get login information for UUID
        R-->>A: Login object or null
        alt Login information does not exist
            A-->>U: Reject as unauthenticated
        else Login information exists
            A->>F: Continue with authentication and authorities
            F-->>U: Response according to permission verification and business processing
        end
    end
```

**Figure 4-3: Authentication on Request Using JWT and Redis**

Figure 4-4 shows permission verification when obtaining a list. First, whether the role has permission for that operation is verified. If necessary, department or user conditions are added to the search. When viewing or updating individual data, whether there is permission to handle that data must also be verified.

```mermaid
flowchart TD
    U["Authenticated User"] --> R["Reference assigned roles and operation permissions"]
    R --> P{"Can the requested operation be permitted?"}
    P -->|No| X["Reject with HTTP 403 / error result"]
    P -->|Yes| D{"Is it a list with data scope control?"}
    D -->|Yes| S["Reflect department/user conditions in search"]
    D -->|No| Q["Use this function's search criteria"]
    S --> E["Search target data"]
    Q --> E
    E --> V["Return search results to screen"]
```

**Figure 4-4: Operation Permissions via Roles and Data Visibility Scope**

The following shows the data scope conversion in `DataScopeAspect`:

```kotlin
for (role in user.roles!!) {
    val dataScope = role!!.dataScope
    if (DATA_SCOPE_ALL == dataScope) {
        sqlString = StringBuilder()
        break
    } else if (DATA_SCOPE_CUSTOM == dataScope) {
        sqlString.append(format(
            " OR {}.dept_id IN ( SELECT dept_id FROM sys_role_dept WHERE role_id = {} ) ",
            deptAlias, role.roleId))
    } else if (DATA_SCOPE_DEPT == dataScope) {
        sqlString.append(format(" OR {}.dept_id = {} ", deptAlias, user.deptId))
    } else if (DATA_SCOPE_DEPT_AND_CHILD == dataScope) {
        sqlString.append(format(
            " OR {}.dept_id IN ( SELECT dept_id FROM sys_dept WHERE dept_id = {} or find_in_set( {} , ancestors ) )",
            deptAlias, user.deptId, user.deptId))
    } else if (DATA_SCOPE_SELF == dataScope) {
        if (StringUtils.isNotBlank(userAlias)) {
            sqlString.append(format(" OR {}.user_id = {} ", userAlias, user.userId))
        } else {
            sqlString.append(" OR 1=0 ")
        }
    }
}
if (StringUtils.isNotBlank(sqlString.toString())) {
    val params = joinPoint.getArgs()[0]
    if (isNotNull(params) && params is BaseEntity) {
        (params as BaseEntity).params!!.put(DATA_SCOPE, " AND (" + sqlString.substring(4) + ")")
    }
}
```

Because the user list is a native query, the fragment must be appended explicitly in `SysUserDaoCustomImpl`:

```kotlin
if (null != req.params!!.get("beginTime")) {
    sql.append("   AND date_format(u.create_time,'%y%m%d') >= date_format(?,'%y%m%d') ")
    params.add(req.params!!.get("beginTime"))
}
if (null != req.params!!.get("endTime")) {
    sql.append("   AND date_format(u.create_time,'%y%m%d') <= date_format(?,'%y%m%d') ")
    params.add(req.params!!.get("endTime"))
}
sql.append(req.params!!.getOrDefault("dataScope", ""))
```

### 4.2 System Management

In system management, when receiving operations from screens, permissions and necessary conditions are verified, then data is saved or searched. The following explains processing by function.

#### 4.2.1 User Management

User management can search, register, modify, delete, change status, reset password, and import/export data. Departments, posts, and roles are saved together with users. Saving users first alone may cause information mismatch, so associations are updated in the same transaction. Lists are searched with department or user scope.

The following shows processing to save a user and its post/role associations in the same transaction:

```kotlin
@Transactional(rollbackFor = [Exception::class])
override fun insertUser(user: SysUser?): Int {
    if (user == null) return BusinessBizCode.OPTION_SUCCESS.code
    if (userDao == null) {
        log.error("UserDao is not properly injected")
        return BusinessBizCode.OPTION_SUCCESS.code
    }
    // Add user information
    user.delFlag = CommonBizCode.DelFlag.NO.getCode()
    user.createTime = Date()
    user.createBy = username
    userDao.save<SysUser?>(user)
    // Add user-post association
    insertUserPost(user)
    // Add user and role association
    insertUserRole(user)
    return BusinessBizCode.OPTION_SUCCESS.code
}
```

Also, the user list uses `@DataScope` to restrict data scope:

```kotlin
@DataScope(deptAlias = "d", userAlias = "u")
override fun selectUserList(user: SysUser?): Page<SysUser?>? {
    val pageReq = buildPageRequest()
    if (userDao == null) {
        log.error("UserDao is not properly injected")
        return null
    }
    val pageNum = pageReq.pageNum
    val pageSize = pageReq.pageSize
    if (pageNum == null || pageSize == null) {
        log.error("Page request parameters are null")
        return null
    }
    val mixPage = userDao.findMixPage(user, PageRequest.of(pageNum - 1, pageSize))
    return mixPage
}
```

User import reads the initial password from `sys.user.initPassword`, encrypts it with BCrypt, and reports per-row success or failure. Deleting or modifying the super administrator (user ID 1) is rejected by `checkUserAllowed`. The user-role assignment screen (`/system/user/auth/[userid]`) exists, but it calls `/system/user/authRole/...`, which is not implemented in `SysUserController`; therefore this screen is only partially connected.

#### 4.2.2 Role Management

Role management can register, modify, delete, change status, and assign menus and departments. Data visibility scope is set separately through `/system/role/dataScope`. "Operations that can be done" and "data that can be seen" are different. Just because a screen is accessible doesn't mean all data is visible. After changing roles or data scope, cached login objects in Redis still contain the previous authorities until the token is refreshed or the user logs in again; this needs verification.

The following shows updating a role's data scope: the role is saved, existing department associations are removed, and the selected departments are inserted in one transaction.

```kotlin
@Transactional(rollbackFor = [Exception::class])
override fun authDataScope(role: SysRole?): Int {
    roleDao!!.save<SysRole?>(role)
    val existRoleDept = roleDeptDao!!.findByRoleId(role!!.roleId)
    if (!existRoleDept!!.isEmpty()) {
        roleDeptDao.deleteInBatch(existRoleDept)
    }
    return insertRoleDept(role)
}
```

The role-user assignment screen (`/system/role/auth/[roleid]`) calls `/system/role/authUser/allocatedList`, `unallocatedList`, `selectAll`, `cancelAll`, and `cancel`. These endpoints are not present in `SysRoleController`, so that screen is also only partially connected. Menu assignment itself is implemented through the role create/edit form and `roleMenuTreeselect`.

#### 4.2.3 Menu Management

Menu management can retrieve parent-child relationships, register, modify, delete, and change display order of menus. Display screens are determined according to logged-in user permissions. However, hiding menus does not prevent direct API use. The frontend does not evaluate the permission set for individual buttons; it only uses menus for navigation. Therefore, button-level hiding is not implemented, and the server-side `@PreAuthorize` check is the effective control. When adding new screens, menu and API permissions must also be set.

Menus are converted to routes by `buildMenus`:

```kotlin
override fun buildMenus(menus: MutableList<SysMenu?>?): MutableList<RouterVo?>? {
    if (menus == null) return mutableListOf()
    val routers: MutableList<RouterVo?> = LinkedList<RouterVo?>()
    for (menu in menus) {
        if (menu == null) continue
        val router = RouterVo()
        router.hidden = "1" == menu.visible
        router.name = getRouteName(menu)
        router.path = getRouterPath(menu)
        router.component = getComponent(menu)
        router.meta = MetaVo(menu.menuName, menu.icon, "1" == menu.isCache?.toString())
        val cMenus: MutableList<SysMenu>? = menu.children
        if (!cMenus.isNullOrEmpty() && UserConstants.TYPE_DIR == menu.menuType) {
            router.alwaysShow = true
            router.redirect = "noRedirect"
            router.children = buildMenus(cMenus.map { it }.toMutableList())
        }
        // The remaining branch only handles iframe-type menus.
        routers.add(router)
    }
    return routers
}
```

#### 4.2.4 Department Management and Post Management

Department management can retrieve parent-child relationships, register, modify, delete, and change display order. This parent-child relationship affects not just screen display but also whether child department data is visible. Therefore, moving or deleting departments affects subordinate departments and users. On insert, the `ancestors` path is built from the parent, and a child cannot be added under a disabled department:

```kotlin
val info: SysDept = sysDeptDao!!.findById(dept.parentId).orElse(SysDept())!!
if (UserConstants.DEPT_NORMAL != info.status) {
    throw CustomException("Department is disabled, adding is not allowed")
}
dept.ancestors = info.ancestors + "," + dept.parentId
dept.delFlag = CommonBizCode.DelFlag.NO.getCode()
dept.createTime = Date()
sysDeptDao.save<SysDept?>(dept)
```

Moving a department recalculates `ancestors` for its children through `updateDeptChildren`. The code calls `updateParentDeptStatus` when a department is set to normal status, but that method only reloads and re-saves the department itself, so the intended "enable the parent chain" behavior is not actually implemented. The data scope query uses `find_in_set(?, ancestors)`, which is MySQL-specific.

Post management can search, register, modify, delete, and export. Posts are job information for users, separate from roles that determine permissions.

Figures 4-5 and 4-6 summarize the organization and permission tables described above.

```mermaid
erDiagram
    sys_user ||--o{ sys_user_role : "has"
    sys_user ||--o{ sys_user_post : "has"
    sys_user }o--|| sys_dept : "belongs to"
    sys_user }o--o{ sys_post : "holds"

    sys_user {
        bigint user_id PK "User ID"
        bigint dept_id FK "Department ID"
        varchar user_name "User Account"
        varchar nick_name "User Name"
        varchar email "Email Address"
        varchar phonenumber "Phone Number"
        char sex "Gender"
        varchar avatar "Avatar"
        varchar password "BCrypt Password"
        char status "Account Status"
        char del_flag "Delete Flag"
        varchar login_ip "Last Login IP"
        datetime login_date "Last Login Time"
        varchar create_by "Creator"
        datetime create_time "Created Time"
        varchar remark "Remarks"
    }
    sys_dept {
        bigint dept_id PK "Department ID"
        bigint parent_id FK "Parent Department ID"
        varchar ancestors "Ancestor List"
        varchar dept_name "Department Name"
        int order_num "Display Order"
        varchar leader "Leader"
        varchar phone "Phone Number"
        varchar email "Email Address"
        char status "Department Status"
        char del_flag "Delete Flag"
    }
    sys_post {
        bigint post_id PK "Post ID"
        varchar post_code "Post Code"
        varchar post_name "Post Name"
        int order_num "Display Order"
        char status "Status"
    }
    sys_user_role {
        bigint user_id FK "User ID"
        bigint role_id FK "Role ID"
    }
    sys_user_post {
        bigint user_id FK "User ID"
        bigint post_id FK "Post ID"
    }
```

**Figure 4-5: User, Department, and Post Data Relationships**

```mermaid
erDiagram
    sys_role ||--o{ sys_user_role : "assigned to"
    sys_role ||--o{ sys_role_menu : "has"
    sys_role ||--o{ sys_role_dept : "has"
    sys_menu ||--o{ sys_role_menu : "granted by"

    sys_role {
        bigint role_id PK "Role ID"
        varchar role_name "Role Name"
        varchar role_key "Role Permission String"
        int role_sort "Display Order"
        char data_scope "Data Scope"
        char status "Role Status"
        char del_flag "Delete Flag"
        varchar remark "Remarks"
    }
    sys_menu {
        bigint menu_id PK "Menu ID"
        bigint parent_id FK "Parent Menu ID"
        varchar menu_name "Menu Name"
        int order_num "Display Order"
        varchar path "Route Path"
        varchar component "Component Path"
        varchar perms "Permission Identifier"
        varchar icon "Menu Icon"
        char menu_type "M directory / C menu / F button"
        char visible "Visibility"
        char status "Status"
    }
    sys_role_menu {
        bigint role_id FK "Role ID"
        bigint menu_id FK "Menu ID"
    }
    sys_role_dept {
        bigint role_id FK "Role ID"
        bigint dept_id FK "Department ID"
    }
```

**Figure 4-6: Role and Menu Permission Data Relationships**

#### 4.2.5 Dictionary Management and Parameter Settings

Dictionary management can register, modify, delete categories and options, retrieve by type, and refresh the cache. Parameter settings can search, register, modify, delete, and refresh the cache. Original data is in MySQL, with read copies in Redis using the prefixes `sys_dict:` and `sys_config:`. When a value is updated or deleted, the cache entry is updated or removed; a full refresh deletes all keys with the prefix.

The frontend calls `/system/config/refreshCache` and `/system/dict/type/refreshCache`, but the controllers expose `/clearCache`. As a result, the refresh button on these screens is not connected to the implemented endpoint. This is an endpoint naming mismatch, not a missing service method.

If Redis is not updated or deleted after changes, old values remain. While update processing exists, whether the same value is always maintained if errors occur cannot be determined from code reading alone.

#### 4.2.6 Notices and Notifications

Notices can be registered, modified, and deleted, with read status recorded per user. The screen displays the 5 newest items and their read status. Marking as read is implemented with `INSERT IGNORE` into `sys_notice_read`, and deleting a notice also deletes its read records.

The following shows the header list and mark-read processing:

```kotlin
@GetMapping("/listTop")
fun listTop(): AjaxResult {
    val userId = getUserId()
    val list = noticeReadService!!.selectNoticeListWithReadStatus(userId, 5)
    val unreadCount = list.count { !it.isRead }
    val result = AjaxResult.success(list)
    result["unreadCount"] = unreadCount
    return result
}

@PostMapping("/markRead")
fun markRead(noticeId: Long): AjaxResult {
    val userId = getUserId()
    noticeReadService!!.markRead(noticeId, userId)
    return success()
}
```

The repository layer ignores duplicate reads:

```kotlin
@Modifying
@Query(
    value = "INSERT IGNORE INTO sys_notice_read (notice_id, user_id, read_time) VALUES (:noticeId, :userId, NOW())",
    nativeQuery = true
)
fun insertNoticeRead(@Param("noticeId") noticeId: Long, @Param("userId") userId: Long): Int
```

As described in Section 2.2.3, the unread count is limited to the five displayed notices. `selectUnreadCount` in the DAO counts all unread active notices, but it is not used by the controller. The meaning of the badge needs to be clarified, or the controller should use the full count.

Figure 4-7 shows the two notice tables and their relationship.

```mermaid
erDiagram
    sys_notice ||--o{ sys_notice_read : "read by"
    sys_notice {
        int notice_id PK "Notice ID"
        varchar notice_title "Title"
        char notice_type "Type (1 notice, 2 announcement)"
        longblob notice_content "Content"
        char status "Status (0 normal, 1 closed)"
        varchar create_by "Creator"
        datetime create_time "Created Time"
        varchar update_by "Updater"
        datetime update_time "Updated Time"
        varchar remark "Remark"
    }
    sys_notice_read {
        bigint read_id PK "Read Record ID"
        int notice_id FK "Notice ID"
        bigint user_id FK "User ID"
        datetime read_time "Read Time"
    }
```

**Figure 4-7: Notice and Read-Record Data Relationships**

#### 4.2.7 Profile Management

Profile management is intended to let the logged-in user view and update their nickname, phone number, email, gender, password, and avatar. The screen and the password/avatar endpoints do use the login context, and updating the profile or password also updates the cached `LoginUser` in Redis, so the header and later requests see the new value without re-login. The password change verifies the old password with BCrypt and rejects reusing the same password. Avatar upload writes under the configured `assignment.profile` directory (`avatarPath` is `profile + "/avatar"`) and updates the user record and cache.

However, ownership is not enforced for the profile update itself. `SysProfileController.updateProfile` accepts a `SysUser` from the request body and passes it directly to `userDao.save(...)` without replacing `userId` with the authenticated user's ID:

```kotlin
@Log(title = "Profile", businessType = BusinessType.UPDATE)
@PutMapping
fun updateProfile(@RequestBody user: SysUser): AjaxResult {
    if (userService!!.updateUserProfile(user) > 0) {
        // ...
    }
}
```

Because the entity is saved by its primary key, a client that changes `userId` could attempt to update another user's record. Password change and avatar upload do use the login context and do not have this problem. The update endpoint should overwrite the ID and whitelist the editable fields on the server.

### 4.3 Log Management

Operation logs can be searched with conditions, exported to Excel, individually deleted, and bulk deleted. View, export, and delete operations each use different permissions. The operation log is recorded by the `@Log` aspect. The annotation supplies the module title and business type, while the aspect captures the operator, IP, URL, method, request parameters, result JSON, status, error message, and processing time. Writing is delegated to `AsyncManager`, so the request is not blocked by the log insert.

```kotlin
val operLog = SysOperLog()
operLog.status = BusinessStatus.SUCCESS.ordinal
val ip = getIpAddr(request)
operLog.operIp = ip
operLog.jsonResult = JSON.toJSONString(jsonResult)
operLog.operUrl = request.getRequestURI()
if (loginUser != null) {
    operLog.operName = loginUser.getUsername()
}
if (e != null) {
    operLog.status = BusinessStatus.FAIL.ordinal
    operLog.errorMsg = substring(e.message, 0, 2000)
}
operLog.method = className + "." + methodName + "()"
operLog.requestMethod = request.getMethod()
getControllerMethodDescription(joinPoint, controllerLog, operLog)
AsyncManager.me().execute(AsyncFactory.recordOper(operLog))
```

Login history is recorded asynchronously by `SysLoginService` for both success and failure, including captcha failures when the captcha is enabled. The login log screen supports list, export, single delete, and clean-all with the `monitor:logininfor:*` permissions. There is no account unlock function in the current code, even though a lock flag exists on `LoginUser`.

The following shows processing to verify operation log view permission and search by page:

```kotlin
@PreAuthorize("@ss.hasPermi('monitor:operlog:list')")
@GetMapping("/list")
fun list(operLog: SysOperLog?): TableDataInfo {
    val page = operLogService!!.selectOperLogList(operLog)
    return getDataTable(page!!)
}
```

These logs are useful for post-incident investigation. However, how many days to retain, whether to save elsewhere, how to prevent modification, and how to hide confidential information have not been determined. Since logs can be deleted from management screens, who can delete and where logs are retained need to be decided before operation. Request parameters are truncated to 2000 characters, but passwords or tokens included in a request body are not masked by the aspect.

Figure 4-8 shows the two tables used in log management.

```mermaid
erDiagram
    sys_oper_log {
        bigint oper_id PK "Log ID"
        varchar title "Module Name"
        int business_type "Business Type"
        varchar method "Method Name"
        varchar request_method "Request Method"
        int operator_type "Operator Type"
        varchar oper_name "Operator"
        varchar dept_name "Department Name"
        varchar oper_url "Request URL"
        varchar oper_ip "IP Address"
        varchar oper_location "Operation Location"
        varchar oper_param "Operation Parameters"
        varchar json_result "Result JSON"
        int status "Operation Status"
        varchar error_msg "Error Message"
        datetime oper_time "Operation Time"
        bigint cost_time "Processing Time"
    }
    sys_logininfor {
        bigint info_id PK "Visit ID"
        varchar user_name "User Account"
        varchar ipaddr "Login IP"
        varchar login_location "Login Location"
        varchar browser "Browser"
        varchar os "OS"
        char status "Login Status"
        varchar msg "Message"
        datetime login_time "Visit Time"
    }
```

**Figure 4-8: Log Management Data Relationships**

### 4.4 System Monitoring

Monitoring information is obtained from several locations. Logged-in users from Redis, database connections from Druid, server status from the Java runtime via OSHI, and cache information from Redis. Functions were investigated separately for information viewing versus state-changing functions like forced logout.

Logged-in users are read from Redis keys with the prefix `login_tokens:`. Forced logout deletes that user's record, which invalidates the corresponding JWT. This matches the JWT and Redis method explained in Section 4.1.

```kotlin
@PreAuthorize("@ss.hasPermi('monitor:online:forceLogout')")
@Log(title = "Online Users", businessType = BusinessType.FORCE)
@DeleteMapping("/{tokenId}")
fun forceLogout(@PathVariable tokenId: String): AjaxResult {
    redisCache!!.deleteObject(Constants.LOGIN_TOKEN_KEY + tokenId)
    return success()
}
```

Server monitoring collects CPU, memory, JVM, system, and disk information through OSHI. When running in containers, displayed values may not match the overall host values.

Druid monitoring is embedded as an iframe pointing to `/api/druid/login.html`, and `/druid/**` is permitted for anonymous access in `SecurityConfig`. The Druid stat-view servlet has its own login, but the defaults in `application-dev.yml` fall back to `root`/`root` through environment variables. Access to the Druid console therefore does not pass through the platform's JWT or permission checks. Allowing anonymous access to `/druid/**` is required for the iframe to work, but it also means that anyone who knows the URL can reach the console login page. The login credentials and network-accessible scope must be changed before production use.

Cache monitoring currently exposes only the `info` endpoint, which returns Redis `INFO`, `dbSize`, and command statistics:

```kotlin
@get:PreAuthorize("@ss.hasPermi('monitor:cache:list')")
val info: AjaxResult
    get() {
        val info = redisTemplate!!.execute<Any?>(RedisCallback { connection -> connection!!.info() }) as Properties?
        val commandStats = redisTemplate.execute<Any?>(RedisCallback { connection -> connection!!.info("commandstats") }) as Properties?
        val dbSize = redisTemplate.execute<Any?>(RedisCallback { connection -> connection!!.dbSize() })
        val result = HashMap<String?, Any?>(3)
        result.put("info", info)
        result.put("dbSize", dbSize)
        result.put("commandStats", pieList)
        return success(result)
    }
```

The cache list screen calls `/monitor/cache/getNames`, `getKeys`, `getValue`, `clearCacheName`, `clearCacheKey`, and `clearCacheAll`. These mappings do not exist in the current controller, so listing and deleting individual cache entries is not implemented. Only the summary information endpoint is available. Since Redis also contains login information, deleting keys would affect login status until users log in again; separating monitoring and deletion permissions is desirable.

### 4.5 Business Extension Module

The `assignment-business` module demonstrates how a project-specific function is added without modifying the platform modules. The sample `TestTree` follows the same layers as the system module: a Kotlin entity mapped to `test_tree`, a `JpaRepository` DAO, an `I*Service` interface with an implementation, and a controller extending `BaseController`. Permissions use the `business:tree:*` namespace, and mutating endpoints use `@Log`. Excel export reuses the common `ExcelUtil`.

```kotlin
@RestController
@RequestMapping("/business/tree")
class TestTreeController : BaseController() {
    @Autowired
    private val testTreeService: ITestTreeService? = null

    @PreAuthorize("@ss.hasPermi('business:tree:list')")
    @GetMapping("/list")
    fun list(testTree: TestTree?): AjaxResult {
        val list = testTreeService!!.findTestTreeList(testTree)
        return success(list)
    }

    @PreAuthorize("@ss.hasPermi('business:tree:add')")
    @Log(title = "test_tree", businessType = BusinessType.INSERT)
    @PostMapping
    fun add(@RequestBody testTree: TestTree): AjaxResult {
        testTreeService!!.save(testTree)
        return success()
    }
}
```

This module is a structural example rather than a finished feature. The `test_tree` table is not included in `sql/data.sql`, the menu rows for `business:tree:*` are not seeded, and there is no corresponding frontend page. Adding a real business function therefore requires the following steps: create the table, add menu and permission rows, create the frontend directory matching the menu path, and implement the screen.

### 4.6 Data Relationships and Deployment Results

User-role, role-menu, role-department, and user-post relationships are stored in database tables. Notice read state is linked by notice ID and user ID with a unique constraint. Operation logs and login history are in MySQL, login information and some cache in Redis. The database schema is maintained manually in `sql/data.sql`; Hibernate `ddlAuto` is `none` and no migration tool is used.

When creating containers, Maven packages are first built with JDK 8 in `maven:3.9-eclipse-temurin-8`, then the JAR is copied into `eclipse-temurin:8-jre-jammy`. The runtime image creates a non-root user, prepares `/home/assignment/logs` and `/home/assignment/uploadPath`, sets `SERVER_PORT=8080` and `ASSIGNMENT_PROFILE`, and starts the application with container-aware JVM options. The container therefore listens on 8080 even though the development configuration uses 8848.

GitHub Actions builds the backend on push to `master`, pushes the image to Docker Hub with `latest` and commit SHA tags, and connects to the deployment host over SSH to pull and restart the container. The host, user, and key are taken from repository secrets. Because the running container uses the `latest` tag, which commit is running is not directly visible on the host; the SHA tag exists in the registry but is not used by the deploy step.

The frontend build output is a standard Next.js application. API calls go to `/api/...`, which `next.config.js` rewrites to `BACKEND_URL`. The production value of `BACKEND_URL` must be supplied in the deployment environment; the repository only contains a local example. No Vercel, Nginx, TLS, or DNS configuration is present in the repository, so automatic frontend deployment and HTTPS termination could not be verified from code.

Figure 4-9 shows the deployment configuration that is verifiable from the repository.

```mermaid
flowchart TD
    B["Browser"] --> F["Next.js Frontend"]
    F -->|"/api/* rewrite (BACKEND_URL)"| N["Backend HTTP Endpoint"]
    N --> A["Docker Container: assignment-backend"]
    A --> D[("MySQL")]
    A --> R[("Redis")]
    G["GitHub Actions (master push)"] --> H["Docker Hub: latest + SHA"]
    H --> A
    S["SSH secrets: host / user / key"] --> A
```

**Figure 4-9: Deployment Configuration Verifiable from the Repository**

## Chapter 5: Discussion and Limitations

### 5.1 Key Findings

Management functions cannot be completed just by creating screens. Login verification, operation permissions, data visibility scope, and operation recording must be considered together. Current code updates user-role relationships together and uses permissions in both menus and APIs. Most administrative resources rely on operation permissions because they are global data, but the profile update endpoint accepts the user object from the client without forcing the authenticated user ID. This is a concrete case where the screen's intention (edit my own profile) is not enforced by the API.

The separation of operation permission and data scope is visible in the code: `@PreAuthorize` answers "may this user call this API", while `@DataScope` answers "which rows may this user see". The user list, role list, and department list use the latter, but custom SQL must append the generated fragment manually. This is easy to forget when adding a new query.

Monitoring functions are useful when problems occur. However, when data can be modified from monitoring screens, those permissions also need sufficient consideration. Forced logout deletes a Redis login entry and is recorded as an operation log. Cache deletion is not implemented beyond the summary endpoint, but the existing frontend suggests the intended design included per-key deletion. Since Redis contains both login information and cache, such deletion may affect login. Direct access to Druid also needs to be restricted.

The notice read table is a small but complete example of per-user state: a unique constraint, idempotent insert, a read-status join, and cleanup on delete. Its remaining issue is semantic rather than technical: the header count covers only the five newest notices.

The frontend is already written in TypeScript with strict checking, so remaining frontend work is not a language migration but permission-aware buttons, clear error display for unimplemented endpoints, and automated checks that every menu path has a matching directory.

### 5.2 Comparison with Design Goals

| Function | Evidence in code | Status |
|---|---|---|
| Login / logout | `SysLoginController`, `SysLoginService`, `TokenService`, `SecurityConfig`, `LogoutSuccessHandlerImpl` | Implementation confirmed |
| Role permissions | `@PreAuthorize("@ss.hasPermi(...)")`, `PermissionService`, `SysPermissionService` | Implementation confirmed |
| Data scope | `@DataScope`, `DataScopeAspect`, scoped user/role/department lists | Implementation confirmed, custom SQL must append the fragment |
| User management | CRUD, status, password reset, import/export, role/post association | Implementation confirmed; role assignment screen unconnected |
| Role management | CRUD, status, menu assignment, data scope | Implementation confirmed; role-user screen unconnected |
| Menu management | CRUD, tree, route building | Implementation confirmed |
| Department / post | CRUD, ancestors, tree select, post export | Implementation confirmed; the `updateParentDeptStatus` helper does not update parents |
| Dictionary / parameter | CRUD, type lookup, Redis cache | Implementation confirmed; refresh button endpoint mismatch |
| Notices | CRUD, top five with read status, mark read/all | Implementation confirmed; count limited to five |
| Profile | View, update, password change, avatar upload, Redis cache update | Partial; profile update does not enforce the authenticated user ID |
| Operation logs | `@Log` aspect, async insert, list/export/delete/clean | Implementation confirmed |
| Login history | Async record on success/failure, list/export/delete/clean | Implementation confirmed |
| Online users | Redis scan, filter, forced logout | Implementation confirmed |
| Server monitoring | OSHI-based `Server` model | Implementation confirmed |
| Druid monitoring | Iframe to `/druid/login.html`, anonymous `/druid/**` | Partial; access control not production-ready |
| Cache monitoring | Redis `info`, `dbSize`, command stats | Partial; list/delete endpoints missing |
| Business extension | `assignment-business` sample controller/service/DAO | Structural example only |
| Deployment | Dockerfile, GitHub Actions, Docker Hub, SSH | Backend confirmed; frontend/TLS/DNS not in repository |
| Automated tests | No `src/test`, no frontend test runner | Unconfirmed |

### 5.3 Scope and Limitations of Investigation

This study mainly investigated code and configuration files. Actual database, Redis, and deployment connections, and API success and permission errors were not tested. Whether the application operates stably for long periods and recovers from failures was not verified. Therefore, while code alone cannot claim production readiness, the structure of the deployment configuration was verified.

Several concrete gaps were found:

1. **Unimplemented endpoints called by screens.** The cache list page (`monitor/cacheList`) calls `getNames`, `getKeys`, `getValue`, `clearCacheName`, `clearCacheKey`, and `clearCacheAll`, but `CacheController` only provides `info`. The user-role assignment page calls `/system/user/authRole/...`, and the role-user assignment page calls `/system/role/authUser/...`; neither exists in the controllers. The config and dictionary pages call `/refreshCache`, while the backend exposes `/clearCache`. These screens can be opened but their actions cannot succeed.

2. **Button-level permissions are not implemented on the frontend.** The layout only uses the menu tree. The `permissions` array returned by `/getInfo` is not used to hide buttons, so a user who can open a page may see actions that the server will reject. This is safe only because the server checks permissions; the user experience is inconsistent.

3. **Profile update does not enforce ownership.** `PUT /system/user/profile` saves the `SysUser` supplied in the request body by primary key. A modified `userId` could target another account, and fields such as status or password are not restricted by a server-side whitelist. The endpoint should overwrite the ID with `getUserId()` and copy only editable fields.

4. **Druid exposure.** `/druid/**` is anonymous to support the iframe, and the stat-view login defaults to `root`/`root` in the development configuration. The URL is reachable outside the management screen.

5. **No automated tests.** There is no backend test source set and no frontend test script. The `docs/e2e/*.md` files are manual case descriptions, not executed tests.

6. **Manual schema management.** Hibernate does not create or migrate tables. `sql/data.sql` must be applied by hand, and some demonstration tables (`test_tree`) are not included.

7. **Framework versions.** Spring Boot 2.1.18 and JDK 8 are out of support. The project also depends on `javax.*` APIs, so upgrading to Spring Boot 3 requires a `jakarta.*` migration and a Kotlin/JVM target change.

8. **Development defaults.** `show-sql` is enabled, demo mode is enabled, the token secret has a default value, and seeded users share the same initial password hash. These are acceptable for local development but must be changed for production.

9. **Return values.** Several service methods return a fixed success code even when a DAO is missing or a row is not found, so `toAjax` cannot always distinguish success from a no-op. This reduces the value of the operation log's result field.

There are also things that cannot be determined from code verification alone. Long-term stable operation and behavior under concurrent access were not verified. Log retention period, permissible information in logs, and department-level permissions need to be decided through consultation with the organization.

### 5.4 Future Verification Procedures

Future work includes the following. On the backend, complete or remove the unimplemented endpoints so that every screen is connected, restrict Druid access and replace default credentials, mask sensitive request fields in operation logs, and add automated tests for permission and data scope behavior. On the frontend, use the permission set to control buttons, show clear errors for unsupported actions, and add a check that every `sys_menu` path has a matching route. On deployment, move from a single container with `latest` to an orchestrator such as Kubernetes to obtain auto-scaling, load balancing, and rolling updates, and add reverse proxy, TLS, and infrastructure configuration to the repository. Upgrading to a supported Spring Boot and JDK version is also necessary for long-term maintenance. An AI assistant module discussed in early planning is not present in the current repository; it remains future work and would require its own API, permission, storage, and streaming-response design.

## Chapter 6: Conclusion

This study compared design goals with code for an enterprise web application development platform. System management, log management, and monitoring functions have screens, APIs, and data processing. Login uses JWT and Redis, and operation permissions and data visibility scope are verified separately. Menus are generated from the database, notice read status is stored per user, and the `assignment-business` module shows where project-specific functions are added.

The Dockerfile and GitHub Actions workflow provide a reproducible backend build and deployment path. At the same time, the investigation found incomplete connections between some frontend screens and backend endpoints, anonymous access to the Druid console, and the absence of automated tests. These are reported as remaining issues. Future work includes completing those connections, securing monitoring access, adding automated verification, and migrating deployment to Kubernetes with a supported framework version.

## References

[1] Spring Security Project, Method Security, Spring Security Reference, https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html.

[2] Spring Data JPA, Reference Documentation, https://docs.spring.io/spring-data/jpa/reference/.

[3] Vercel, Next.js App Router Documentation, https://nextjs.org/docs/app.

[4] Ant Design, ProComponents Documentation, https://procomponents.ant.design/.

[5] Docker, Multi-stage builds, https://docs.docker.com/build/building/multi-stage/.

[6] GitHub, Workflow syntax for GitHub Actions, https://docs.github.com/en/actions/using-workflows/workflow-syntax-for-github-actions.
