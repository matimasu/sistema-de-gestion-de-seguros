# Backend — Sistema de Gestión de Siniestros

Java 21 + Spring Boot 3 + MySQL 8 + JWT + Swagger, implementado en base a `00_documentacion_backend.md`
y los 3 diagramas (`.mermaid`) del proyecto.

---

## 1. Requisitos previos

Instalá esto antes de abrir el proyecto:

1. **JDK 21** — https://adoptium.net/ (elegí la versión "Temurin 21")
2. **Maven** — no hace falta instalarlo aparte, el proyecto no incluye wrapper pero VS Code + la extensión de Java lo resuelven solos. Si preferís tenerlo en PATH: https://maven.apache.org/download.cgi
3. **MySQL 8** corriendo en `localhost:3306` — la forma más simple es con Docker:
   ```bash
   docker compose up -d
   ```
   (esto levanta un MySQL con usuario `root` / password `root` y crea la base `siniestros_db` automáticamente).

   Si no querés usar Docker, instalá MySQL Community Server y creá un usuario/contraseña; después ajustá las variables de entorno (ver punto 3).

4. **VS Code** con estas extensiones (quedan sugeridas automáticamente al abrir la carpeta):
   - `Extension Pack for Java` (vscjava.vscode-java-pack)
   - `Spring Boot Extension Pack` (vmware.vscode-spring-boot)
   - (Opcional) `REST Client` (humao.rest-client) — para poder ejecutar `requests.http` directo desde el editor

---

## 2. Cómo levantarlo desde VS Code

1. Abrí la carpeta `siniestros-backend` en VS Code (`File > Open Folder...`).
2. Esperá que la extensión de Java termine de indexar el proyecto (barra de abajo).
3. Levantá MySQL si todavía no lo hiciste: `docker compose up -d`.
4. Abrí `src/main/java/com/empresa/seguros/SiniestrosBackendApplication.java`.
5. Click en **Run** (▶) arriba del método `main`, o F5 (ya está configurado `.vscode/launch.json`).
6. La app arranca en `http://localhost:8080`.

En la consola vas a ver un log como:
```
Admin inicial creado -> email: admin@productora.com | password: Admin1234!
```
Ese es el usuario Administrador con el que arrancás a usar el sistema (crear Empleados, Clientes, etc.).

### Alternativa por terminal (sin usar el botón Run de VS Code)
```bash
mvn spring-boot:run
```
(si no tenés `mvn` en el PATH, usá el que trae la extensión de Java, o instalalo).

---

## 3. Configuración (variables de entorno opcionales)

Todo tiene un valor por default pensado para desarrollo local (ver `src/main/resources/application.yml`).
Si necesitás cambiar algo, seteá estas variables de entorno antes de correr la app:

| Variable | Default | Uso |
|---|---|---|
| `DB_HOST` | `localhost` | Host de MySQL |
| `DB_PORT` | `3306` | Puerto de MySQL |
| `DB_NAME` | `siniestros_db` | Nombre de la base (se crea sola si no existe) |
| `DB_USER` | `root` | Usuario de MySQL |
| `DB_PASSWORD` | `root` | Password de MySQL |
| `JWT_SECRET` | (valor de ejemplo) | **Cambiar en producción.** Clave para firmar los JWT |
| `ADMIN_EMAIL` | `admin@productora.com` | Email del Admin creado automáticamente la primera vez |
| `ADMIN_PASSWORD` | `Admin1234!` | Password del Admin inicial |
| `CORS_ORIGINS` | `localhost:3000,4200,5173` | Orígenes permitidos para el frontend |
| `STORAGE_PATH` | `./almacenamiento` | Carpeta donde se guardan pólizas/formularios adjuntos |

En desarrollo `spring.jpa.hibernate.ddl-auto=update`, así que **las tablas se crean solas** la primera vez que arrancás la app (no hace falta correr ningún script SQL). Cuando el proyecto pase a producción, lo recomendable es cambiar a `validate` y sumar Flyway/Liquibase para versionar el esquema (la doc original ya lo menciona).

---

## 4. Swagger / probar la API

Con la app corriendo, abrí:

👉 **http://localhost:8080/swagger-ui.html**

Ahí están documentados todos los endpoints. Para probar los que requieren login:
1. Ejecutá `POST /api/auth/login` con el admin inicial.
2. Copiá el `accessToken` de la respuesta.
3. Click en el botón **Authorize** (arriba a la derecha) y pegalo como `Bearer <token>` (o directo el token, según versión de Swagger UI ya viene con el prefijo "Bearer" resuelto).
4. Ya podés probar cualquier endpoint protegido.

También incluí `requests.http` en la raíz del proyecto con un flujo de ejemplo completo (login → crear empleado → crear cliente → crear póliza → enviar formulario → bandeja → estadísticas). Si tenés la extensión **REST Client** instalada, podés ejecutar cada request con un click ("Send Request" arriba de cada bloque).

---

## 5. Estructura del proyecto

```
com.empresa.seguros
 ├── config          SecurityConfig, OpenApiConfig (Swagger), WebConfig (archivos estáticos),
 │                    AdminSeeder (crea el admin inicial), VigenciaPolizaJob (job diario)
 ├── security         JwtService, JwtAuthenticationFilter, UserDetailsServiceImpl, JwtAuthEntryPoint
 ├── controller        Endpoints REST (Auth, Empleado, Cliente, Poliza, Formulario, Archivo, Estadistica)
 ├── service           Lógica de negocio
 ├── repository        Spring Data JPA
 ├── model             Entidades JPA (herencia JOINED para Usuario y Formulario)
 │    └── enums
 ├── dto               Request/Response por módulo
 ├── mapper            Helpers de mapeo (nombre a mostrar de un Cliente)
 └── exception         Excepciones de negocio + manejador global (JSON consistente)
```

### Decisiones de diseño relevantes

- **Herencia JOINED** tanto para `Usuario` (→ Administrador/Empleado/Cliente→Persona/Empresa) como para
  `Formulario` (→ Automotores/Incendio/Cristales/ResponsabilidadCivil/SalidaDidactica), como está reflejado
  en el diagrama de clases y el ER.
- **Bloque de "tercero" en Automotores**: se modela como columnas planas (`terc_*`) dentro de la misma tabla,
  no como una entidad aparte, porque el formulario admite **como máximo un tercero** por siniestro (ver nota
  en la sección 4.1 de la documentación original).
- **Reglas de habilitación de formularios** (`FormularioService`): antes de aceptar un envío se valida que
  exista una `Poliza` del tipo correspondiente, vigente (`fechaFin >= hoy`), y para "Aviso de salida didáctica"
  además que el cliente sea `ClienteEmpresa` con `esColegio = true`.
- **Autocompletado desde la póliza**: los datos que salen de la póliza (título, DNI del titular, número de
  póliza) **no se le piden al cliente**: se resuelven en el back en base a la patente (Automotores) o al
  tipo de póliza vigente (resto de los formularios), tal como pide la sección 4 de la documentación. Para
  esto se agregaron los campos `patente`, `titularNombre`, `titularDni` a la entidad `Poliza` (no estaban
  en el ER original, pero el negocio los necesita).
- **Criterio de desempate cuando hay más de una póliza vigente del mismo tipo**: si un cliente tiene, por
  ejemplo, dos pólizas de Responsabilidad Civil vigentes al mismo tiempo, se toma como referencia la de
  **vencimiento (`fechaFin`) más lejano**. Para Automotores el criterio se aplica **por patente**: dos
  pólizas vigentes con patentes distintas no compiten entre sí (cada vehículo se resuelve de forma
  independiente), pero si hay dos pólizas vigentes para la **misma patente**, se aplica el mismo criterio
  y se toma la de vencimiento más lejano (`PolizaService.buscarVigentePorTipo` / `buscarVigentePorPatente`).
- **Historial de denuncias del cliente**: `GET /api/formularios/cliente/{clienteId}` (Empleado/Admin, o el
  propio cliente consultando su propio id) y el atajo `GET /api/formularios/mis-formularios` (el Cliente
  autenticado ve su historial sin tener que pasar su id).
- **Bandeja tipo Gmail** (`estado_lectura`: `NO_LEIDO` / `LEIDO` / `EN_REVISION`): abrir un formulario no leído
  lo marca automáticamente como leído (guardando quién y cuándo); hay acciones explícitas para volver a marcar
  como no leído o mandar a revisión.
- **Permisos de pólizas**: solo puede ver/descargar una póliza el cliente titular, un Empleado o un Admin
  (validado en `PolizaService.validarAccesoCliente`).
- **Archivos adjuntos**: se guardan en el filesystem local del server (`STORAGE_PATH`, por default
  `./almacenamiento/polizas/...` y `./almacenamiento/formularios/...`), expuestos como recurso estático en
  `/almacenamiento/**`. Se intenta una extracción de texto básica con Apache Tika al subir el archivo
  (`datos_extraidos_json`); la **confirmación final** la hace un Empleado/Admin vía
  `PUT /api/archivos/{id}/validar`.
- **DTOs de Formulario**: se usa un único `FormularioRequest`/`FormularioResponse` "genérico" que cubre los
  campos de los 5 subtipos (el campo `tipoFormulario` determina cuáles aplican), para no tener que mantener
  5 endpoints casi idénticos.
- **Filtros de bandeja/listado de clientes**: se resuelven del lado del frontend, tal como pide la
  documentación (el back devuelve el listado completo/paginable).

---

## 6. Roles y seguridad

- `POST /api/auth/login` → devuelve `accessToken` (60 min) + `refreshToken` (7 días).
- Cada request protegido necesita el header `Authorization: Bearer <accessToken>`.
- Autorización por rol con `@PreAuthorize` en los controllers (`hasRole('ADMINISTRADOR')`,
  `hasAnyRole('ADMINISTRADOR','EMPLEADO')`, o comparación contra el propio id para Clientes).
- Passwords con `BCryptPasswordEncoder`.
- Un usuario **nunca** puede crear su propio login como Cliente: lo da de alta un Empleado o el Admin.
  El Admin es el único que puede crear Empleados.

---

## 7. Troubleshooting

### Error al arrancar: `Could not resolve placeholder 'app.jwt.secret'`

Si ves este error (u otro similar de placeholder no resuelto) al correr la app desde VS Code, significa que
`src/main/resources/application.yml` no se copió a `target/classes` antes de ejecutar (pasa cuando se usa el
botón "Run" sobre la clase principal sin haber pasado antes por un build de Maven completo, o después de un
restart de DevTools a mitad de una edición). Se soluciona así:

```bash
mvn clean compile
```

y después corré la app con:

```bash
mvn spring-boot:run
```

Correr con `mvn spring-boot:run` (en vez del botón "Run" de VS Code) es más confiable en general, porque
Maven siempre copia los recursos (`application.yml`, etc.) a `target/classes` antes de levantar la app.
Si preferís seguir usando el botón Run/F5 de VS Code, primero ejecutá `mvn clean compile` una vez desde la
terminal cada vez que edites `application.yml`.

---

## 9. Próximos pasos sugeridos (no incluidos en esta primera entrega)

- Sumar Flyway/Liquibase para versionar el esquema antes de ir a producción (hoy usa `ddl-auto=update`).
- Tests automáticos (unitarios de `service` + integración de `controller` con `@SpringBootTest`).
- Paginación real en los listados grandes (`Pageable`) si el volumen de datos crece mucho.
- Definir con el negocio el detalle final del dashboard de estadísticas y, si hace falta, agregar más
  agregaciones al DTO de `/api/estadisticas`.
