import api from './client';

/** GET /api/estadisticas?desde=&hasta=&clienteId=&tipoSiniestro= (sección 8, solo Admin). */
export function obtenerEstadisticas({ desde, hasta, clienteId, tipoSiniestro } = {}) {
  const params = {};
  if (desde) params.desde = desde;
  if (hasta) params.hasta = hasta;
  if (clienteId) params.clienteId = clienteId;
  if (tipoSiniestro) params.tipoSiniestro = tipoSiniestro;
  return api.get('/api/estadisticas', { params }).then((r) => r.data);
}
