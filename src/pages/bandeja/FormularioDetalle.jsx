import { useEffect, useState, useRef } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  finalizarRevision,
  listarArchivosFormulario,
  marcarNoLeido,
  marcarRevision,
  obtenerFormulario,
  subirArchivoFormulario,
} from '../../api/formularios';
import { validarArchivo } from '../../api/archivos';
import { API_URL, apiErrorMessage } from '../../api/client';
import { Badge, EstadoBadge, Loading, Button } from '../../components/ui';
import { ESTADOS_LECTURA, TIPOS_FORMULARIO } from '../../utils/constants';
import { formatDateTime } from '../../utils/format';
import { getSecciones } from './formularioFields';

export default function FormularioDetalle() {
  const { id } = useParams();
  const navigate = useNavigate();
  const fileInputRef = useRef(null);

  const [formulario, setFormulario] = useState(null);
  const [archivos, setArchivos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [uploadError, setUploadError] = useState('');

  function cargar() {
    setLoading(true);
    setError('');
    Promise.all([obtenerFormulario(id), listarArchivosFormulario(id)])
      .then(([f, a]) => {
        setFormulario(f);
        setArchivos(a);
      })
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar el formulario')))
      .finally(() => setLoading(false));
  }

  useEffect(cargar, [id]);

  async function handleMarcarNoLeido() {
    setBusy(true);
    try {
      await marcarNoLeido(id);
      navigate('/bandeja?vista=NO_LEIDO');
    } catch (err) {
      setError(apiErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  async function handleMarcarRevision() {
    setBusy(true);
    try {
      const actualizado = await marcarRevision(id);
      setFormulario(actualizado);
    } catch (err) {
      setError(apiErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  async function handleFinalizarRevision() {
    setBusy(true);
    try {
      await finalizarRevision(id);
      navigate('/bandeja?vista=LEIDO');
    } catch (err) {
      setError(apiErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  async function handleUpload(e) {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploadError('');
    try {
      const nuevo = await subirArchivoFormulario(id, file);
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

  if (loading) return <Loading label="Cargando formulario" />;
  if (error) return <div className="banner-error">{error}</div>;
  if (!formulario) return null;

  const secciones = getSecciones(formulario);

  return (
    <div>
      <button className="btn btn-ghost btn-sm" onClick={() => navigate(-1)} style={{ marginBottom: 16 }}>
        ← Volver a la bandeja
      </button>

      <div className="page-head">
        <div>
          <span className="auth-eyebrow">{TIPOS_FORMULARIO[formulario.tipoFormulario]}</span>
          <h1>{formulario.clienteNombre}</h1>
          <p className="sub">
            Enviado el {formatDateTime(formulario.fechaEnvio)}
            {formulario.numeroPoliza && <> · Póliza {formulario.numeroPoliza}</>}
          </p>
        </div>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          <EstadoBadge estado={formulario.estadoLectura} config={ESTADOS_LECTURA} />
          {formulario.estadoLectura !== 'EN_REVISION' && (
            <Button tone="amber" size="sm" disabled={busy} onClick={handleMarcarRevision}>
              Marcar a revisión
            </Button>
          )}
          {formulario.estadoLectura === 'EN_REVISION' && (
            <Button tone="primary" size="sm" disabled={busy} onClick={handleFinalizarRevision}>
              Finalizar revisión
            </Button>
          )}
          {formulario.estadoLectura === 'LEIDO' && (
            <Button tone="ghost" size="sm" disabled={busy} onClick={handleMarcarNoLeido}>
              Marcar como no leído
            </Button>
          )}
        </div>
      </div>

      {formulario.leidoPorNombre && (
        <p className="sub" style={{ marginBottom: 18 }}>
          Leído por <strong>{formulario.leidoPorNombre}</strong> el {formatDateTime(formulario.fechaLectura)}
        </p>
      )}

      <div className="card card-pad">
        {secciones.map((s) => (
          <div key={s.label}>
            <div className="section-label">{s.label}</div>
            <dl className="deflist">
              {s.items.map(([dt, dd]) => (
                <div className="item" key={dt}>
                  <dt>{dt}</dt>
                  <dd>{dd}</dd>
                </div>
              ))}
            </dl>
          </div>
        ))}

        <div className="section-label">Adjuntos (opcionales)</div>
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
          <input ref={fileInputRef} type="file" onChange={handleUpload} style={{ display: 'none' }} id="file-up" />
          <Button tone="ghost" size="sm" onClick={() => fileInputRef.current?.click()}>
            + Adjuntar archivo
          </Button>
          {uploadError && <div className="banner-error" style={{ marginTop: 10 }}>{uploadError}</div>}
        </div>
      </div>
    </div>
  );
}
