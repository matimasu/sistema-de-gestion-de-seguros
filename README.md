# Sistema de Gestión de Seguros

Plataforma para la gestión integral de siniestros de una productora de seguros: administración de clientes, pólizas, empleados, el circuito completo de denuncias (formularios de siniestro, bandeja de revisión, workflow, adjuntos), auditoría y estadísticas.

El proyecto está organizado como un monorepo con dos aplicaciones independientes que se comunican vía REST:

| | |
|---|---|
| **`backend/`** | API REST en Java 21 + Spring Boot 3, persistencia en MySQL 8 versionada con Flyway, autenticación JWT, Actuator y documentación OpenAPI/Swagger. |
| **`frontend/`** | SPA en React 18 + Vite: panel de Empleados/Administradores y portal separado para Clientes. |

---

## Tabla de contenidos

- [Arquitectura](#arquitectura)
- [Stack tecnológico](#stack-tecnológico)
- [Requisitos previos](#requisitos-previos)
- [Puesta en marcha](#puesta-en-marcha)
- [Variables de entorno](#variables-de-entorno)
- [Testing](#testing)
- [Monitoreo](#monitoreo)
- [Documentación de la API](#documentación-de-la-api)
- [Modelo de dominio y roles](#modelo-de-dominio-y-roles)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Fuera de alcance (deliberado)](#fuera-de-alcance-deliberado)

---

## Arquitectura

```
┌─────────────────────┐      HTTPS / JSON      ┌──────────────────────┐      JDBC      ┌─────────────┐
│   frontend (SPA)     │ ─────────────────────▶ │   backend (API REST)  │ ─────────────▶ │  MySQL 8     │
│  React 18 + Vite      │ ◀───────────────────── │  Spring Boot 3 + JWT   │ ◀───────────── │  siniestros_db│
└─────────────────────┘      Bearer <token>     └──────────────────────┘                └─────────────┘
```

- El frontend nunca accede a la base de datos ni al filesystem directamente: todo pasa por la API.
- La autenticación es *stateless* (JWT access + refresh token); no hay sesión de servidor.
- Los archivos adjuntos (pólizas, formularios) se guardan en el filesystem del backend y se sirven **solo** a través de un endpoint autenticado y autorizado (`GET /api/archivos/{id}/descargar`) — no hay ningún recurso estático público.
- El esquema de base de datos está versionado con Flyway (`backend/src/main/resources/db/migration`); Hibernate solo valida que las entidades coincidan (`ddl-auto: validate`), nunca genera ni modifica tablas en runtime.

## Stack tecnológico

**Backend**
- Java 21, Spring Boot 3.5 (Web, Data JPA, Security, Validation, Actuator)
- MySQL 8, migraciones versionadas con Flyway
- JWT (`io.jsonwebtoken`) para autenticación y autorización por rol
- Apache Tika para validar el tipo real (MIME) de los archivos adjuntos — sin extracción/análisis automático de contenido
- Checksum SHA-256 por archivo adjunto (integridad + detección de duplicados)
- Logs estructurados en JSON (`logstash-logback-encoder`)
- springdoc-openapi (Swagger UI)

**Frontend**
- React 18 + Vite
- React Router 6
- Axios (cliente HTTP con interceptor de refresh de token)
- Recharts (gráficos de estadísticas) y ExcelJS (exportación a `.xlsx`) — cargados con `React.lazy` para no pesar en el resto de la app
- ESLint (flat config) y Playwright (tests E2E)

**Infraestructura local**
- Docker Compose para levantar MySQL en desarrollo (no se usa Docker para backend/frontend)

## Requisitos previos

| Herramienta | Versión | Notas |
|---|---|---|
| [JDK](https://adoptium.net/) | 21 | Temurin recomendado |
| [Node.js](https://nodejs.org/) | 18+ | Incluye npm |
| [Docker](https://www.docker.com/) | cualquiera reciente | Solo para levantar MySQL sin instalarlo localmente |
| Maven | 3.9+ | Opcional: VS Code + Java Extension Pack lo resuelve solo |

## Puesta en marcha

### 1. Base de datos

```bash
cd backend
docker compose up -d
```

Levanta MySQL 8 en `localhost:3307` con la base `siniestros_db` creada automáticamente (usuario `root` / password `root`).

### 2. Backend

```bash
cd backend
mvn spring-boot:run
```

La API queda disponible en `http://localhost:8080`. Al arrancar, Flyway aplica las migraciones pendientes de `db/migration` automáticamente (no hace falta correr SQL a mano). En el primer arranque (base vacía) se crea un usuario Administrador con el email/password definidos en `ADMIN_EMAIL`/`ADMIN_PASSWORD` (ver [Variables de entorno](#variables-de-entorno)); el log confirma el email creado, nunca la contraseña en texto plano.

> **Antes de levantar el proyecto en cualquier entorno compartido o accesible desde internet**, definí `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `JWT_SECRET` y las credenciales de `DB_USER`/`DB_PASSWORD` con valores propios. Los defaults del repo son solo para desarrollo local en tu máquina y no deben usarse en un despliegue real.

### 3. Frontend

```bash
cd frontend
npm install
cp .env.example .env    # ajustar VITE_API_URL si el backend no corre en localhost:8080
npm run dev
```

La app queda en `http://localhost:5173`, ya habilitado por default en los orígenes CORS del backend.

### 4. Primer uso

1. Iniciar sesión con el Administrador inicial — cae en `/dashboard` (indicadores de la bandeja + alertas de pólizas por vencer).
2. Dar de alta Empleados y Clientes.
3. Cargar Pólizas para los Clientes.
4. Enviar un formulario de siniestro (vía Swagger, `requests.http`, o el wizard del panel del Cliente) y verlo aparecer en la Bandeja.
5. Gestionar el siniestro: cambiar su estado operativo, asignar responsable, solicitar documentación y cerrarlo — todo queda en su historial (timeline) y en `/auditoria`.

## Variables de entorno

Todas tienen un valor por default pensado para desarrollo local (`backend/src/main/resources/application.yml`).

| Variable | Default | Uso |
|---|---|---|
| `DB_HOST` | `localhost` | Host de MySQL |
| `DB_PORT` | `3307` | Puerto de MySQL |
| `DB_NAME` | `siniestros_db` | Nombre de la base (se crea sola) |
| `DB_USER` | `root` | Usuario de MySQL |
| `DB_PASSWORD` | `root` | Password de MySQL |
| `JWT_SECRET` | valor de ejemplo | **Cambiar en producción.** Clave para firmar los JWT (mínimo 32 caracteres) |
| `JWT_ACCESS_EXP` | `3600000` (60 min) | Expiración del access token, en ms |
| `JWT_REFRESH_EXP` | `604800000` (7 días) | Expiración del refresh token, en ms |
| `ADMIN_EMAIL` | `admin@productora.com` | Email del Admin creado automáticamente la primera vez |
| `ADMIN_PASSWORD` | `Admin1234!` | Password del Admin inicial |
| `CORS_ORIGINS` | `localhost:3000,4200,5173` | Orígenes permitidos para el frontend |
| `STORAGE_PATH` | `./almacenamiento` | Carpeta donde se guardan pólizas y formularios adjuntos |
| `MAX_ARCHIVOS_POR_ENTIDAD` | `10` | Límite de adjuntos por póliza/formulario |

Frontend (`frontend/.env`, ver `frontend/.env.example`):

| Variable | Uso |
|---|---|
| `VITE_API_URL` | URL base de la API backend |

Ningún archivo `.env` real se sube al repo (ver `.gitignore` en la raíz, `backend/` y `frontend/`) — solo los `.env.example` como plantilla.

## Testing

**Backend** (`cd backend`):

```bash
mvn test
```

70 tests: unitarios de `service`/`security` con Mockito (incluye reglas de negocio, control de acceso y el filtro JWT), más integration tests con `@SpringBootTest` que levantan el contexto completo contra una base H2 en memoria (sin Docker/Testcontainers) — login end-to-end y un flujo completo de denuncia (Cliente envía → Empleado gestiona) contra la app real, no mocks.

**Frontend** (`cd frontend`):

```bash
npm run lint          # ESLint
npm run build          # build de producción
npx playwright test    # E2E (requiere MySQL + backend + frontend corriendo, ver abajo)
```

Los tests E2E (`frontend/e2e/`) corren contra la app real en un navegador headless: arrancan su propio Cliente/Póliza de prueba contra el backend (y los desactivan al terminar), inician sesión de verdad y verifican que el dashboard, la bandeja y el control de acceso por rol funcionen en el navegador — no solo a nivel de API. Antes de correrlos, levantá MySQL (`docker compose up -d` en `backend/`) y el backend (`mvn spring-boot:run`); Playwright levanta el frontend (`npm run dev`) solo si no está corriendo ya.

## Monitoreo

Con `spring-boot-starter-actuator`:

| Endpoint | Acceso | Qué muestra |
|---|---|---|
| `GET /actuator/health` | Público | Solo `{"status":"UP"/"DOWN"}`; con un token válido muestra el detalle (DB, disco) |
| `GET /actuator/info` | Requiere rol Admin | Nombre y descripción de la app |
| `GET /actuator/metrics` | Requiere rol Admin | Métricas de la JVM, HikariCP, HTTP, etc. |

Los logs se emiten en JSON (una línea por evento, `backend/src/main/resources/logback-spring.xml`) para poder parsearlos con cualquier herramienta sin ambigüedad.

## Documentación de la API

Con el backend corriendo:

- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

Flujo de prueba: `POST /api/auth/login` → copiar `accessToken` → botón **Authorize** en Swagger con `Bearer <token>`.

También se incluye `backend/requests.http` con un flujo completo de ejemplo (login → alta de empleado → alta de cliente → alta de póliza → envío de formulario → bandeja → estadísticas), ejecutable directo desde VS Code con la extensión REST Client.

## Modelo de dominio y roles

**Roles**: `ADMINISTRADOR`, `EMPLEADO`, `CLIENTE` (persona o empresa).

- El Administrador es el único que puede crear Empleados; un usuario nunca se autoregistra como Cliente (lo da de alta un Empleado o el Admin).
- Autorización por rol a nivel de controller (`@PreAuthorize`), más comparación contra el propio id para los endpoints que un Cliente accede sobre sus propios datos.
- Passwords con `BCryptPasswordEncoder`; JWT firmado con `JWT_SECRET`.
- Acceso a archivos centralizado en `ArchivoAccessService` (quién puede ver/descargar/validar cada adjunto), reusando las mismas reglas de pertenencia que ya validan Pólizas y Formularios.

**Formularios de siniestro** (herencia JOINED): Automotores, Incendio, Cristales, Responsabilidad Civil, Salida Didáctica. Antes de aceptar un envío se valida que exista una póliza vigente del tipo correspondiente para el cliente; los datos que ya están en la póliza (titular, DNI, número de póliza) se autocompletan en el backend y no se le piden al cliente. El cliente los completa con un wizard por pasos, con autosave/borrador en `localStorage` y un resumen antes de confirmar el envío.

**Workflow de un siniestro**: dos estados independientes.
- **Estado de lectura** (`NO_LEIDO` / `LEIDO` / `EN_REVISION`): bookkeeping de bandeja — abrirlo lo marca como leído automáticamente.
- **Estado operativo** (`NUEVO` / `EN_ANALISIS` / `DOCUMENTACION_SOLICITADA` / `ENVIADO_A_COMPANIA` / `RESUELTO` / `RECHAZADO`): el estado real del trámite, con responsable asignable y motivo de cierre. Cada cambio queda en el **historial** del siniestro (`HistorialFormulario`), visible como timeline en la UI.

**Auditoría**: toda alta/baja/modificación relevante (Clientes, Pólizas, Empleados, Formularios, Archivos) queda registrada en `Auditoria` (quién, qué, cuándo, desde qué IP), consultable en `/api/auditoria` (solo Admin). Un fallo al auditar nunca interrumpe la operación real que lo originó.

**Bandeja de siniestros**: paginada, con filtros resueltos en el backend (estado operativo, tipo, cliente, rango de fechas) persistidos en la URL, y acciones rápidas por fila (cambiar estado, marcar a revisión) sin abrir el detalle.

## Estructura del repositorio

```
sistema-de-gestion-de-seguros/
├── backend/                  API REST (Spring Boot)
│   └── src/
│       ├── main/
│       │   ├── java/com/empresa/seguros/
│       │   │   ├── config/         Seguridad, OpenAPI, seed del admin, jobs
│       │   │   ├── security/       JWT: emisión, filtro, entry point
│       │   │   ├── controller/     Endpoints REST por módulo
│       │   │   ├── service/        Lógica de negocio
│       │   │   ├── repository/     Spring Data JPA (+ Specifications en repository/spec/)
│       │   │   ├── model/          Entidades (herencia JOINED en Usuario y Formulario)
│       │   │   ├── dto/            Request/Response por módulo
│       │   │   ├── mapper/         Helpers de mapeo
│       │   │   └── exception/      Excepciones de negocio + manejador global
│       │   └── resources/
│       │       ├── application.yml
│       │       ├── logback-spring.xml   Logs en JSON
│       │       └── db/migration/        Migraciones Flyway
│       └── test/
│           ├── java/com/empresa/seguros/
│           │   ├── service/, security/, controller/   Unit tests (Mockito)
│           │   └── integration/                        Integration tests (@SpringBootTest + H2)
│           └── resources/application.yml               Config de test (H2, sin Flyway)
└── frontend/                 SPA (React + Vite)
    ├── e2e/                   Tests E2E (Playwright)
    ├── eslint.config.js
    ├── playwright.config.js
    └── src/
        ├── api/               Llamadas HTTP por módulo
        ├── context/           Sesión JWT (AuthContext)
        ├── routes/            Rutas protegidas por sesión y por rol
        ├── layout/            Sidebar + topbar (uno para staff, otro para Cliente)
        ├── components/        UI reutilizable (incl. preview de adjuntos, dropzone, stepper)
        ├── pages/             Dashboard (staff/Cliente), bandeja, clientes, pólizas, empleados,
        │                      estadísticas, auditoría, panel del Cliente
        ├── styles/            Tokens de diseño + estilos globales
        └── utils/             Formato de fechas/booleans, labels de enums, cálculo de vigencia
```

## Fuera de alcance (deliberado)

Estos ítems se evaluaron y se dejaron explícitamente afuera durante la implementación (no son un olvido):

- **Notificaciones** (email/push) al cliente o al empleado.
- **Módulo de prioridad** automática de siniestros.
- **SLA**: cálculo de plazos/vencimientos por tipo de siniestro.
- **Storage externo** (S3 u otro) para los adjuntos — se mantiene en el filesystem del servidor.
- **Extracción de datos / OCR** automático sobre los documentos adjuntos.
- **Búsqueda global** entre clientes, pólizas y denuncias a la vez.
- **CI/CD** y **Docker** para backend/frontend (Docker Compose solo se usa para MySQL en desarrollo).

Si alguno de estos se necesita más adelante, conviene definir primero las reglas de negocio puntuales (umbrales de SLA, proveedor de storage, alcance exacto de la búsqueda, etc.) antes de implementarlo.
