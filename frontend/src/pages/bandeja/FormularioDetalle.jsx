import { useEffect, useState, useRef } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  asignarResponsable,
  cambiarEstadoFormulario,
  cerrarFormulario,
  finalizarRevision,
  historialFormulario,
  listarArchivosFormulario,
  marcarNoLeido,
  marcarRevision,
  obtenerFormulario,
  solicitarDocumentacion,
  subirArchivoFormulario,
} from '../../api/formularios';
import { eliminarArchivo } from '../../api/archivos';
import ArchivoPreviewModal from '../../components/ArchivoPreviewModal';
import { listarEmpleados } from '../../api/empleados';
import { apiErrorMessage } from '../../api/client';
import { EstadoBadge, Loading, Button, Field } from '../../components/ui';
import CerrarSiniestroModal from '../../components/CerrarSiniestroModal';
import { ESTADOS_LECTURA, ESTADOS_OPERATIVOS, TIPOS_FORMULARIO } from '../../utils/constants';
import { formatDateTime } from '../../utils/format';
import { getSecciones } from './formularioFields';

export default function FormularioDetalle() {
  const { id } = useParams();
  const navigate = useNavigate();
  const fileInputRef = useRef(null);

  const [formulario, setFormulario] = useState(null);
  const [archivos, setArchivos] = useState([]);
  const [historial, setHistorial] = useState([]);
  const [empleados, setEmpleados] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [uploadError, setUploadError] = useState('');
  const [workflowBusy, setWorkflowBusy] = useState(false);
  const [workflowError, setWorkflowError] = useState('');
  const [mostrarCierre, setMostrarCierre] = useState(false);
  const [previewArchivo, setPreviewArchivo] = useState(null);

  function cargar() {
    setLoading(true);
    setError('');
    Promise.all([obtenerFormulario(id), listarArchivosFormulario(id), historialFormulario(id), listarEmpleados()])
      .then(([f, a, h, emp]) => {
        setFormulario(f);
        setArchivos(a);
        setHistorial(h);
        setEmpleados(emp.filter((e) => e.activo));
      })
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar el formulario')))
      .finally(() => setLoading(false));
  }

  useEffect(cargar, [id]);

  async function recargarHistorial() {
    try {
      setHistorial(await historialFormulario(id));
    } catch {
      // El estado ya se actualizo; si esto falla el historial se puede ver refrescando la pagina.
    }
  }

  async function handleCambiarEstado(estadoOperativo) {
    setWorkflowBusy(true);
    setWorkflowError('');
    try {
      const actualizado = await cambiarEstadoFormulario(id, estadoOperativo, '');
      setFormulario(actualizado);
      await recargarHistorial();
    } catch (err) {
      setWorkflowError(apiErrorMessage(err, 'No se pudo cambiar el estado'));
    } finally {
      setWorkflowBusy(false);
    }
  }

  async function handleAsignarResponsable(empleadoId) {
    setWorkflowBusy(true);
    setWorkflowError('');
    try {
      const actualizado = await asignarResponsable(id, empleadoId ? Number(empleadoId) : null);
      setFormulario(actualizado);
      await recargarHistorial();
    } catch (err) {
      setWorkflowError(apiErrorMessage(err, 'No se pudo asignar el responsable'));
    } finally {
      setWorkflowBusy(false);
    }
  }

  async function handleSolicitarDocumentacion() {
    const mensaje = window.prompt('¿Qué documentación falta? (opcional)');
    if (mensaje === null) return;
    setWorkflowBusy(true);
    setWorkflowError('');
    try {
      const actualizado = await solicitarDocumentacion(id, mensaje);
      setFormulario(actualizado);
      await recargarHistorial();
    } catch (err) {
      setWorkflowError(apiErrorMessage(err, 'No se pudo solicitar la documentación'));
    } finally {
      setWorkflowBusy(false);
    }
  }

  async function handleCerrar(resultado, motivo) {
    setWorkflowBusy(true);
    setWorkflowError('');
    try {
      const actualizado = await cerrarFormulario(id, resultado, motivo);
      setFormulario(actualizado);
      await recargarHistorial();
      setMostrarCierre(false);
    } catch (err) {
      setWorkflowError(apiErrorMessage(err, 'No se pudo cerrar el siniestro'));
    } finally {
      setWorkflowBusy(false);
    }
  }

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

  async function handleEliminarArchivo(archivoId) {
    if (!window.confirm('¿Eliminar este archivo? Esta acción no se puede deshacer.')) return;
    try {
      await eliminarArchivo(archivoId);
      setArchivos((prev) => prev.filter((a) => a.id !== archivoId));
    } catch (err) {
      setUploadError(apiErrorMessage(err, 'No se pudo eliminar el archivo'));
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

      <div className="card card-pad" style={{ marginBottom: 20 }}>
        <div className="section-label" style={{ marginTop: 0 }}>Estado y responsable</div>
        <div className="form-grid">
          <Field label="Estado operativo">
            <select
              value={formulario.estadoOperativo}
              disabled={workflowBusy}
              onChange={(e) => handleCambiarEstado(e.target.value)}
            >
              {Object.entries(ESTADOS_OPERATIVOS).map(([key, meta]) => (
                <option key={key} value={key}>
                  {meta.label}
                </option>
              ))}
            </select>
          </Field>
          <Field label="Responsable">
            <select
              value={formulario.responsableId || ''}
              disabled={workflowBusy}
              onChange={(e) => handleAsignarResponsable(e.target.value)}
            >
              <option value="">Sin asignar</option>
              {empleados.map((emp) => (
                <option key={emp.id} value={emp.id}>
                  {emp.email}
                </option>
              ))}
            </select>
          </Field>
        </div>

        {formulario.motivoCierre && (
          <p className="sub" style={{ marginTop: 4 }}>Motivo de cierre: {formulario.motivoCierre}</p>
        )}

        <div style={{ display: 'flex', gap: 8, marginTop: 14, flexWrap: 'wrap' }}>
          <Button tone="amber" size="sm" disabled={workflowBusy} onClick={handleSolicitarDocumentacion}>
            Solicitar documentación
          </Button>
          <Button tone="primary" size="sm" disabled={workflowBusy} onClick={() => setMostrarCierre(true)}>
            Cerrar siniestro
          </Button>
        </div>
        {workflowError && <div className="banner-error" style={{ marginTop: 10 }}>{workflowError}</div>}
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
            <a
              href="#"
              onClick={(e) => {
                e.preventDefault();
                setPreviewArchivo(a);
              }}
            >
              {a.nombreOriginal}
            </a>
            <Button tone="ghost" size="sm" onClick={() => handleEliminarArchivo(a.id)}>
              Eliminar
            </Button>
          </div>
        ))}

        <div style={{ marginTop: 14 }}>
          <input
            ref={fileInputRef}
            type="file"
            accept=".pdf,.jpg,.jpeg,.png"
            onChange={handleUpload}
            style={{ display: 'none' }}
            id="file-up"
          />
          <Button tone="ghost" size="sm" onClick={() => fileInputRef.current?.click()}>
            + Adjuntar archivo
          </Button>
          {uploadError && <div className="banner-error" style={{ marginTop: 10 }}>{uploadError}</div>}
        </div>
      </div>

      <div className="card card-pad" style={{ marginTop: 20 }}>
        <div className="section-label" style={{ marginTop: 0 }}>Historial</div>
        {historial.length === 0 && <p className="sub">Todavía no hay eventos registrados.</p>}
        {historial.length > 0 && (
          <dl className="deflist">
            {historial.map((h) => (
              <div className="item" key={h.id}>
                <dt className="mono">{formatDateTime(h.fecha)}</dt>
                <dd>{h.descripcion}</dd>
              </div>
            ))}
          </dl>
        )}
      </div>

      {mostrarCierre && (
        <CerrarSiniestroModal
          onClose={() => setMostrarCierre(false)}
          onConfirm={handleCerrar}
          saving={workflowBusy}
        />
      )}

      {previewArchivo && <ArchivoPreviewModal archivo={previewArchivo} onClose={() => setPreviewArchivo(null)} />}
    </div>
  );
}
