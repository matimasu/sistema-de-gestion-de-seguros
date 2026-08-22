import { useEffect, useState } from 'react';
import { abrirArchivo, obtenerBlobArchivo } from '../api/archivos';
import { apiErrorMessage } from '../api/client';
import { Modal, Button, Loading } from './ui';

function extension(nombre) {
  const idx = (nombre || '').lastIndexOf('.');
  return idx >= 0 ? nombre.slice(idx + 1).toLowerCase() : '';
}

/**
 * Vista previa embebida de un adjunto (PDF o imagen), en vez de abrirlo en una pestaña nueva o
 * forzar la descarga (Fase 3/5 del informe: "Preview"). Solo se admiten los tipos que ya acepta
 * el backend (pdf/jpg/jpeg/png, ver ArchivoAdjuntoService).
 */
export default function ArchivoPreviewModal({ archivo, onClose }) {
  const [blobUrl, setBlobUrl] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const ext = extension(archivo.nombreOriginal);
  const esPdf = ext === 'pdf';
  const esImagen = ext === 'jpg' || ext === 'jpeg' || ext === 'png';

  useEffect(() => {
    let url;
    setLoading(true);
    setError('');
    obtenerBlobArchivo(archivo.id)
      .then((blob) => {
        url = URL.createObjectURL(blob);
        setBlobUrl(url);
      })
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar la vista previa')))
      .finally(() => setLoading(false));
    return () => {
      if (url) URL.revokeObjectURL(url);
    };
  }, [archivo.id]);

  return (
    <Modal
      title={archivo.nombreOriginal}
      onClose={onClose}
      width={esPdf ? 860 : 640}
      footer={
        <>
          <Button tone="ghost" onClick={onClose}>
            Cerrar
          </Button>
          <Button tone="primary" onClick={() => abrirArchivo(archivo.id, { nombreOriginal: archivo.nombreOriginal, forzarDescarga: true })}>
            Descargar
          </Button>
        </>
      }
    >
      {loading && <Loading label="Cargando vista previa" />}
      {!loading && error && <div className="banner-error">{error}</div>}

      {!loading && !error && esPdf && (
        <iframe
          src={blobUrl}
          title={archivo.nombreOriginal}
          style={{ width: '100%', height: '72vh', border: 'none', borderRadius: 'var(--radius-sm)' }}
        />
      )}

      {!loading && !error && esImagen && (
        <img
          src={blobUrl}
          alt={archivo.nombreOriginal}
          style={{ maxWidth: '100%', maxHeight: '72vh', display: 'block', margin: '0 auto', borderRadius: 'var(--radius-sm)' }}
        />
      )}

      {!loading && !error && !esPdf && !esImagen && (
        <p className="sub">No hay vista previa disponible para este tipo de archivo. Usá &quot;Descargar&quot;.</p>
      )}
    </Modal>
  );
}
