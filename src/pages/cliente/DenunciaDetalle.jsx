import { useEffect, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { listarArchivosFormulario, obtenerFormulario, subirArchivoFormulario } from '../../api/formularios';
import { API_URL, apiErrorMessage } from '../../api/client';
import { Badge, EstadoBadge, Loading, Button } from '../../components/ui';
import { ESTADOS_LECTURA, TIPOS_FORMULARIO } from '../../utils/constants';
import { formatDateTime } from '../../utils/format';
import { getSecciones } from '../bandeja/formularioFields';

/** Igual al detalle que ve Empleado/Admin, pero sin acciones de bandeja (esas son solo para staff). */
export default function DenunciaDetalle() {
  const { id } = useParams();
  const navigate = useNavigate();
  const fileInputRef = useRef(null);

  const [formulario, setFormulario] = useState(null);
  const [archivos, setArchivos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [uploadError, setUploadError] = useState('');

  function cargar() {
    setLoading(true);
    setError('');
    Promise.all([obtenerFormulario(id), listarArchivosFormulario(id)])
      .then(([f, a]) => {
        setFormulario(f);
        setArchivos(a);
      })
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar la denuncia')))
      .finally(() => setLoading(false));
  }

  useEffect(cargar, [id]);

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

  if (loading) return <Loading label="Cargando denuncia" />;
  if (error) return <div className="banner-error">{error}</div>;
  if (!formulario) return null;

  const secciones = getSecciones(formulario);

  return (
    <div>
      <button className="btn btn-ghost btn-sm" onClick={() => navigate('/panel-cliente/denuncias')} style={{ marginBottom: 16 }}>
        ← Volver a mis denuncias
      </button>

      <div className="page-head">
        <div>
          <span className="auth-eyebrow">{TIPOS_FORMULARIO[formulario.tipoFormulario]}</span>
          <h1>Denuncia enviada el {formatDateTime(formulario.fechaEnvio)}</h1>
          {formulario.numeroPoliza && <p className="sub">Póliza {formulario.numeroPoliza}</p>}
        </div>
        <EstadoBadge estado={formulario.estadoLectura} config={ESTADOS_LECTURA} />
      </div>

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
            <Badge tone={a.validado ? 'teal' : 'amber'}>{a.validado ? 'Validado' : 'Sin validar'}</Badge>
          </div>
        ))}

        <div style={{ marginTop: 14 }}>
          <input ref={fileInputRef} type="file" onChange={handleUpload} style={{ display: 'none' }} />
          <Button tone="ghost" size="sm" onClick={() => fileInputRef.current?.click()}>
            + Adjuntar archivo
          </Button>
          {uploadError && <div className="banner-error" style={{ marginTop: 10 }}>{uploadError}</div>}
        </div>
      </div>
    </div>
  );
}
