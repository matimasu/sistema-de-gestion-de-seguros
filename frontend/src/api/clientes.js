import api from './client';

export function listarClientes() {
  return api.get('/api/clientes').then((r) => r.data);
}

export function obtenerCliente(id) {
  return api.get(`/api/clientes/${id}`).then((r) => r.data);
}

export function crearCliente(payload) {
  return api.post('/api/clientes', payload).then((r) => r.data);
}

export function actualizarCliente(id, payload) {
  return api.put(`/api/clientes/${id}`, payload).then((r) => r.data);
}

export function desactivarCliente(id) {
  return api.delete(`/api/clientes/${id}`);
}
