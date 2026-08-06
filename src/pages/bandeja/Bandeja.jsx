import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { bandejaEnRevision, bandejaLeidos, bandejaPrincipal } from '../../api/formularios';
import { FolderTabs, Loading, EmptyState, EstadoBadge } from '../../components/ui';
import { apiErrorMessage } from '../../api/client';
import { ESTADOS_LECTURA, TIPOS_FORMULARIO } from '../../utils/constants';
import { formatDateTime } from '../../utils/format';

const TABS = [
  { key: 'NO_LEIDO', label: 'Principal', fetcher: bandejaPrincipal, stripe: 'amber' },
  { key: 'LEIDO', label: 'Leídos', fetcher: bandejaLeidos, stripe: 'muted' },
  { key: 'EN_REVISION', label: 'A revisión', fetcher: bandejaEnRevision, stripe: 'brick' },
];

export default function Bandeja() {
  const [params, setParams] = useSearchParams();
  const activeTab = params.get('vista') || 'NO_LEIDO';
  const navigate = useNavigate();

  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [filtroCliente, setFiltroCliente] = useState('');
  const [filtroTipo, setFiltroTipo] = useState('');
  const [filtroDesde, setFiltroDesde] = useState('');
  const [filtroHasta, setFiltroHasta] = useState('');

  const tab = TABS.find((t) => t.key === activeTab) || TABS[0];

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError('');
    tab
      .fetcher()
      .then((data) => !cancelled && setItems(data))
      .catch((err) => !cancelled && setError(apiErrorMessage(err, 'No se pudo cargar la bandeja')))
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
  }, [activeTab]);

  const filtered = useMemo(() => {
    return items.filter((f) => {
      if (filtroCliente && !f.clienteNombre?.toLowerCase().includes(filtroCliente.toLowerCase())) {
        return false;
      }
      if (filtroTipo && f.tipoFormulario !== filtroTipo) return false;
      if (filtroDesde && f.fechaEnvio < filtroDesde) return false;
      if (filtroHasta && f.fechaEnvio > filtroHasta + 'T23:59:59') return false;
      return true;
    });
  }, [items, filtroCliente, filtroTipo, filtroDesde, filtroHasta]);

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Bandeja de siniestros</h1>
          <p className="sub">Denuncias enviadas por los clientes, organizadas como una bandeja de entrada.</p>
        </div>
      </div>

      <FolderTabs
        tabs={TABS.map((t) => ({
          key: t.key,
          label: t.label,
          count: t.key === activeTab ? filtered.length : undefined,
        }))}
        active={activeTab}
        onChange={(key) => setParams({ vista: key })}
      />

      <div className="tab-panel">
        <div className="filters-bar">
          <div className="field">
            <label>Cliente</label>
            <input
              type="text"
              placeholder="Buscar por nombre…"
              value={filtroCliente}
              onChange={(e) => setFiltroCliente(e.target.value)}
            />
          </div>
          <div className="field">
            <label>Tipo de formulario</label>
            <select value={filtroTipo} onChange={(e) => setFiltroTipo(e.target.value)}>
              <option value="">Todos</option>
              {Object.entries(TIPOS_FORMULARIO).map(([key, label]) => (
                <option key={key} value={key}>
                  {label}
                </option>
              ))}
            </select>
          </div>
          <div className="field">
            <label>Enviado desde</label>
            <input type="date" value={filtroDesde} onChange={(e) => setFiltroDesde(e.target.value)} />
          </div>
          <div className="field">
            <label>Enviado hasta</label>
            <input type="date" value={filtroHasta} onChange={(e) => setFiltroHasta(e.target.value)} />
          </div>
        </div>

        {loading && <Loading label="Cargando bandeja" />}
        {!loading && error && (
          <div className="banner-error" style={{ margin: 18 }}>
            {error}
          </div>
        )}

        {!loading && !error && filtered.length === 0 && (
          <EmptyState
            icon="📭"
            title="No hay formularios acá"
            subtitle="No se encontraron denuncias que coincidan con los filtros aplicados."
          />
        )}

        {!loading && !error && filtered.length > 0 && (
          <table className="ledger-table">
            <thead>
              <tr>
                <th></th>
                <th>Cliente</th>
                <th>Tipo</th>
                <th>Ubicación</th>
                <th>Enviado</th>
                <th>Estado</th>
                {activeTab === 'LEIDO' && <th>Leído por</th>}
              </tr>
            </thead>
            <tbody>
              {filtered.map((f) => (
                <tr key={f.id} onClick={() => navigate(`/bandeja/${f.id}`)}>
                  <td className="stripe">
                    <div className={`stripe-bar ${tab.stripe}`} />
                  </td>
                  <td style={{ fontWeight: 600 }}>{f.clienteNombre}</td>
                  <td>{TIPOS_FORMULARIO[f.tipoFormulario] || f.tipoFormulario}</td>
                  <td>{[f.localidad, f.provincia].filter(Boolean).join(', ') || '—'}</td>
                  <td className="mono">{formatDateTime(f.fechaEnvio)}</td>
                  <td>
                    <EstadoBadge estado={f.estadoLectura} config={ESTADOS_LECTURA} />
                  </td>
                  {activeTab === 'LEIDO' && (
                    <td>
                      <div>{f.leidoPorNombre || '—'}</div>
                      <div className="mono" style={{ fontSize: 11, color: 'var(--ink-500)' }}>
                        {formatDateTime(f.fechaLectura)}
                      </div>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
