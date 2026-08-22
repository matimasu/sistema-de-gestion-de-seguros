import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import {
  bandejaEnRevision,
  bandejaLeidos,
  bandejaPorEstadoOperativo,
  bandejaPrincipal,
  cambiarEstadoFormulario,
  finalizarRevision,
  marcarNoLeido,
  marcarRevision,
} from '../../api/formularios';
import { FolderTabs, Loading, EmptyState, EstadoBadge, Button, Icon } from '../../components/ui';
import { apiErrorMessage } from '../../api/client';
import { ESTADOS_LECTURA, ESTADOS_OPERATIVOS, TIPOS_FORMULARIO } from '../../utils/constants';
import { formatDateTime, initials } from '../../utils/format';

const PAGE_SIZE = 25;

function porOperativo(estadoOperativo) {
  return (params) => bandejaPorEstadoOperativo({ ...params, estadoOperativo });
}

// Las primeras 3 pestañas son por estado de LECTURA (¿lo abrió un empleado?); las últimas 4 son
// por estado OPERATIVO del siniestro (¿en qué etapa del trámite está?) — son dimensiones
// independientes (sección 5 del informe), por eso conviven acá sin pisarse.
const TABS = [
  { key: 'NO_LEIDO', label: 'Principal', fetcher: bandejaPrincipal, stripe: 'amber', tone: 'amber', icon: Icon.Inbox },
  { key: 'LEIDO', label: 'Leídos', fetcher: bandejaLeidos, stripe: 'muted', tone: 'teal', icon: Icon.Eye },
  { key: 'EN_REVISION', label: 'A revisión', fetcher: bandejaEnRevision, stripe: 'brick', tone: 'brick', icon: Icon.AlertTriangle },
  { key: 'EN_ANALISIS', label: 'En análisis', fetcher: porOperativo('EN_ANALISIS'), stripe: 'amber', tone: 'amber', icon: Icon.Search, porOperativo: true },
  { key: 'DOCUMENTACION_SOLICITADA', label: 'Información solicitada', fetcher: porOperativo('DOCUMENTACION_SOLICITADA'), stripe: 'brick', tone: 'brick', icon: Icon.ClipboardList, porOperativo: true },
  { key: 'RECHAZADO', label: 'Rechazados', fetcher: porOperativo('RECHAZADO'), stripe: 'brick', tone: 'brick', icon: Icon.AlertTriangle, porOperativo: true },
  { key: 'RESUELTO', label: 'Resueltos', fetcher: porOperativo('RESUELTO'), stripe: 'teal', tone: 'teal', icon: Icon.Check, porOperativo: true },
];

export default function Bandeja() {
  const [params, setParams] = useSearchParams();
  const navigate = useNavigate();

  const activeTab = params.get('vista') || 'NO_LEIDO';
  const filtroTipo = params.get('tipo') || '';
  const filtroEstadoOperativo = params.get('estadoOperativo') || '';
  const filtroCliente = params.get('cliente') || '';
  const filtroDesde = params.get('desde') || '';
  const filtroHasta = params.get('hasta') || '';
  const pagina = Number(params.get('page') || 0);

  const [items, setItems] = useState([]);
  const [pageInfo, setPageInfo] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [accionEnCursoId, setAccionEnCursoId] = useState(null);

  const [clienteInput, setClienteInput] = useState(filtroCliente);

  const tab = TABS.find((t) => t.key === activeTab) || TABS[0];

  function actualizarFiltro(clave, valor) {
    setParams((prev) => {
      const next = new URLSearchParams(prev);
      if (valor) next.set(clave, valor);
      else next.delete(clave);
      next.delete('page');
      return next;
    });
  }

  function irAPagina(n) {
    setParams((prev) => {
      const next = new URLSearchParams(prev);
      next.set('page', String(n));
      return next;
    });
  }

  // Búsqueda por cliente con debounce (evita un request por tecla) — se persiste en la URL
  // igual que el resto de los filtros, para que sean compartibles (sección 12 del informe).
  useEffect(() => {
    const t = setTimeout(() => {
      if (clienteInput !== filtroCliente) actualizarFiltro('cliente', clienteInput);
    }, 400);
    return () => clearTimeout(t);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [clienteInput]);

  function cargar() {
    let cancelled = false;
    setLoading(true);
    setError('');
    tab
      .fetcher({
        estadoOperativo: filtroEstadoOperativo || undefined,
        tipo: filtroTipo || undefined,
        cliente: filtroCliente || undefined,
        desde: filtroDesde || undefined,
        hasta: filtroHasta || undefined,
        page: pagina,
        size: PAGE_SIZE,
      })
      .then((data) => {
        if (cancelled) return;
        setItems(data.content);
        setPageInfo(data);
      })
      .catch((err) => !cancelled && setError(apiErrorMessage(err, 'No se pudo cargar la bandeja')))
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
  }

  useEffect(cargar, [tab, filtroTipo, filtroEstadoOperativo, filtroCliente, filtroDesde, filtroHasta, pagina]);

  async function ejecutarAccion(id, accion) {
    setAccionEnCursoId(id);
    try {
      await accion();
      cargar();
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo completar la acción'));
    } finally {
      setAccionEnCursoId(null);
    }
  }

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
          tone: t.tone,
          icon: t.icon,
          count: t.key === activeTab ? pageInfo?.totalElements : undefined,
        }))}
        active={activeTab}
        onChange={(key) =>
          setParams((prev) => {
            const next = new URLSearchParams(prev);
            next.set('vista', key);
            next.delete('page');
            return next;
          })
        }
      />

      <div className="tab-panel" data-tone={tab.tone}>
        <div className="filters-bar" data-tone={tab.tone}>
          <div className="field field-search">
            <label>Cliente</label>
            <div className="input-icon">
              <Icon.Search />
              <input
                type="text"
                placeholder="Buscar por nombre…"
                value={clienteInput}
                onChange={(e) => setClienteInput(e.target.value)}
              />
            </div>
          </div>
          <div className="field">
            <label>Tipo de formulario</label>
            <select value={filtroTipo} onChange={(e) => actualizarFiltro('tipo', e.target.value)}>
              <option value="">Todos</option>
              {Object.entries(TIPOS_FORMULARIO).map(([key, label]) => (
                <option key={key} value={key}>
                  {label}
                </option>
              ))}
            </select>
          </div>
          {!tab.porOperativo && (
            <div className="field">
              <label>Estado operativo</label>
              <select value={filtroEstadoOperativo} onChange={(e) => actualizarFiltro('estadoOperativo', e.target.value)}>
                <option value="">Todos</option>
                {Object.entries(ESTADOS_OPERATIVOS).map(([key, meta]) => (
                  <option key={key} value={key}>
                    {meta.label}
                  </option>
                ))}
              </select>
            </div>
          )}
          <div className="field">
            <label>Enviado desde</label>
            <input type="date" value={filtroDesde} onChange={(e) => actualizarFiltro('desde', e.target.value)} />
          </div>
          <div className="field">
            <label>Enviado hasta</label>
            <input type="date" value={filtroHasta} onChange={(e) => actualizarFiltro('hasta', e.target.value)} />
          </div>
        </div>

        {loading && <Loading label="Cargando bandeja" />}
        {!loading && error && (
          <div className="banner-error" style={{ margin: 18 }}>
            {error}
          </div>
        )}

        {!loading && !error && items.length === 0 && (
          <EmptyState
            icon={<Icon.Inbox width={26} height={26} />}
            title="No hay formularios acá"
            subtitle="No se encontraron denuncias que coincidan con los filtros aplicados."
          />
        )}

        {!loading && !error && items.length > 0 && (
          <>
            <table className="ledger-table">
              <thead>
                <tr>
                  <th></th>
                  <th>Cliente</th>
                  <th>Tipo</th>
                  <th>Ubicación</th>
                  <th>Enviado</th>
                  <th>Estado</th>
                  <th>Estado operativo</th>
                  <th>Responsable</th>
                  {activeTab === 'LEIDO' && <th>Leído por</th>}
                  <th>Acciones rápidas</th>
                </tr>
              </thead>
              <tbody>
                {items.map((f) => {
                  const busy = accionEnCursoId === f.id;
                  return (
                    <tr key={f.id} data-tone={tab.tone} onClick={() => navigate(`/bandeja/${f.id}`)}>
                      <td className="stripe">
                        <div className={`stripe-bar ${tab.stripe}`} />
                      </td>
                      <td>
                        <div className="row-client">
                          <span className="row-avatar">{initials(f.clienteNombre)}</span>
                          <span style={{ fontWeight: 600 }}>{f.clienteNombre}</span>
                        </div>
                      </td>
                      <td>
                        <span className="tag-chip">{TIPOS_FORMULARIO[f.tipoFormulario] || f.tipoFormulario}</span>
                      </td>
                      <td>
                        <span className="row-location">
                          <Icon.MapPin />
                          {[f.localidad, f.provincia].filter(Boolean).join(', ') || '—'}
                        </span>
                      </td>
                      <td className="mono">{formatDateTime(f.fechaEnvio)}</td>
                      <td>
                        <EstadoBadge estado={f.estadoLectura} config={ESTADOS_LECTURA} />
                      </td>
                      <td onClick={(e) => e.stopPropagation()}>
                        <select
                          value={f.estadoOperativo}
                          disabled={busy}
                          onChange={(e) => ejecutarAccion(f.id, () => cambiarEstadoFormulario(f.id, e.target.value, ''))}
                        >
                          {Object.entries(ESTADOS_OPERATIVOS).map(([key, meta]) => (
                            <option key={key} value={key}>
                              {meta.label}
                            </option>
                          ))}
                        </select>
                      </td>
                      <td>{f.responsableNombre || '—'}</td>
                      {activeTab === 'LEIDO' && (
                        <td>
                          <div>{f.leidoPorNombre || '—'}</div>
                          <div className="mono" style={{ fontSize: 11, color: 'var(--ink-500)' }}>
                            {formatDateTime(f.fechaLectura)}
                          </div>
                        </td>
                      )}
                      <td onClick={(e) => e.stopPropagation()} style={{ whiteSpace: 'nowrap' }}>
                        {activeTab === 'NO_LEIDO' && (
                          <Button tone="ghost" size="sm" disabled={busy} onClick={() => ejecutarAccion(f.id, () => marcarRevision(f.id))}>
                            A revisión
                          </Button>
                        )}
                        {activeTab === 'LEIDO' && (
                          <>
                            <Button tone="ghost" size="sm" disabled={busy} onClick={() => ejecutarAccion(f.id, () => marcarRevision(f.id))}>
                              A revisión
                            </Button>{' '}
                            <Button tone="ghost" size="sm" disabled={busy} onClick={() => ejecutarAccion(f.id, () => marcarNoLeido(f.id))}>
                              No leído
                            </Button>
                          </>
                        )}
                        {activeTab === 'EN_REVISION' && (
                          <Button tone="ghost" size="sm" disabled={busy} onClick={() => ejecutarAccion(f.id, () => finalizarRevision(f.id))}>
                            Finalizar revisión
                          </Button>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>

            {pageInfo && pageInfo.totalPages > 1 && (
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '14px 20px' }}>
                <span className="sub">
                  Página {pageInfo.number + 1} de {pageInfo.totalPages} · {pageInfo.totalElements} en total
                </span>
                <div style={{ display: 'flex', gap: 8 }}>
                  <Button tone="ghost" size="sm" disabled={pageInfo.first} onClick={() => irAPagina(pagina - 1)}>
                    Anterior
                  </Button>
                  <Button tone="ghost" size="sm" disabled={pageInfo.last} onClick={() => irAPagina(pagina + 1)}>
                    Siguiente
                  </Button>
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
}
