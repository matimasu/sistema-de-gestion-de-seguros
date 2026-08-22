import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { misFormularios } from '../../api/formularios';
import { listarPolizasPorCliente } from '../../api/polizas';
import { apiErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { Loading, EmptyState, EstadoBadge, Button, Icon } from '../../components/ui';
import { ESTADOS_OPERATIVOS_CLIENTE, TIPOS_FORMULARIO } from '../../utils/constants';
import { alertaVigencia } from '../../utils/polizas';
import { formatDate, formatDateTime } from '../../utils/format';

const ESTADOS_ABIERTOS = ['NUEVO', 'EN_ANALISIS', 'DOCUMENTACION_SOLICITADA', 'ENVIADO_A_COMPANIA'];

/** Landing del panel del cliente: resumen de pólizas, denuncias en curso y alertas de vencimiento. */
export default function Dashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [polizas, setPolizas] = useState([]);
  const [denuncias, setDenuncias] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    setLoading(true);
    setError('');
    Promise.all([listarPolizasPorCliente(user.id), misFormularios()])
      .then(([p, f]) => {
        setPolizas(p);
        setDenuncias(f);
      })
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar el panel')))
      .finally(() => setLoading(false));
  }, [user.id]);

  const polizasVigentes = useMemo(() => polizas.filter((p) => p.vigente), [polizas]);
  const denunciasAbiertas = useMemo(
    () => denuncias.filter((f) => ESTADOS_ABIERTOS.includes(f.estadoOperativo)),
    [denuncias]
  );
  const alertas = useMemo(
    () => polizas.map((p) => ({ poliza: p, alerta: alertaVigencia(p) })).filter((x) => x.alerta),
    [polizas]
  );
  const ultimasDenuncias = useMemo(
    () =>
      [...denuncias]
        .sort((a, b) => new Date(b.fechaEnvio) - new Date(a.fechaEnvio))
        .slice(0, 5),
    [denuncias]
  );

  if (loading) return <Loading label="Cargando panel" />;

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Hola, {user?.nombreCompleto?.split(' ')[0] || 'bienvenido'}</h1>
          <p className="sub">Este es el resumen de tus pólizas y denuncias.</p>
        </div>
        <Button tone="primary" onClick={() => navigate('/panel-cliente/nueva-denuncia')}>
          + Enviar denuncia
        </Button>
      </div>

      {error && <div className="banner-error">{error}</div>}

      {!error && (
        <>
          <div className="stat-row">
            <div className="stat-tile">
              <div className="num">{polizasVigentes.length}</div>
              <div className="lbl">Pólizas vigentes</div>
            </div>
            <div className="stat-tile">
              <div className="num">{denunciasAbiertas.length}</div>
              <div className="lbl">Denuncias en curso</div>
            </div>
            <div className="stat-tile">
              <div className="num">{alertas.length}</div>
              <div className="lbl">Alertas de pólizas</div>
            </div>
          </div>

          {alertas.length > 0 && (
            <div className={alertas.some((a) => a.alerta.tone === 'brick') ? 'banner-error' : 'banner-info'} style={{ marginBottom: 24 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: alertas.length > 1 ? 8 : 0 }}>
                <Icon.AlertTriangle width={16} height={16} />
                <strong>{alertas.length === 1 ? 'Una póliza necesita tu atención' : `${alertas.length} pólizas necesitan tu atención`}</strong>
              </div>
              <ul style={{ margin: 0, paddingLeft: 22 }}>
                {alertas.map(({ poliza, alerta }) => (
                  <li key={poliza.id}>
                    <span className="mono">{poliza.numeroPoliza}</span> — {alerta.mensaje} ({formatDate(poliza.fechaFin)})
                  </li>
                ))}
              </ul>
              <div style={{ marginTop: 10 }}>
                <Button tone="ghost" size="sm" onClick={() => navigate('/panel-cliente/polizas')}>
                  Ver mis pólizas
                </Button>
              </div>
            </div>
          )}

          <div className="card">
            <div className="filters-bar" style={{ justifyContent: 'space-between' }}>
              <h2 style={{ fontSize: 15 }}>Últimas denuncias</h2>
              <Button tone="ghost" size="sm" onClick={() => navigate('/panel-cliente/denuncias')}>
                Ver todas
              </Button>
            </div>
            {ultimasDenuncias.length === 0 ? (
              <EmptyState icon="📬" title="Todavía no enviaste ninguna denuncia" />
            ) : (
              <table className="ledger-table">
                <thead>
                  <tr>
                    <th>Tipo</th>
                    <th>Enviada</th>
                    <th>Estado</th>
                  </tr>
                </thead>
                <tbody>
                  {ultimasDenuncias.map((f) => (
                    <tr key={f.id} onClick={() => navigate(`/panel-cliente/denuncias/${f.id}`)}>
                      <td style={{ fontWeight: 600 }}>{TIPOS_FORMULARIO[f.tipoFormulario] || f.tipoFormulario}</td>
                      <td className="mono">{formatDateTime(f.fechaEnvio)}</td>
                      <td>
                        <EstadoBadge estado={f.estadoOperativo} config={ESTADOS_OPERATIVOS_CLIENTE} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </>
      )}
    </div>
  );
}
