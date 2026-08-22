import { useEffect, useState } from 'react';
import { listarAuditoria } from '../../api/auditoria';
import { apiErrorMessage } from '../../api/client';
import { Loading, EmptyState, Icon } from '../../components/ui';
import { formatDateTime } from '../../utils/format';

/** Consulta del registro de auditoría (sección 9 del informe): quién hizo qué cambio y cuándo. */
export default function Auditoria() {
  const [entradas, setEntradas] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [filtroEntidad, setFiltroEntidad] = useState('');

  function cargar() {
    setLoading(true);
    setError('');
    listarAuditoria({ entidad: filtroEntidad || undefined })
      .then(setEntradas)
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar la auditoría')))
      .finally(() => setLoading(false));
  }

  useEffect(cargar, [filtroEntidad]);

  const entidades = ['CLIENTE', 'POLIZA', 'EMPLEADO', 'FORMULARIO', 'ARCHIVO_ADJUNTO'];

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Auditoría</h1>
          <p className="sub">Últimas acciones registradas en el sistema: quién hizo qué cambio y cuándo.</p>
        </div>
      </div>

      <div className="filters-bar" style={{ marginBottom: 16 }}>
        <div className="field">
          <label>Entidad</label>
          <select value={filtroEntidad} onChange={(e) => setFiltroEntidad(e.target.value)}>
            <option value="">Todas</option>
            {entidades.map((e) => (
              <option key={e} value={e}>
                {e}
              </option>
            ))}
          </select>
        </div>
      </div>

      <div className="card">
        {loading && <Loading label="Cargando auditoría" />}
        {!loading && error && <div className="banner-error" style={{ margin: 18 }}>{error}</div>}
        {!loading && !error && entradas.length === 0 && (
          <EmptyState icon={<Icon.Lock width={26} height={26} />} title="No hay entradas de auditoría todavía" />
        )}

        {!loading && !error && entradas.length > 0 && (
          <table className="ledger-table">
            <thead>
              <tr>
                <th>Fecha</th>
                <th>Usuario</th>
                <th>Acción</th>
                <th>Entidad</th>
                <th>ID</th>
                <th>IP</th>
                <th>Detalle</th>
              </tr>
            </thead>
            <tbody>
              {entradas.map((a) => (
                <tr key={a.id} className="no-hover">
                  <td className="mono">{formatDateTime(a.fecha)}</td>
                  <td>{a.usuarioEmail || '—'}</td>
                  <td className="mono">{a.accion}</td>
                  <td>{a.entidad}</td>
                  <td className="mono">{a.entidadId ?? '—'}</td>
                  <td className="mono">{a.ip || '—'}</td>
                  <td>{a.descripcion || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
