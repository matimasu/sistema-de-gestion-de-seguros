import api from './client';

export function validarArchivo(id, validado, datosExtraidosJsonCorregido) {
  return api
    .put(`/api/archivos/${id}/validar`, { validado, datosExtraidosJsonCorregido })
    .then((r) => r.data);
}
