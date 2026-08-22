import api from './client';

/** Qué formularios puede completar hoy el cliente, según sus pólizas vigentes (sección 3/4). */
export function formulariosDisponibles(clienteId) {
  return api.get(`/api/formularios/disponibles/${clienteId}`).then((r) => r.data);
}

/** Envía un formulario de siniestro (Cliente, o Empleado/Admin en su nombre). */
export function crearFormulario(payload) {
  return api.post('/api/formularios', payload).then((r) => r.data);
}

/** Atajo para que el propio Cliente vea su historial sin pasar su id. */
export function misFormularios() {
  return api.get('/api/formularios/mis-formularios').then((r) => r.data);
}

/**
 * Bandeja paginada con filtros resueltos en backend (Fase 4). `params` acepta
 * { estadoOperativo, tipo, cliente, desde, hasta, page, size }; devuelve un Page de Spring
 * ({ content, totalElements, totalPages, number, size }).
 */
export function bandejaPrincipal(params) {
  return api.get('/api/formularios/bandeja', { params }).then((r) => r.data);
}

export function bandejaLeidos(params) {
  return api.get('/api/formularios/leidos', { params }).then((r) => r.data);
}

export function bandejaEnRevision(params) {
  return api.get('/api/formularios/en-revision', { params }).then((r) => r.data);
}

/**
 * Bandeja filtrada por estado OPERATIVO (no por lectura) — pestañas de En análisis /
 * Documentación solicitada / Rechazados / Resueltos. `params` debe incluir `estadoOperativo`.
 */
export function bandejaPorEstadoOperativo(params) {
  return api.get('/api/formularios/por-estado-operativo', { params }).then((r) => r.data);
}

export function obtenerFormulario(id) {
  // El backend marca automáticamente como LEIDO si el que consulta es Empleado/Admin.
  return api.get(`/api/formularios/${id}`).then((r) => r.data);
}

export function marcarNoLeido(id) {
  return api.put(`/api/formularios/${id}/marcar-no-leido`).then((r) => r.data);
}

export function marcarRevision(id) {
  return api.put(`/api/formularios/${id}/marcar-revision`).then((r) => r.data);
}

export function finalizarRevision(id) {
  return api.put(`/api/formularios/${id}/finalizar-revision`).then((r) => r.data);
}

export function listarFormulariosPorCliente(clienteId) {
  return api.get(`/api/formularios/cliente/${clienteId}`).then((r) => r.data);
}

export function subirArchivoFormulario(id, file) {
  const form = new FormData();
  form.append('file', file);
  return api.post(`/api/formularios/${id}/archivos`, form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }).then((r) => r.data);
}

export function listarArchivosFormulario(id) {
  return api.get(`/api/formularios/${id}/archivos`).then((r) => r.data);
}

// ---- Workflow operativo: estado, responsable, documentación, cierre (Fase 2) ----

export function cambiarEstadoFormulario(id, estadoOperativo, nota) {
  return api.put(`/api/formularios/${id}/estado`, { estadoOperativo, nota }).then((r) => r.data);
}

/** `empleadoId` null desasigna el responsable actual. */
export function asignarResponsable(id, empleadoId) {
  return api.put(`/api/formularios/${id}/responsable`, { empleadoId }).then((r) => r.data);
}

export function solicitarDocumentacion(id, mensaje) {
  return api.put(`/api/formularios/${id}/solicitar-documentacion`, { mensaje }).then((r) => r.data);
}

/** `resultado` debe ser 'RESUELTO' o 'RECHAZADO'. */
export function cerrarFormulario(id, resultado, motivo) {
  return api.put(`/api/formularios/${id}/cerrar`, { resultado, motivo }).then((r) => r.data);
}

export function historialFormulario(id) {
  return api.get(`/api/formularios/${id}/historial`).then((r) => r.data);
}
