# Informe de cambios y mejoras sugeridos — Sistema de Gestión de Seguros

## 1. Resumen ejecutivo

El proyecto cuenta con una base funcional y una arquitectura coherente. Actualmente está más cerca de un **MVP avanzado** que de un producto terminado para uso real en una productora de seguros.

Las mejoras más importantes no deberían centrarse primero en hacerlo más atractivo visualmente, sino en:

- mejorar la seguridad;
- fortalecer el workflow de siniestros;
- incorporar trazabilidad y auditoría;
- profesionalizar la gestión documental;
- mejorar la experiencia de clientes y empleados;
- preparar el sistema para crecer en volumen;
- incorporar testing y prácticas de despliegue.

### Diagnóstico general

| Área | Estado | Prioridad |
|---|---|---|
| Arquitectura general | 🟢 Buena | Media |
| Backend Spring Boot | 🟢 Buena base | Media |
| Modelo de dominio | 🟡 Correcto pero mejorable | Alta |
| Seguridad | 🟠 Hay problemas importantes | **Muy alta** |
| Gestión de archivos | 🟠 Funcional pero riesgosa | **Muy alta** |
| Gestión de siniestros | 🟢 Buena base | Alta |
| Workflow operativo | 🟡 Demasiado simple | **Muy alta** |
| Estadísticas | 🟡 MVP | Media |
| Frontend | 🟢 Buena base | Media |
| UX | 🟡 Funcional pero puede mejorar mucho | Alta |
| UI visual | 🟢 Bastante buena | Media |
| Responsive | 🟠 Muy limitado | Alta |
| Performance | 🟠 Problemas con crecimiento | Alta |
| Testing | 🔴 Prácticamente inexistente | **Muy alta** |
| Auditoría/trazabilidad | 🔴 Insuficiente | **Muy alta** |

---

# 2. Prioridades inmediatas

Si hubiera que elegir por dónde empezar, el orden recomendado es:

1. Seguridad de archivos.
2. Auditoría y permisos.
3. Workflow real de siniestros.
4. Responsable y prioridad de cada siniestro.
5. Historial/timeline.
6. Gestión documental.
7. Paginación y filtros en backend.
8. Tests.
9. UX de cliente.
10. Dashboard y analytics.

---

# 3. Seguridad de archivos

## Problema

El proyecto expone `/almacenamiento/**` como recurso estático y aparece dentro de los endpoints públicos de Spring Security.

Esto contradice la regla de negocio según la cual solamente determinados usuarios deberían poder acceder a la documentación.

## Cambio recomendado

Eliminar `/almacenamiento/**` de los endpoints públicos.

No utilizar el filesystem como recurso HTTP público.

Crear un endpoint protegido, por ejemplo:

```text
GET /api/archivos/{id}/download
```

El backend debería:

1. recibir el ID del archivo;
2. buscar el archivo;
3. determinar a qué póliza/siniestro pertenece;
4. identificar al propietario;
5. verificar usuario autenticado;
6. verificar rol/permisos;
7. devolver el `Resource`.

### Servicio recomendado

```text
ArchivoAccessService
├── puedeVerArchivo(usuario, archivo)
├── puedeDescargarArchivo(usuario, archivo)
└── puedeValidarArchivo(usuario, archivo)
```

Esto centraliza las reglas de acceso y evita repetirlas en distintos controllers.

# 4. Permisos sobre documentos

Actualmente el acceso a archivos se deduce indirectamente de la entidad relacionada.

Eso puede funcionar inicialmente, pero conviene centralizar la autorización.

El sistema debería poder determinar explícitamente:

- quién puede ver;
- quién puede descargar;
- quién puede eliminar;
- quién puede reemplazar un documento.

Esto será especialmente importante si en el futuro aparecen roles como supervisor, auditor o productor.

Ademas que la parte de cargar polizas desde empleado o admin pida los datos y permita opcionalmente añadir adjuntos que podran ser visibles o descargables por el cliente especifico admin y empleados. Admin y empleados unicos autorizados a cargar o eliminar polizas o documentos en estas. 
---
---

# 5. Workflow de siniestros

Actualmente el sistema utiliza estados como:

```text
NO_LEIDO
LEIDO
EN_REVISION
```

Esto mezcla dos conceptos distintos:

- estado operativo;
- estado de lectura.

## Separación recomendada

### Estado de lectura

```text
NO_LEIDO
LEIDO
```

### Estado operativo

```text
NUEVO
EN_ANALISIS
documentacion_solicitada
ENVIADO_A_COMPANIA
RESUELTO
RECHAZADO
```

Ejemplo:

```text
Estado operativo: ESPERANDO_DOCUMENTACION
Estado de lectura: LEIDO
```

Esto permite representar correctamente la situación de cada caso.
---

# 8. Historial y timeline

El sistema debería guardar todo el historial de un siniestro.

Crear una entidad como:

```text
HistorialFormulario
```

Ejemplo:

```text
21/08 14:32
Cliente envió denuncia

21/08 14:35
María abrió la denuncia

21/08 14:40
María la pasó a "En análisis"

21/08 15:10
Se solicitó documentación adicional

22/08 09:12
Cliente adjuntó documentación

22/08 10:20
Juan tomó el caso

23/08 16:45
Enviado
```

Esto es mucho más útil que guardar únicamente la fecha de lectura.

---

# 9. Auditoría

Agregar una tabla/entidad de auditoría:

```text
AUDITORIA
├── id
├── usuario
├── accion
├── entidad
├── entidadId
├── fecha
├── ip
└── descripcion
```

Ejemplo:

```text
Empleado: maria@cear.com
Acción: MODIFICAR_POLIZA
Entidad: POLIZA
ID: 142
Fecha: 21/08/2026 10:32
```

Esto permite saber quién hizo cada modificación.

---

# 10. Estadísticas y performance

Actualmente algunos servicios hacen `findAll()` y luego filtran en Java.

Eso puede funcionar con pocos registros, pero no escala bien.

En lugar de:

```java
repository.findAll()
    .stream()
    .filter(...)
```

usar consultas JPA/SQL específicas.

El proyecto ya utiliza `JpaSpecificationExecutor` en `FormularioRepository`, por lo que puede aprovecharse para construir filtros dinámicos.

---

# 11. Paginación

Los endpoints de:

- clientes;
- pólizas;
- formularios;
- bandeja;

deberían soportar paginación.

Ejemplo:

```text
GET /api/clientes?page=0&size=25
GET /api/polizas?page=0&size=25
GET /api/formularios/bandeja?page=0&size=25
```

Usar:

```java
Pageable
Page<T>
```

Esto evita devolver listas enormes.

---

# 12. Filtros en backend

Actualmente algunos filtros se realizan en React mediante `.filter()`.

Es mejor enviar los filtros al backend.

Ejemplo:

```text
GET /api/formularios/bandeja?
    estado=NUEVO
    &cliente=colegio
    &tipo=AUTOMOTORES
    &desde=2026-08-01
    &hasta=2026-08-21
    &page=0
    &size=25
```

Beneficios:

- menos datos transferidos;
- menor consumo de memoria;
- mejor velocidad;
- mayor escalabilidad;
- filtros persistentes;
- URLs compartibles.

---

# 13. Problema N+1 en "Mis pólizas"

Actualmente `MisPolizas.jsx` obtiene las pólizas y luego realiza una petición de archivos por cada póliza.

Ejemplo:

```text
1 request → pólizas
+
1 request → archivos póliza 1
+
1 request → archivos póliza 2
+
...
```

Con 30 pólizas pueden generarse 31 requests.

## Solución

Hacer que el backend pueda devolver la información necesaria de una sola vez:

```text
GET /api/polizas/mis-polizas
```

Ejemplo:

```json
{
  "id": 12,
  "numeroPoliza": "123456",
  "archivos": [
    {
      "id": 1,
      "nombre": "poliza.pdf"
    }
  ]
}
```

---

# 16. Validación de archivos

Definir explícitamente los tipos permitidos:

```text
PDF
JPG
JPEG
PNG
```

Además:

- validar MIME real;
- validar extensión;
- renombrar internamente;
- limitar tamaño;
- limitar cantidad de archivos;
- considerar antivirus/antimalware;
- rechazar archivos ejecutables;
- generar checksum.

---

# 17. Checksum

Agregar SHA-256 por archivo.

Ejemplo:

```text
archivo.pdf
SHA256:
a3b9...
```

Beneficios:

- detectar duplicados;
- garantizar integridad;
- auditoría;
- trazabilidad documental.

---

# 18. Autenticación

El proyecto utiliza JWT access token + refresh token.

Actualmente la sesión se maneja mediante `localStorage`.

Para una aplicación real se podría considerar:

```text
refresh token → HttpOnly + Secure + SameSite cookie
```

y mantener el access token en memoria.

Esto reduce la exposición frente a ciertos ataques XSS.

---

# 19. Passwords en logs

No debería registrarse la contraseña del administrador en logs.

Evitar:

```java
log.info(
    "Admin inicial creado -> email: {} | password: {}",
    adminEmail,
    adminPassword
);
```

Dejar solamente algo como:

```text
Administrador inicial creado: admin@...
```

---

# 23. FormularioService

`FormularioService` ya concentra bastante lógica y ronda las 400 líneas.

Conviene dividir responsabilidades.

Posible estructura:

```text
FormularioService
FormularioAutomotoresService
FormularioIncendioService
FormularioRCService
FormularioCristalesService
FormularioSalidaDidacticaService
```

Otra alternativa más escalable es utilizar un patrón Strategy:

```text
FormularioProcessor
├── AutomotoresProcessor
├── IncendioProcessor
├── RCProcessor
├── CristalesProcessor
└── SalidaDidacticaProcessor
```

Esto reduce los `if/else` específicos por tipo.

---

# 24. Reglas de negocio

El frontend debería ocuparse de UX.

El backend debería ser la autoridad para las reglas de negocio.

Por ejemplo:

> "El cliente puede denunciar porque tiene una póliza vigente."

Nunca debería depender solamente de React.

---


# 26. Guardado como borrador

Agregar:

```text
Guardar borrador
```

y:

```text
Continuar denuncia
```

Incluso se puede implementar primero con `localStorage` y posteriormente con backend.

---

# 27. Autosave

Mostrar:

```text
Guardado automáticamente · 17:32
```

Esto es especialmente útil para formularios extensos.

---

# 28. Barra de progreso

Ejemplo:

```text
●────●────○────○────○
1    2    3    4    5
```

y:

```text
Paso 2 de 5
Datos del accidente
```

---

# 29. Resumen antes de enviar

Antes del envío mostrar:

```text
Estás por enviar:

Tipo:
Accidente automotor

Fecha:
21/08/2026

Vehículo:
AA123BB

Terceros:
Sí

Adjuntos:
4 archivos

¿Confirmás el envío?
```

Esto evita errores por envíos accidentales.

---

# 30. Estados para el cliente

No mostrar estados internos como:

```text
NO_LEIDO
```

al cliente.

Utilizar lenguaje amigable:

```text
🟡 Recibimos tu denuncia
🔵 Estamos revisándola
🟠 Necesitamos documentación
🟣 Enviada a la compañía
🟢 Resuelta
```

Internamente se pueden mantener estados más técnicos.

---

# 31. Dashboard del cliente

En lugar de llevarlo directamente a una sección, mostrar un resumen:

```text
Buen día, Colegio San Martín

Tus pólizas
3 vigentes
1 próxima a vencer

Tus denuncias
2 en revisión
1 esperando documentación
8 cerradas

---

# 32. Alertas para clientes

Ejemplos:

```text
⚠ Tenés una póliza que vence en 18 días.
```

```text
📎 La denuncia #124 necesita documentación.
```

---

# 35. Dashboard del empleado

En lugar de comenzar directamente en la bandeja:

```text
Dashboard
```

### Indicadores

```text
12 denuncias nuevas
7 en revisión
3 esperando documentación
4 urgentes
```

### Atención

```text
4 siniestros urgentes
3 llevan > 24h
7 sin leer
```

### Pólizas

```text
8 vencen en 30 días
3 vencen en 7 días
```

---


# 37. Estadísticas

Las estadísticas actuales son una buena base, pero podrían incorporar:

- tiempo promedio hasta lectura;
- tiempo promedio hasta resolución;
- siniestros por empleado;
- siniestros abiertos;
- siniestros cerrados;
- porcentaje resuelto;
- porcentaje que requiere documentación;
- evolución temporal;
- vencimientos.

---

# 38. Gráficos

### Denuncias por día

Gráfico de líneas.

### Por tipo

Gráfico donut:

```text
Automotores     42%
RC              28%
Cristales       17%
Incendio         8%
Otros            5%
```

### Tiempo promedio

Gráfico de barras:

```text
Empleado A █████████ 18 min
Empleado B █████      11 min
Empleado C ███         7 min
```

---

# 39. Ficha del cliente

La pantalla de detalle debería evolucionar a una vista centralizada:

```text
Colegio San Martín
CUIT: 30-...
Estado: Activo

[Resumen] [Pólizas] [Denuncias] [Documentos] [Actividad]
```

### Resumen

```text
Pólizas activas     4
Denuncias abiertas  2
Última denuncia     20/08
```

### Actividad

```text
Hoy
Denuncia #124 recibida

Ayer
Póliza 1234 actualizada

18/08
Nuevo documento agregado
```

---

# 40. Ficha de póliza

Propuesta:

```text
PÓLIZA 123456

🟢 Vigente

Cliente
Colegio San Martín

Tipo
Responsabilidad Civil

Vigencia
01/01/2026 → 31/12/2026
```

Tabs:

```text
Información
Documentación
Siniestros
Historial
```

---

# 41. UX de formularios

En lugar de páginas muy largas, utilizar acordeones o secciones:

```text
✓ Datos del accidente
✓ Vehículo
○ Terceros
○ Policía
○ Contacto
○ Documentación
```

---

# 42. Validaciones visuales

No esperar al botón "Enviar".

Mostrar los errores debajo de cada campo:

```text
⚠ Completá este campo
```

Y arriba:

```text
Hay 3 campos que requieren atención.
```

---

# 43. Upload de archivos

Utilizar un dropzone:

```text
┌────────────────────────────────────┐
│                                    │
│               📎                   │
│                                    │
│ Arrastrá tus archivos acá          │
│ o hacé click para seleccionarlos   │
│                                    │
│ PDF, JPG, PNG · máximo 20 MB       │
│                                    │
└────────────────────────────────────┘
```

Lista de archivos:

```text
📄 denuncia.pdf       2.4 MB   ✓
📷 accidente1.jpg     4.1 MB   ✓
📄 seguro.pdf         1.8 MB   ⟳
```

---

# 44. UI general

El proyecto tiene una identidad visual definida y coherente.

Elementos positivos:

- azul noche;
- fondo claro;
- dorado;
- verde azulado;
- vino;
- tipografías diferenciadas;
- tokens de diseño centralizados;
- concepto visual de "expediente".

No recomiendo un rediseño total.

# 48. Accesibilidad

Ya existen elementos positivos como `:focus-visible` y `prefers-reduced-motion`.

Agregar:

- `aria-label`;
- navegación por teclado;
- `role="alert"`;
- labels consistentes;
- buen contraste;
- focus dentro de modals;
- ESC para cerrar modals;
- focus trap.

---

# 49. Loading states

Usar skeletons en:

- tablas;
- dashboard;
- pólizas;
- cliente detalle;
- bandeja.

En lugar de:

```text
Cargando...
```

mostrar estructuras visuales que anticipen el contenido.

---

# 50. Sistema global de Toast

Agregar un sistema global:

```text
✓ Cliente creado correctamente
✓ Póliza actualizada
✓ Denuncia enviada
⚠ No se pudo subir el archivo
```

Esto evita depender exclusivamente de banners o modals.

---

# 51. Confirmaciones

Para acciones destructivas:

```text
¿Desactivar a Colegio San Martín?

El cliente dejará de poder acceder al portal.

[Cancelar] [Desactivar]
```

---

# 52. Soft delete

Mantener la lógica de:

```text
activo = false
```

pero agregar también:

```text
Reactivar cliente
```

---

# 53. Gestión de empleados

Mostrar:

- activo/inactivo;
- último acceso;
- fecha de alta;
- cantidad de siniestros gestionados.

Y eventualmente:

```text
Restablecer contraseña
```

---


# 56. Testing backend

Actualmente existe una deuda importante de tests.

Priorizar:

```text
AuthService
ClienteService
PolizaService
FormularioService
ArchivoAdjuntoService
```

Especialmente reglas de negocio y seguridad.

---

# 57. Casos críticos de testing

## Pólizas

- póliza vencida;
- póliza futura;
- póliza vigente;
- dos pólizas simultáneas.

## Automotor

- patente existente;
- patente inexistente;
- patente con póliza vencida.

## Acceso

- cliente A intenta ver póliza de cliente B;
- cliente A intenta ver denuncia de B;
- empleado accede;
- administrador accede.

## Archivos

- cliente descarga archivo propio;
- cliente intenta descargar archivo ajeno;
- empleado descarga;
- archivo inválido;
- archivo demasiado grande.

---

# 58. Tests de integración

Usar:

```text
@SpringBootTest
MockMvc
Testcontainers + MySQL
```

Probar un flujo completo:

```text
login
→ JWT
→ crear cliente
→ crear póliza
→ denunciar
→ leer
→ revisar
→ finalizar
```

---

# 59. Testing frontend

Considerar:

```text
Vitest
React Testing Library
```

Para:

- Login;
- NuevaDenuncia;
- Bandeja;
- formularios;
- permisos;
- estados.

---

# 60. CI/CD

El proyecto debería tener un pipeline:

```text
GitHub
   ↓
Pull Request
   ↓
Tests
   ↓
Build backend
   ↓
Build frontend
   ↓
Lint
   ↓
Deploy
```

Usando GitHub Actions.


# 65. Feature principal recomendada

La funcionalidad que más valor puede aportar es un:

## Centro de gestión del siniestro

Al abrir:

```text
Siniestro #1234
```

el empleado debería ver todo en una única pantalla:

```text
┌─────────────────────────────────────────────┐
│ Siniestro #1234                🔴 URGENTE   │
│ Automotor                                   │
├─────────────────────────────────────────────┤
│ Cliente                                     │
│ Colegio San Martín                          │
│                                             │
│ Póliza                                      │
│ 1234567                                     │
│                                             │
│ Estado                                      │
│ EN ANÁLISIS                                 │
│                                             │
│ Responsable                                 │
│ María García                                │
├─────────────────────────────────────────────┤
│ DATOS DEL SINIESTRO                         │
│                                             │
│ ...                                         │
│                                             │
├─────────────────────────────────────────────┤
│ DOCUMENTOS                                  │
│                                             │
│ ✓ DNI.pdf                                   │
│ ✓ Póliza.pdf                                │
│ ⚠ Presupuesto.pdf                           │
│                                             │
├─────────────────────────────────────────────┤
│ HISTORIAL                                   │
│                                             │
│ ● Recibido                                  │
│ │                                           │
│ ● Leído por María                           │
│ │                                           │
│ ● En análisis                               │
│ │                                           │
│ ● Documentación solicitada                   │
│                                             │
├─────────────────────────────────────────────┤
│ [Solicitar documentación]                   │
│ [Enviar a compañía]                         │
│ [Cambiar estado]                            │
│ [Cerrar siniestro]                          │
└─────────────────────────────────────────────┘
```

Esto transforma el proyecto de:

> sistema para recibir denuncias

a:

> sistema de gestión integral de siniestros.

---

# 66. Roadmap recomendado

## Fase 1 — Seguridad y robustez 🔴

- [ ] Proteger archivos.
- [ ] Sacar passwords de logs.
- [ ] Validar MIME/extensiones.
- [ ] Limitar descargas.
- [ ] Revisar permisos.
- [ ] Implementar Flyway.
- [ ] Crear tests de seguridad.
- [ ] Mejorar manejo de errores.

---

## Fase 2 — Workflow 🔴

- [ ] Estados operativos.
- [ ] Responsable.
- [ ] Prioridad.
- [ ] Historial.
- [ ] Auditoría.
- [ ] SLA.
- [ ] Solicitud de documentación.
- [ ] Cierre del siniestro.

---

## Fase 3 — UX cliente 🟠

- [ ] Dashboard.
- [ ] Wizard.
- [ ] Autosave.
- [ ] Borradores.
- [ ] Dropzone.
- [ ] Resumen antes de enviar.
- [ ] Estados amigables.
- [ ] Notificaciones.
- [ ] Alertas de pólizas.

---

## Fase 4 — UX empleado 🟠

- [ ] Dashboard.
- [ ] Bandeja avanzada.
- [ ] Filtros backend.
- [ ] Asignación.
- [ ] Prioridades.
- [ ] Timeline.
- [ ] Acciones rápidas.
- [ ] Búsqueda global.

---

## Fase 5 — Documentación 🟠

- [ ] Extracción de datos.
- [ ] Validación.
- [ ] Preview.
- [ ] OCR.
- [ ] Checksum.
- [ ] Historial de documentos.
- [ ] Storage externo.

---

## Fase 6 — Analytics 🟡

- [ ] Gráficos.
- [ ] SLA.
- [ ] Productividad.
- [ ] Tiempos.
- [ ] Evolución temporal.
- [ ] Vencimientos.
- [ ] Exportación Excel/PDF.

---

## Fase 7 — Calidad 🟢

- [ ] Unit tests.
- [ ] Integration tests.
- [ ] E2E.
- [ ] ESLint.
- [ ] CI/CD.
- [ ] Docker.
- [ ] Monitoreo.
- [ ] Logs estructurados.

---


# 68. Conclusión

No conviene hacer un rediseño total.

La base del proyecto es buena y la identidad visual ya está bastante definida.

La evolución recomendada es:

```text
CRUD + bandeja de denuncias
            ↓
Workflow de siniestros
            ↓
Responsables + prioridades
            ↓
Documentación + validación
            ↓
Auditoría + trazabilidad
            ↓
SLA + notificaciones
            ↓
Analytics
            ↓
Sistema integral de gestión de siniestros
```

