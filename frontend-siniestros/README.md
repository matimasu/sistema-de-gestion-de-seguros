# Frontend — Sistema de Gestión de Siniestros

React + Vite (JavaScript) conectado al backend Spring Boot documentado en
`00_documentacion_backend.md`. Esta primera entrega cubre el **módulo Empleado/Admin**:
login, bandeja de siniestros tipo Gmail, gestión de clientes y gestión de pólizas.

No pude abrir el prototipo de Figma que me pasaste (el archivo devuelve "Sin título" y
Figma es una app interactiva, no accesible desde mis herramientas), así que diseñé una
identidad visual propia — **"Expediente"** — pensada específicamente para este negocio:
tinta casi negra, papel frío, tipografía serif para títulos + mono para números de póliza/DNI
(como un libro de actas), pestañas tipo carpeta para la bandeja, y una franja de color al
costado de cada fila que indica el estado de lectura. Si me pasás capturas del Figma real,
lo adapto a ese estilo.

---

## 1. Instalación

Requisitos: **Node.js 18+**.

```bash
cd frontend-siniestros
npm install
cp .env.example .env    # ajustá VITE_API_URL si tu backend no corre en localhost:8080
npm run dev
```

La app queda en `http://localhost:5173` — coincide con uno de los orígenes ya habilitados
en `app.cors.allowed-origins` del backend, así que no hace falta tocar nada del lado
Spring para que funcione el login.

## 2. Cómo probarlo

1. Levantá el backend (`mvn spring-boot:run`) y la base de datos (`docker compose up -d`).
2. Iniciá el frontend (`npm run dev`).
3. Entrá con el admin inicial (`admin@productora.com` / `Admin1234!`, o las variables
   `ADMIN_EMAIL`/`ADMIN_PASSWORD` si las cambiaste).
4. Desde **Clientes** creá un cliente, desde **Pólizas** cargale una póliza, y desde
   `requests.http` (o Swagger) enviá un formulario de siniestro para verlo aparecer en la
   **Bandeja**.

## 3. Qué incluye esta entrega

- **Login** con JWT (`accessToken` + `refreshToken`), refresco automático en 401 y logout.
- **Bandeja de siniestros** (`/bandeja`): las 3 vistas de la sección 5 de la documentación
  (Principal / Leídos / A revisión) como pestañas tipo carpeta, con filtros de cliente,
  tipo de formulario y rango de fechas resueltos en el frontend (como pide la doc).
  Abrir un formulario lo marca `LEIDO` automáticamente (lo hace el backend); hay acciones
  para "Marcar a revisión" y "Marcar como no leído".
- **Detalle de formulario**: renderiza los campos según el `tipoFormulario` (los 5 tipos:
  Automotores —incluido el bloque opcional de tercero—, Incendio, Cristales, Responsabilidad
  Civil, Salida didáctica), muestra y permite subir adjuntos opcionales.
- **Clientes** (`/clientes`): listado con búsqueda/orden en frontend, alta de Cliente
  Persona o Empresa (con el flag "es colegio"), y detalle con sus pólizas + historial de
  denuncias.
- **Pólizas** (`/polizas`): listado global, alta de póliza (con campos de vehículo si es
  Automotores), detalle con archivos adjuntos, y botón de "Recalcular vigencias" (solo
  Administrador, dispara `POST /api/polizas/recalcular-vigencias`).
- Permisos: las rutas de este módulo están protegidas para `ADMINISTRADOR`/`EMPLEADO`; un
  usuario `CLIENTE` que loguea ve una pantalla de aviso ("panel del cliente próximamente")
  en vez de un 403 crudo.

## 4. Qué queda para próximas entregas (fuera del alcance pedido ahora)

- Panel del **Cliente** (ver/descargar sus pólizas, completar y enviar los 5 formularios).
- **Estadísticas/dashboard** del Admin (`GET /api/estadisticas`) — ya hay un lugar
  reservado en el menú lateral.
- Gestión de **Empleados** (alta/baja, solo Admin) — también reservado en el menú.
- Pantalla de "revisar y validar" archivos (`PUT /api/archivos/{id}/validar`) — hoy se ve
  el estado `validado` pero falta la acción de validar desde la UI.

## 5. Estructura

```
src/
 ├── api/            Llamadas HTTP (axios) por módulo: auth, clientes, polizas, formularios, archivos
 ├── context/         AuthContext (sesión JWT)
 ├── routes/           ProtectedRoute (por sesión y por rol)
 ├── layout/           AppLayout (sidebar + topbar)
 ├── components/       UI reutilizable: Badge, Tabs tipo carpeta, Modal, Button, EmptyState
 ├── pages/
 │    ├── bandeja/      Bandeja + detalle de formulario (+ mapeo de campos por tipo)
 │    ├── clientes/      Listado, alta (modal) y detalle
 │    └── polizas/       Listado, alta (modal) y detalle
 ├── styles/            tokens.css (paleta/tipografía) + global.css
 └── utils/             formato de fechas/booleans, labels de enums en español
```
