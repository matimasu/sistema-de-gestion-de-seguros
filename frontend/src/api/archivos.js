import api from './client';

export function validarArchivo(id, validado, datosExtraidosJsonCorregido) {
  return api
    .put(`/api/archivos/${id}/validar`, { validado, datosExtraidosJsonCorregido })
    .then((r) => r.data);
}

export function eliminarArchivo(id) {
  return api.delete(`/api/archivos/${id}`);
}

/** Trae el contenido del archivo como Blob, para mostrarlo en la vista previa (sección 5, Fase 5). */
export async function obtenerBlobArchivo(id) {
  const { data } = await api.get(`/api/archivos/${id}/descargar`, { responseType: 'blob' });
  return data;
}

/**
 * Descarga un archivo a traves del endpoint autenticado (ya no son URLs publicas) y lo abre en una
 * pestaña nueva o fuerza la descarga, segun `forzarDescarga`.
 */
export async function abrirArchivo(id, { nombreOriginal, forzarDescarga = false } = {}) {
  const { data } = await api.get(`/api/archivos/${id}/descargar`, { responseType: 'blob' });
  const url = URL.createObjectURL(data);
  const link = document.createElement('a');
  link.href = url;
  if (forzarDescarga) {
    link.download = nombreOriginal || 'archivo';
  } else {
    link.target = '_blank';
    link.rel = 'noreferrer';
  }
  document.body.appendChild(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(url), 10000);
}
