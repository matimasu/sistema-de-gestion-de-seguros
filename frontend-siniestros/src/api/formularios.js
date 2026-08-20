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

export function bandejaPrincipal() {
  return api.get('/api/formularios/bandeja').then((r) => r.data);
}

export function bandejaLeidos() {
  return api.get('/api/formularios/leidos').then((r) => r.data);
}

export function bandejaEnRevision() {
  return api.get('/api/formularios/en-revision').then((r) => r.data);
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
