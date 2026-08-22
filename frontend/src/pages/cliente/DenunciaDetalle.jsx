import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { listarArchivosFormulario, obtenerFormulario, subirArchivoFormulario } from '../../api/formularios';
import { apiErrorMessage } from '../../api/client';
import { Badge, EstadoBadge, Loading, Dropzone } from '../../components/ui';
import ArchivoPreviewModal from '../../components/ArchivoPreviewModal';
import { ESTADOS_OPERATIVOS_CLIENTE, TIPOS_FORMULARIO } from '../../utils/constants';
import { formatDateTime } from '../../utils/format';
import { getSecciones } from '../bandeja/formularioFields';

/** Igual al detalle que ve Empleado/Admin, pero sin acciones de bandeja (esas son solo para staff). */
export default function DenunciaDetalle() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [formulario, setFormulario] = useState(null);
  const [archivos, setArchivos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [uploadError, setUploadError] = useState('');
  const [previewArchivo, setPreviewArchivo] = useState(null);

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

  async function handleUpload(files) {
    setUploadError('');
    const fallidos = [];
    for (const file of files) {
      try {
        const nuevo = await subirArchivoFormulario(id, file);
        setArchivos((prev) => [...prev, nuevo]);
      } catch {
        fallidos.push(file.name);
      }
    }
    if (fallidos.length) {
      setUploadError(`No se pudieron adjuntar: ${fallidos.join(', ')}`);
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
        <EstadoBadge estado={formulario.estadoOperativo} config={ESTADOS_OPERATIVOS_CLIENTE} />
      </div>

      <p className="sub" style={{ marginBottom: 18 }}>
        {ESTADOS_OPERATIVOS_CLIENTE[formulario.estadoOperativo]?.descripcion}
      </p>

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
            <a
              href="#"
              onClick={(e) => {
                e.preventDefault();
                setPreviewArchivo(a);
              }}
            >
              {a.nombreOriginal}
            </a>
            <Badge tone={a.validado ? 'teal' : 'amber'}>{a.validado ? 'Validado' : 'Sin validar'}</Badge>
          </div>
        ))}

        <div style={{ marginTop: 14 }}>
          <Dropzone accept=".pdf,.jpg,.jpeg,.png" hint="PDF, JPG o PNG" onFiles={handleUpload} />
          {uploadError && <div className="banner-error" style={{ marginTop: 10 }}>{uploadError}</div>}
        </div>
      </div>

      {previewArchivo && <ArchivoPreviewModal archivo={previewArchivo} onClose={() => setPreviewArchivo(null)} />}
    </div>
  );
}
