import api from './client';

export function listarPolizas() {
  return api.get('/api/polizas').then((r) => r.data);
}

export function listarPolizasPorCliente(clienteId) {
  return api.get(`/api/polizas/cliente/${clienteId}`).then((r) => r.data);
}

/** Pólizas de Automotores del cliente, para el desplegable de patentes del panel del cliente. */
export function listarPolizasAutomotoresPorCliente(clienteId) {
  return api.get(`/api/polizas/cliente/${clienteId}/automotores`).then((r) => r.data);
}

export function obtenerPoliza(id) {
  return api.get(`/api/polizas/${id}`).then((r) => r.data);
}

export function crearPoliza(payload) {
  return api.post('/api/polizas', payload).then((r) => r.data);
}

export function actualizarPoliza(id, payload) {
  return api.put(`/api/polizas/${id}`, payload).then((r) => r.data);
}

export function subirArchivoPoliza(id, file) {
  const form = new FormData();
  form.append('file', file);
  return api.post(`/api/polizas/${id}/archivos`, form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }).then((r) => r.data);
}

export function listarArchivosPoliza(id) {
  return api.get(`/api/polizas/${id}/archivos`).then((r) => r.data);
}

export function recalcularVigencias() {
  return api.post('/api/polizas/recalcular-vigencias');
}
