# AGENTS.md

## Stack & layout

- Multi-module Maven backend: Kotlin 2.0.21 targeting JVM 1.8, Spring Boot 2.1.18 (Spring Security, Spring Data JPA/Hibernate, Redis, JWT). Frontend: Next.js 14 App Router + Ant Design Pro Components in `frontend/`.
- Backend entrypoint: `assignment-admin/.../edu/kcg/m25w7497/AssignmentApplication.kt`; port `8848`, context path `/`, active profile `dev`.
- Modules:
  - `assignment-admin`: app entrypoint, REST controllers, Swagger. No entities/services.
  - `assignment-framework`: security/JWT, `@DataScope`/`@Log`/`@WebLog` aspects, Druid dynamic datasource, Redis, global exception handler.
  - `assignment-system`: system DAOs/services/entities under `edu.kcg.m25w7497.system`.
  - `assignment-common`: shared utils, annotations, DTOs, `AjaxResult`, `TableDataInfo`, `BaseEntity`.
  - `assignment-business`: business code (currently demo `TestTree`); put new business features here with controller → service → DAO layers.
  - `frontend`: Next.js frontend.
- Non-obvious entity placement: core entities (`SysUser`, `SysRole`, `SysMenu`, `SysDept`, `SysDictData`, `SysDictType`) are in `assignment-common/.../common/core/domain/entity`, not `assignment-system`.
- `AssignmentApplication` excludes `DataSourceAutoConfiguration`; `DruidConfig` creates the primary `DynamicDataSource`. Do not re-enable auto-configuration or add a competing `DataSource` bean.

## Build & run

- `mvn` is not on PATH. The project targets JDK 8 (`jvmTarget=1.8`, `javax.*`); JDK 8 is at `D:\programming\jdk-8`, while default `java` is 25. Use the IDE MCP/build config for `AssignmentApplication`, or:
  ```powershell
  $env:JAVA_HOME = "D:\programming\jdk-8"
  $mvn = "D:\programming\IntelliJ IDEA 2024.3.2.2\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
  & $mvn clean install
  # single module with dependencies:
  & $mvn -pl assignment-admin -am package
  ```
  Set `MAVEN_OPTS=-Duser.language=en -Duser.country=US` for English Maven errors (default locale is ja_JP).
- Frontend commands always run inside `frontend/` (no root `package.json`):
  ```bash
  cd frontend
  npm run dev      # http://localhost:3000
  npm run lint
  npx tsc --noEmit
  npm run build
  npm run start    # note: runs `next build && next start`, not plain start
  ```
- Dev profile (`assignment-dev.yml`) requires env vars `DATABASE_IP_PORT`, `REDIS_HOST`, `REDIS_PORT` (no defaults; startup fails without them). Optional defaults: `DATABASE_USERNAME`/`DATABASE_PWD` = `root`/`root`, `REDIS_PWD` = `root`, `CAPTCHA_ENABLED` = `false`.
- Dev database is MySQL schema `kcg_assignment_web3` on the configured host (not `assignment`; `application-test.yml` is the separate hardcoded `127.0.0.1:13306/assignment` profile). MySQL and Redis are expected to run in Docker.
- No migration tool and Hibernate `ddlAuto: none`; apply `sql/data.sql` and other `sql/*.sql` files manually and update SQL when changing schema.
- Frontend env: `frontend/.env.local` sets `BACKEND_URL` (default fallback `http://localhost:8848`; `next.config.js` warns if missing).

## Backend conventions & gotchas

- Spring Boot 2.1 uses `javax.persistence.*` / `javax.servlet.*`, not `jakarta.*`.
- Root POM enables Kotlin `spring` (all-open) and `jpa` (no-arg) compiler plugins; don't add manual no-arg constructors/open modifiers solely for JPA/Spring.
- Existing Kotlin style: nullable `@Autowired private val service: Foo? = null` with `!!` at use sites; entities use native `var` properties, explicit no-arg constructors, and explicit `equals`/`hashCode`/`toString` (or `data class` for non-entities).
- Validation annotations on entities use getter targets (`@get:NotBlank`, `@get:Size`, `@get:Email`) so Bean Validation actually fires in Kotlin.
- Services: interface `I*Service` + `*ServiceImpl`; `@Transactional(readOnly = true)` on service classes, `@Transactional` on write methods. Controllers extend `BaseController`.
- DAOs extend `JpaRepository` (and `JpaSpecificationExecutor` when needed). Complex queries use one of: derived methods, `@Query(nativeQuery = true)`, Criteria `Specification`, or `*DaoCustom` + `*DaoCustomImpl` using `EntityManager.createNativeQuery` with `Transformers.aliasToBean(*Dto::class.java)`; if you add a custom impl, make the DAO interface extend the custom interface. Native scalar IDs often come back as `BigInteger` and must be converted to `Long`.
- Pagination: query params `pageNum` (1-based), `pageSize`, `orderByColumn`, `isAsc`; read with `TableSupport.buildPageRequest()`, convert with `PageRequest.of(pageNum - 1, pageSize)`, and return `getDataTable(page)` for list endpoints (`TableDataInfo` `{code,msg,rows,total}`).
- Response shapes: `AjaxResult` is a map `{code,msg,data}` (`code=200` success). `toAjax(Int)` expects the success count `BusinessBizCode.OPTION_SUCCESS.code`.
- Authorization: `@PreAuthorize("@ss.hasPermi('system:user:list')")` (`PermissionService` bean name `ss`); admin `userId == 1` gets `*:*:*`.
- Row-level permissions: annotate service list methods with `@DataScope(deptAlias = "...", userAlias = "...")`; the aspect writes a SQL fragment into `params["dataScope"]`. Any raw/custom query backing such a method must append `req.params!!.getOrDefault("dataScope", "")` in its `WHERE` clause.
- Mutating endpoints use `@Log(title = "...", businessType = BusinessType.INSERT/UPDATE/DELETE)`.
- Auth: `POST /login` receives raw `username`/`password` (BCrypt happens server-side). The RSA `encrypt`/`decrypt` helpers in `frontend/app/_modules/func.tsx` are used only for remember-me cookies, not the login body. Login returns `token` (JWT stored server-side in Redis under a key containing the token); subsequent requests send `Authorization: Bearer <token>` and frontend stores it in cookie `token`.
- `SecurityConfig` permits `/login`, `/captchaImage`, static assets, `/profile/**`, `/common/download*`, Swagger, `/druid/**`; all other requests require authentication.
- Documentation drift: verify against code/config before assuming features exist. `CLAUDE.md` still has the wrong dev schema and login-encryption description.

## Frontend conventions & gotchas

- App Router routes live under `app/(business)/` (authenticated shell) and `app/login/`. `app/page.tsx` redirects to `/home` or `/login` based on the `token` cookie.
- `app/(business)/layout.tsx` checks the `token` cookie, fetches `/api/getInfo` and `/api/getRouters`, and builds the menu dynamically from `sys_menu` rows. New pages need a directory whose nested path matches the parent + child menu `path` (e.g. `system` + `user` → `app/(business)/system/user/page.tsx`); menu icon names map through `IconMap` in `app/_modules/definies.tsx` with hyphens removed (e.g. `tree-table` → `treetable`).
- API helpers in `app/_modules/func.tsx`: `fetchApi(url, push, options)` and `fetchFile(...)`. Call `/api/...` URLs; `next.config.js` rewrites them to `BACKEND_URL` (special rewrite `/api/system/user` → `/system/user/`, then `/api/:path*` → `/:path*`). `fetchApi` adds the Bearer token from the `token` cookie, returns the parsed body, and only redirects to `/login` when HTTP succeeds but body `code == 401`; callers still check `data.code == 200`. Use `fetchFile` for blob downloads.
- Components are client components (`"use client"`), primarily Ant Design/ProComponents (`ProTable`, `ModalForm`, `PageContainer`). UI language is English; `ConfigProvider` uses `en_US` and theme reacts to `prefers-color-scheme` via `displayModeIsDark`/`watchDarkModeChange`.
- TypeScript is strict (`tsconfig.json`); `@/*` maps to `frontend/*`.

## Testing

- No automated backend tests (`src/test` absent, no test dependencies) and no frontend test runner configured (`package.json` has no `test` script). `docs/e2e/*.md` are manual E2E test-case documents, not executable tests. Verify changes with compilation, `npm run lint`, `npx tsc --noEmit`, and manual/API checks against the running backend.
