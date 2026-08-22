import { useEffect, useState } from 'react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Line,
  LineChart,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { obtenerEstadisticas } from '../../api/estadisticas';
import { apiErrorMessage } from '../../api/client';
import { Loading, EmptyState, Button, Icon } from '../../components/ui';
import { TIPOS_FORMULARIO } from '../../utils/constants';
import { exportarEstadisticasExcel } from '../../utils/exportarEstadisticasExcel';
import { formatDate, initials } from '../../utils/format';

const COLORES_TIPO = ['#cb9a2e', '#1c9482', '#b8495e', '#2e3a4d', '#8a6212'];

export default function Estadisticas() {
  const [filtros, setFiltros] = useState({ desde: '', hasta: '', clienteId: '', tipoSiniestro: '' });
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [exportando, setExportando] = useState(false);

  function cargar(f = filtros) {
    setLoading(true);
    setError('');
    obtenerEstadisticas(f)
      .then(setData)
      .catch((err) => setError(apiErrorMessage(err, 'No se pudieron cargar las estadísticas')))
      .finally(() => setLoading(false));
  }

  // Solo se carga al montar: los filtros se aplican al tocar "Aplicar filtros" (handleFiltrar),
  // no en cada tecleo, asi que `filtros` deliberadamente no va en las dependencias.
  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(cargar, []);

  function handleFiltrar(e) {
    e.preventDefault();
    cargar(filtros);
  }

  async function handleExportar() {
    setExportando(true);
    try {
      await exportarEstadisticasExcel(data, filtros);
    } finally {
      setExportando(false);
    }
  }

  const porFecha = Object.entries(data?.formulariosPorFecha || {})
    .sort(([a], [b]) => a.localeCompare(b))
    .map(([fecha, cantidad]) => ({ fecha: formatDate(fecha), cantidad }));

  const porTipo = Object.entries(data?.formulariosPorTipo || {}).map(([tipo, cantidad]) => ({
    tipo: TIPOS_FORMULARIO[tipo] || tipo,
    cantidad,
  }));

  const tiempoLectura = (data?.tiempoPromedioLecturaPorEmpleado || []).map((t) => ({
    empleado: t.empleadoEmail.split('@')[0],
    minutos: t.promedioMinutos,
  }));

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Estadísticas</h1>
          <p className="sub">Vista general de la operación: denuncias recibidas, tiempos de gestión y pólizas por vencer.</p>
        </div>
        {data && (
          <Button tone="ghost" disabled={exportando} onClick={handleExportar}>
            {exportando ? 'Exportando…' : 'Exportar a Excel'}
          </Button>
        )}
      </div>

      <form className="card" onSubmit={handleFiltrar} style={{ marginBottom: 20 }}>
        <div className="filters-bar" data-tone="teal">
          <div className="field">
            <label>Desde</label>
            <input
              type="date"
              value={filtros.desde}
              onChange={(e) => setFiltros((p) => ({ ...p, desde: e.target.value }))}
            />
          </div>
          <div className="field">
            <label>Hasta</label>
            <input
              type="date"
              value={filtros.hasta}
              onChange={(e) => setFiltros((p) => ({ ...p, hasta: e.target.value }))}
            />
          </div>
          <div className="field">
            <label>Tipo de siniestro</label>
            <select
              value={filtros.tipoSiniestro}
              onChange={(e) => setFiltros((p) => ({ ...p, tipoSiniestro: e.target.value }))}
            >
              <option value="">Todos</option>
              {Object.entries(TIPOS_FORMULARIO).map(([key, label]) => (
                <option key={key} value={key}>
                  {label}
                </option>
              ))}
            </select>
          </div>
          <button className="btn btn-primary" type="submit">
            Aplicar filtros
          </button>
        </div>
      </form>

      {loading && <Loading label="Calculando estadísticas" />}
      {!loading && error && <div className="banner-error">{error}</div>}

      {!loading && !error && data && (
        <>
          <div className="stat-row">
            <div className="stat-tile">
              <div className="num">{data.totalFormularios}</div>
              <div className="lbl">Total de denuncias</div>
            </div>
            <div className="stat-tile">
              <div className="num">{data.siniestrosAbiertos}</div>
              <div className="lbl">Siniestros abiertos</div>
            </div>
            <div className="stat-tile">
              <div className="num">{data.siniestrosCerrados}</div>
              <div className="lbl">Siniestros cerrados</div>
            </div>
            <div className="stat-tile">
              <div className="num">{data.porcentajeResuelto}%</div>
              <div className="lbl">Resueltos</div>
            </div>
            <div className="stat-tile">
              <div className="num">{data.porcentajeDocumentacionSolicitada}%</div>
              <div className="lbl">Esperando documentación</div>
            </div>
            <div className="stat-tile">
              <div className="num">{data.tiempoPromedioResolucionMinutos}</div>
              <div className="lbl">Min. promedio hasta resolución</div>
            </div>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20 }}>
            <div className="card card-pad">
              <div className="section-label" style={{ marginTop: 0 }}>Denuncias por día</div>
              {porFecha.length === 0 ? (
                <EmptyState icon={<Icon.BarChart width={26} height={26} />} title="Sin datos" subtitle="No hay denuncias en el rango seleccionado." />
              ) : (
                <ResponsiveContainer width="100%" height={260}>
                  <LineChart data={porFecha}>
                    <CartesianGrid strokeDasharray="3 3" stroke="var(--line)" />
                    <XAxis dataKey="fecha" tick={{ fontSize: 11 }} />
                    <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
                    <Tooltip />
                    <Line type="monotone" dataKey="cantidad" stroke="#b3841f" strokeWidth={2} dot={false} name="Denuncias" />
                  </LineChart>
                </ResponsiveContainer>
              )}
            </div>

            <div className="card card-pad">
              <div className="section-label" style={{ marginTop: 0 }}>Denuncias por tipo de siniestro</div>
              {porTipo.length === 0 ? (
                <EmptyState icon={<Icon.BarChart width={26} height={26} />} title="Sin datos" subtitle="No hay denuncias en el rango seleccionado." />
              ) : (
                <ResponsiveContainer width="100%" height={260}>
                  <PieChart>
                    <Pie data={porTipo} dataKey="cantidad" nameKey="tipo" innerRadius={55} outerRadius={90} paddingAngle={2}>
                      {porTipo.map((entry, idx) => (
                        <Cell key={entry.tipo} fill={COLORES_TIPO[idx % COLORES_TIPO.length]} />
                      ))}
                    </Pie>
                    <Legend verticalAlign="bottom" height={36} wrapperStyle={{ fontSize: 12 }} />
                    <Tooltip />
                  </PieChart>
                </ResponsiveContainer>
              )}
            </div>

            <div className="card card-pad">
              <div className="section-label" style={{ marginTop: 0 }}>Tiempo promedio de lectura por empleado</div>
              {tiempoLectura.length === 0 ? (
                <EmptyState icon="⏱️" title="Sin datos" subtitle="Todavía no hay formularios leídos en el rango seleccionado." />
              ) : (
                <ResponsiveContainer width="100%" height={260}>
                  <BarChart data={tiempoLectura}>
                    <CartesianGrid strokeDasharray="3 3" stroke="var(--line)" />
                    <XAxis dataKey="empleado" tick={{ fontSize: 11 }} />
                    <YAxis allowDecimals={false} tick={{ fontSize: 11 }} unit=" min" />
                    <Tooltip />
                    <Bar dataKey="minutos" fill="#1c9482" name="Minutos promedio" radius={[4, 4, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              )}
            </div>

            <div className="card card-pad">
              <div className="section-label" style={{ marginTop: 0 }}>Siniestros asignados por empleado</div>
              {(data.siniestrosPorEmpleado || []).length === 0 ? (
                <EmptyState icon={<Icon.Users width={26} height={26} />} title="Sin datos" subtitle="Todavía no hay siniestros con responsable asignado." />
              ) : (
                <table className="ledger-table">
                  <tbody>
                    {data.siniestrosPorEmpleado.map((e) => (
                      <tr className="no-hover" key={e.empleadoId}>
                        <td>
                          <div className="row-client">
                            <span className="row-avatar">{initials(e.empleadoEmail)}</span>
                            {e.empleadoEmail}
                          </div>
                        </td>
                        <td className="mono" style={{ textAlign: 'right' }}>{e.cantidadAsignados}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>

            <div className="card card-pad">
              <div className="section-label" style={{ marginTop: 0 }}>Ranking de clientes con más denuncias</div>
              {(data.rankingClientes || []).length === 0 ? (
                <EmptyState icon="🏆" title="Sin datos" subtitle="No hay denuncias en el rango seleccionado." />
              ) : (
                <table className="ledger-table">
                  <tbody>
                    {data.rankingClientes.map((c) => (
                      <tr className="no-hover" key={c.clienteId}>
                        <td>
                          <div className="row-client">
                            <span className="row-avatar">{initials(c.clienteNombre)}</span>
                            {c.clienteNombre}
                          </div>
                        </td>
                        <td className="mono" style={{ textAlign: 'right' }}>{c.cantidadFormularios}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>

            <div className="card card-pad">
              <div className="section-label" style={{ marginTop: 0 }}>Pólizas próximas a vencer (30 días)</div>
              {(data.polizasProximasAVencer || []).length === 0 ? (
                <EmptyState icon={<Icon.FileText width={26} height={26} />} title="Sin datos" subtitle="No hay pólizas próximas a vencer." />
              ) : (
                <table className="ledger-table">
                  <thead>
                    <tr>
                      <th>N° póliza</th>
                      <th>Cliente</th>
                      <th>Vence</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.polizasProximasAVencer.map((p) => (
                      <tr className="no-hover" key={p.polizaId}>
                        <td className="mono">{p.numeroPoliza}</td>
                        <td>
                          <div className="row-client">
                            <span className="row-avatar">{initials(p.clienteNombre)}</span>
                            {p.clienteNombre}
                          </div>
                        </td>
                        <td className="mono">{formatDate(p.fechaFin)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          </div>
        </>
      )}
    </div>
  );
}
