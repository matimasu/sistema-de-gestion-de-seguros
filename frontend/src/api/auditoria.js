import api from './client';

/** Últimas entradas de auditoría (solo Admin), opcionalmente filtradas por entidad/entidadId. */
export function listarAuditoria({ entidad, entidadId } = {}) {
  const params = {};
  if (entidad) params.entidad = entidad;
  if (entidadId) params.entidadId = entidadId;
  return api.get('/api/auditoria', { params }).then((r) => r.data);
}
