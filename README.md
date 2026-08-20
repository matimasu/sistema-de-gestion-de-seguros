# Sistema de Gestión de Seguros

Plataforma para la gestión integral de siniestros de una productora de seguros: administración de clientes, pólizas, empleados y el circuito completo de denuncias (formularios de siniestro, bandeja de revisión, adjuntos y estadísticas).

El proyecto está organizado como un monorepo con dos aplicaciones independientes que se comunican vía REST:

| | |
|---|---|
| **`backend/`** | API REST en Java 21 + Spring Boot 3, persistencia en MySQL 8, autenticación JWT y documentación OpenAPI/Swagger. |
| **`frontend/`** | SPA en React 18 + Vite que consume la API para el panel de Empleados/Administradores. |

---

## Tabla de contenidos

- [Arquitectura](#arquitectura)
- [Stack tecnológico](#stack-tecnológico)
- [Requisitos previos](#requisitos-previos)
- [Puesta en marcha](#puesta-en-marcha)
- [Variables de entorno](#variables-de-entorno)
- [Documentación de la API](#documentación-de-la-api)
- [Modelo de dominio y roles](#modelo-de-dominio-y-roles)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Roadmap](#roadmap)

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
- Los archivos adjuntos (pólizas, formularios) se guardan en el filesystem del backend y se sirven como recurso estático.

## Stack tecnológico

**Backend**
- Java 21, Spring Boot 3.5 (Web, Data JPA, Security, Validation)
- MySQL 8
- JWT (`io.jsonwebtoken`) para autenticación y autorización por rol
- Apache Tika para extracción de texto de archivos adjuntos
- springdoc-openapi (Swagger UI)

**Frontend**
- React 18 + Vite
- React Router 6
- Axios (cliente HTTP con interceptor de refresh de token)

**Infraestructura local**
- Docker Compose para levantar MySQL en desarrollo

## Requisitos previos

| Herramienta | Versión | Notas |
|---|---|---|
| [JDK](https://adoptium.net/) | 21 | Temurin recomendado |
| [Node.js](https://nodejs.org/) | 18+ | Incluye npm |
| [Docker](https://www.docker.com/) | cualquiera reciente | Para levantar MySQL sin instalarlo localmente |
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

La API queda disponible en `http://localhost:8080`. En el primer arranque se crea un usuario Administrador automáticamente con el email/password definidos en `ADMIN_EMAIL`/`ADMIN_PASSWORD` (ver [Variables de entorno](#variables-de-entorno)); el log de consola confirma el email creado.

> **Antes de levantar el proyecto en cualquier entorno compartido o accesible desde internet**, definí `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `JWT_SECRET` y las credenciales de `DB_USER`/`DB_PASSWORD` con valores propios. Los defaults del repo son solo para desarrollo local en tu máquina y no deben usarse en un despliegue real.

Las tablas se crean solas en desarrollo (`ddl-auto=update`); no hace falta correr scripts SQL.

### 3. Frontend

```bash
cd frontend
npm install
cp .env.example .env    # ajustar VITE_API_URL si el backend no corre en localhost:8080
npm run dev
```

La app queda en `http://localhost:5173`, ya habilitado por default en los orígenes CORS del backend.

### 4. Primer uso

1. Iniciar sesión con el Administrador inicial.
2. Dar de alta Empleados y Clientes.
3. Cargar Pólizas para los Clientes.
4. Enviar un formulario de siniestro (vía Swagger, `requests.http` o el panel del Cliente) y verlo aparecer en la Bandeja.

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

Frontend (`frontend/.env`):

| Variable | Uso |
|---|---|
| `VITE_API_URL` | URL base de la API backend |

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

**Formularios de siniestro** (herencia JOINED): Automotores, Incendio, Cristales, Responsabilidad Civil, Salida Didáctica. Antes de aceptar un envío se valida que exista una póliza vigente del tipo correspondiente para el cliente; los datos que ya están en la póliza (titular, DNI, número de póliza) se autocompletan en el backend y no se le piden al cliente.

**Bandeja de siniestros**: cada formulario tiene un estado de lectura (`NO_LEIDO` / `LEIDO` / `EN_REVISION`); abrirlo lo marca como leído automáticamente, con acciones explícitas para revertir o enviar a revisión.

## Estructura del repositorio

```
sistema-de-gestion-de-seguros/
├── backend/                 API REST (Spring Boot)
│   └── src/main/java/com/empresa/seguros/
│       ├── config/           Seguridad, OpenAPI, archivos estáticos, seed del admin, jobs
│       ├── security/         JWT: emisión, filtro, entry point
│       ├── controller/       Endpoints REST por módulo
│       ├── service/          Lógica de negocio
│       ├── repository/       Spring Data JPA
│       ├── model/            Entidades (herencia JOINED en Usuario y Formulario)
│       ├── dto/               Request/Response por módulo
│       ├── mapper/            Helpers de mapeo
│       └── exception/         Excepciones de negocio + manejador global
└── frontend/                SPA (React + Vite)
    └── src/
        ├── api/               Llamadas HTTP por módulo
        ├── context/           Sesión JWT (AuthContext)
        ├── routes/            Rutas protegidas por sesión y por rol
        ├── layout/            Sidebar + topbar
        ├── components/        UI reutilizable
        ├── pages/             Bandeja, clientes, pólizas, empleados, estadísticas, panel del cliente
        ├── styles/            Tokens de diseño + estilos globales
        └── utils/             Formato de fechas/booleans, labels de enums
```

## Roadmap

- Versionado de esquema con Flyway/Liquibase antes de producción (hoy `ddl-auto=update`).
- Tests automáticos (unitarios de `service`, integración de `controller` con `@SpringBootTest`).
- Paginación real en listados de gran volumen.
- Dashboard de estadísticas: cerrar el detalle final de agregaciones con negocio.
- Pantalla de validación de archivos adjuntos desde la UI (`PUT /api/archivos/{id}/validar`).
