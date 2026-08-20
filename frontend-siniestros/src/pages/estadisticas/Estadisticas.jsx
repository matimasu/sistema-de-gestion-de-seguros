import { useEffect, useState } from 'react';
import { obtenerEstadisticas } from '../../api/estadisticas';
import { apiErrorMessage } from '../../api/client';
import { Loading, EmptyState, Icon } from '../../components/ui';
import { TIPOS_FORMULARIO } from '../../utils/constants';
import { formatDate, initials } from '../../utils/format';

export default function Estadisticas() {
  const [filtros, setFiltros] = useState({ desde: '', hasta: '', clienteId: '', tipoSiniestro: '' });
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  function cargar(f = filtros) {
    setLoading(true);
    setError('');
    obtenerEstadisticas(f)
      .then(setData)
      .catch((err) => setError(apiErrorMessage(err, 'No se pudieron cargar las estadísticas')))
      .finally(() => setLoading(false));
  }

  useEffect(cargar, []);

  function handleFiltrar(e) {
    e.preventDefault();
    cargar(filtros);
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Estadísticas</h1>
          <p className="sub">Vista general de la operación: denuncias recibidas, tiempos de lectura y pólizas por vencer.</p>
        </div>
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
              <div className="num">{data.formulariosNoLeidos}</div>
              <div className="lbl">Sin leer</div>
            </div>
            <div className="stat-tile">
              <div className="num">{data.formulariosLeidos}</div>
              <div className="lbl">Leídas</div>
            </div>
            <div className="stat-tile">
              <div className="num">{data.formulariosEnRevision}</div>
              <div className="lbl">A revisión</div>
            </div>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20 }}>
            <div className="card card-pad">
              <div className="section-label" style={{ marginTop: 0 }}>Denuncias por tipo de siniestro</div>
              {Object.keys(data.formulariosPorTipo || {}).length === 0 ? (
                <EmptyState icon={<Icon.BarChart width={26} height={26} />} title="Sin datos" subtitle="No hay denuncias en el rango seleccionado." />
              ) : (
                <table className="ledger-table">
                  <tbody>
                    {Object.entries(data.formulariosPorTipo).map(([tipo, cant]) => (
                      <tr className="no-hover" key={tipo}>
                        <td>
                          <span className="tag-chip">{TIPOS_FORMULARIO[tipo] || tipo}</span>
                        </td>
                        <td className="mono" style={{ textAlign: 'right' }}>{cant}</td>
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
              <div className="section-label" style={{ marginTop: 0 }}>Tiempo promedio de lectura por empleado</div>
              {(data.tiempoPromedioLecturaPorEmpleado || []).length === 0 ? (
                <EmptyState icon="⏱️" title="Sin datos" subtitle="Todavía no hay formularios leídos en el rango seleccionado." />
              ) : (
                <table className="ledger-table">
                  <thead>
                    <tr>
                      <th>Empleado</th>
                      <th>Leídos</th>
                      <th>Promedio</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.tiempoPromedioLecturaPorEmpleado.map((t) => (
                      <tr className="no-hover" key={t.empleadoId}>
                        <td>
                          <div className="row-client">
                            <span className="row-avatar">{initials(t.empleadoEmail)}</span>
                            {t.empleadoEmail}
                          </div>
                        </td>
                        <td className="mono">{t.cantidadLeidos}</td>
                        <td className="mono">{t.promedioMinutos} min</td>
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
