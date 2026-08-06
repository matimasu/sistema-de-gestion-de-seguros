import { useEffect, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { listarArchivosPoliza, obtenerPoliza, subirArchivoPoliza } from '../../api/polizas';
import { validarArchivo } from '../../api/archivos';
import { API_URL, apiErrorMessage } from '../../api/client';
import { Badge, Button, Loading } from '../../components/ui';
import { TIPOS_POLIZA } from '../../utils/constants';
import { formatDate } from '../../utils/format';

export default function PolizaDetalle() {
  const { id } = useParams();
  const navigate = useNavigate();
  const fileInputRef = useRef(null);

  const [poliza, setPoliza] = useState(null);
  const [archivos, setArchivos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [uploadError, setUploadError] = useState('');

  function cargar() {
    setLoading(true);
    setError('');
    Promise.all([obtenerPoliza(id), listarArchivosPoliza(id)])
      .then(([p, a]) => {
        setPoliza(p);
        setArchivos(a);
      })
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar la póliza')))
      .finally(() => setLoading(false));
  }

  useEffect(cargar, [id]);

  async function handleUpload(e) {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploadError('');
    try {
      const nuevo = await subirArchivoPoliza(id, file);
      setArchivos((prev) => [...prev, nuevo]);
    } catch (err) {
      setUploadError(apiErrorMessage(err, 'No se pudo subir el archivo'));
    } finally {
      if (fileInputRef.current) fileInputRef.current.value = '';
    }
  }

  /** Pantalla de "revisar y validar" (sección 6): confirmación final de Empleado/Admin. */
  async function handleValidar(archivoId) {
    try {
      const actualizado = await validarArchivo(archivoId, true);
      setArchivos((prev) => prev.map((a) => (a.id === archivoId ? actualizado : a)));
    } catch (err) {
      setUploadError(apiErrorMessage(err, 'No se pudo validar el archivo'));
    }
  }

  if (loading) return <Loading label="Cargando póliza" />;
  if (error) return <div className="banner-error">{error}</div>;
  if (!poliza) return null;

  return (
    <div>
      <button className="btn btn-ghost btn-sm" onClick={() => navigate('/polizas')} style={{ marginBottom: 16 }}>
        ← Volver a pólizas
      </button>

      <div className="page-head">
        <div>
          <span className="auth-eyebrow">{TIPOS_POLIZA[poliza.tipoPoliza]}</span>
          <h1 className="mono">{poliza.numeroPoliza}</h1>
          <p className="sub">{poliza.clienteNombre}</p>
        </div>
        <Badge tone={poliza.vigente ? 'teal' : 'brick'}>{poliza.vigente ? 'Vigente' : 'Vencida'}</Badge>
      </div>

      <div className="card card-pad" style={{ marginBottom: 20 }}>
        <div className="section-label" style={{ marginTop: 0 }}>Vigencia</div>
        <dl className="deflist">
          <div className="item">
            <dt>Fecha de inicio</dt>
            <dd>{formatDate(poliza.fechaInicio)}</dd>
          </div>
          <div className="item">
            <dt>Fecha de fin</dt>
            <dd>{formatDate(poliza.fechaFin)}</dd>
          </div>
        </dl>

        {poliza.tipoPoliza === 'AUTOMOTORES' && (
          <>
            <div className="section-label">Vehículo</div>
            <dl className="deflist">
              <div className="item">
                <dt>Patente</dt>
                <dd className="mono">{poliza.patente || '—'}</dd>
              </div>
              <div className="item">
                <dt>Titular</dt>
                <dd>{poliza.titularNombre || '—'}</dd>
              </div>
              <div className="item">
                <dt>DNI titular</dt>
                <dd className="mono">{poliza.titularDni || '—'}</dd>
              </div>
            </dl>
          </>
        )}

        <div className="section-label">Archivos</div>
        {archivos.length === 0 && <p className="sub" style={{ marginBottom: 12 }}>No hay archivos adjuntos.</p>}
        {archivos.map((a) => (
          <div className="file-row" key={a.id}>
            <a href={`${API_URL}${a.url}`} target="_blank" rel="noreferrer">
              {a.nombreOriginal}
            </a>
            <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
              <Badge tone={a.validado ? 'teal' : 'amber'}>{a.validado ? 'Validado' : 'Sin validar'}</Badge>
              {!a.validado && (
                <Button tone="ghost" size="sm" onClick={() => handleValidar(a.id)}>
                  Validar
                </Button>
              )}
            </div>
          </div>
        ))}

        <div style={{ marginTop: 14 }}>
          <input ref={fileInputRef} type="file" onChange={handleUpload} style={{ display: 'none' }} />
          <Button tone="ghost" size="sm" onClick={() => fileInputRef.current?.click()}>
            + Subir PDF / archivo de la póliza
          </Button>
          {uploadError && <div className="banner-error" style={{ marginTop: 10 }}>{uploadError}</div>}
        </div>
      </div>
    </div>
  );
}
