import api from './client';

/** Indicadores del dashboard de Empleado/Admin (sección 35 del informe). */
export function dashboardEmpleado() {
  return api.get('/api/dashboard/empleado').then((r) => r.data);
}
