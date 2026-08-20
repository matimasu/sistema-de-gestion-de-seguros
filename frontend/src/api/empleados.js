import api from './client';

export function listarEmpleados() {
  return api.get('/api/empleados').then((r) => r.data);
}

export function obtenerEmpleado(id) {
  return api.get(`/api/empleados/${id}`).then((r) => r.data);
}

export function crearEmpleado(payload) {
  return api.post('/api/empleados', payload).then((r) => r.data);
}

export function desactivarEmpleado(id) {
  return api.delete(`/api/empleados/${id}`);
}
