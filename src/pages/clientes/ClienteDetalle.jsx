import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { obtenerCliente } from '../../api/clientes';
import { listarPolizasPorCliente } from '../../api/polizas';
import { listarFormulariosPorCliente } from '../../api/formularios';
import { apiErrorMessage } from '../../api/client';
import { Loading, Badge, EstadoBadge, Button, EmptyState } from '../../components/ui';
import { ESTADOS_LECTURA, TIPOS_CLIENTE, TIPOS_FORMULARIO, TIPOS_POLIZA } from '../../utils/constants';
import { formatDate, formatDateTime } from '../../utils/format';
import PolizaFormModal from '../polizas/PolizaFormModal';

export default function ClienteDetalle() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [cliente, setCliente] = useState(null);
  const [polizas, setPolizas] = useState([]);
  const [formularios, setFormularios] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showPolizaModal, setShowPolizaModal] = useState(false);

  function cargar() {
    setLoading(true);
    setError('');
    Promise.all([obtenerCliente(id), listarPolizasPorCliente(id), listarFormulariosPorCliente(id)])
      .then(([c, p, f]) => {
        setCliente(c);
        setPolizas(p);
        setFormularios(f);
      })
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar el cliente')))
      .finally(() => setLoading(false));
  }

  useEffect(cargar, [id]);

  if (loading) return <Loading label="Cargando cliente" />;
  if (error) return <div className="banner-error">{error}</div>;
  if (!cliente) return null;

  const nombre =
    cliente.tipoCliente === 'EMPRESA' ? cliente.razonSocial : `${cliente.nombre || ''} ${cliente.apellido || ''}`.trim();

  return (
    <div>
      <button className="btn btn-ghost btn-sm" onClick={() => navigate('/clientes')} style={{ marginBottom: 16 }}>
        ← Volver a clientes
      </button>

      <div className="page-head">
        <div>
          <span className="auth-eyebrow">{TIPOS_CLIENTE[cliente.tipoCliente]}</span>
          <h1>{nombre || cliente.email}</h1>
          <p className="sub">{cliente.email}</p>
        </div>
        <Badge tone={cliente.activo ? 'teal' : 'neutral'}>{cliente.activo ? 'Activo' : 'Inactivo'}</Badge>
      </div>

      <div className="card card-pad" style={{ marginBottom: 20 }}>
        <div className="section-label" style={{ marginTop: 0 }}>Datos del cliente</div>
        <dl className="deflist">
          <div className="item">
            <dt>Teléfono</dt>
            <dd>{cliente.telefono || '—'}</dd>
          </div>
          <div className="item">
            <dt>Alta</dt>
            <dd>{formatDateTime(cliente.fechaAlta)}</dd>
          </div>
          {cliente.tipoCliente === 'PERSONA' ? (
            <>
              <div className="item">
                <dt>DNI</dt>
                <dd className="mono">{cliente.dni || '—'}</dd>
              </div>
              <div className="item">
                <dt>Fecha de nacimiento</dt>
                <dd>{formatDate(cliente.fechaNacimiento)}</dd>
              </div>
            </>
          ) : (
            <>
              <div className="item">
                <dt>CUIT</dt>
                <dd className="mono">{cliente.cuit || '—'}</dd>
              </div>
              <div className="item">
                <dt>Colegio</dt>
                <dd>{cliente.esColegio ? 'Sí (habilita salida didáctica)' : 'No'}</dd>
              </div>
            </>
          )}
        </dl>
      </div>

      <div className="page-head">
        <h2>Pólizas</h2>
        <Button tone="primary" size="sm" onClick={() => setShowPolizaModal(true)}>
          + Nueva póliza
        </Button>
      </div>
      <div className="card" style={{ marginBottom: 24 }}>
        {polizas.length === 0 ? (
          <EmptyState icon="📄" title="Sin pólizas cargadas" subtitle="Este cliente todavía no tiene pólizas." />
        ) : (
          <table className="ledger-table">
            <thead>
              <tr>
                <th>N° póliza</th>
                <th>Tipo</th>
                <th>Vigencia</th>
                <th>Estado</th>
              </tr>
            </thead>
            <tbody>
              {polizas.map((p) => (
                <tr key={p.id} onClick={() => navigate(`/polizas/${p.id}`)}>
                  <td className="mono" style={{ fontWeight: 600 }}>{p.numeroPoliza}</td>
                  <td>{TIPOS_POLIZA[p.tipoPoliza]}</td>
                  <td>
                    {formatDate(p.fechaInicio)} — {formatDate(p.fechaFin)}
                  </td>
                  <td>
                    <Badge tone={p.vigente ? 'teal' : 'brick'}>{p.vigente ? 'Vigente' : 'Vencida'}</Badge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <h2 style={{ marginBottom: 12 }}>Historial de denuncias</h2>
      <div className="card">
        {formularios.length === 0 ? (
          <EmptyState icon="📬" title="Sin denuncias" subtitle="Este cliente todavía no envió formularios de siniestro." />
        ) : (
          <table className="ledger-table">
            <thead>
              <tr>
                <th>Tipo</th>
                <th>Ubicación</th>
                <th>Enviado</th>
                <th>Estado</th>
              </tr>
            </thead>
            <tbody>
              {formularios.map((f) => (
                <tr key={f.id} onClick={() => navigate(`/bandeja/${f.id}`)}>
                  <td style={{ fontWeight: 600 }}>{TIPOS_FORMULARIO[f.tipoFormulario]}</td>
                  <td>{[f.localidad, f.provincia].filter(Boolean).join(', ') || '—'}</td>
                  <td className="mono">{formatDateTime(f.fechaEnvio)}</td>
                  <td>
                    <EstadoBadge estado={f.estadoLectura} config={ESTADOS_LECTURA} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {showPolizaModal && (
        <PolizaFormModal
          clienteFijo={cliente}
          onClose={() => setShowPolizaModal(false)}
          onCreated={(nueva) => {
            setShowPolizaModal(false);
            setPolizas((prev) => [...prev, nueva]);
          }}
        />
      )}
    </div>
  );
}
