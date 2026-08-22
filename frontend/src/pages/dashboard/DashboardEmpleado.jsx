import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { dashboardEmpleado } from '../../api/dashboard';
import { apiErrorMessage } from '../../api/client';
import { Loading, Button, Icon } from '../../components/ui';

/** Landing de Empleado/Admin: indicadores de la bandeja y alertas de pólizas (sección 35 del informe). */
export default function DashboardEmpleado() {
  const navigate = useNavigate();
  const [datos, setDatos] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    setLoading(true);
    setError('');
    dashboardEmpleado()
      .then(setDatos)
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar el panel')))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Loading label="Cargando panel" />;

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Panel</h1>
          <p className="sub">Resumen de la bandeja de siniestros y de las pólizas próximas a vencer.</p>
        </div>
        <Button tone="primary" onClick={() => navigate('/bandeja')}>
          Ir a la bandeja
        </Button>
      </div>

      {error && <div className="banner-error">{error}</div>}

      {!error && datos && (
        <>
          <div className="stat-row">
            <div className="stat-tile">
              <div className="num">{datos.nuevos}</div>
              <div className="lbl">Denuncias nuevas</div>
            </div>
            <div className="stat-tile">
              <div className="num">{datos.enAnalisis}</div>
              <div className="lbl">En análisis</div>
            </div>
            <div className="stat-tile">
              <div className="num">{datos.documentacionSolicitada}</div>
              <div className="lbl">Esperando documentación</div>
            </div>
            <div className="stat-tile">
              <div className="num">{datos.sinLeer}</div>
              <div className="lbl">Sin leer</div>
            </div>
          </div>

          {(datos.sinLeer > 0 || datos.sinActualizar24h > 0) && (
            <div className="banner-info" style={{ marginBottom: 24 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <Icon.AlertTriangle width={16} height={16} />
                <strong>Atención</strong>
              </div>
              <ul style={{ margin: '8px 0 0', paddingLeft: 22 }}>
                {datos.sinLeer > 0 && <li>{datos.sinLeer} denuncia{datos.sinLeer === 1 ? '' : 's'} sin leer.</li>}
                {datos.sinActualizar24h > 0 && (
                  <li>{datos.sinActualizar24h} siniestro{datos.sinActualizar24h === 1 ? '' : 's'} abierto{datos.sinActualizar24h === 1 ? '' : 's'} sin cambios en más de 24hs.</li>
                )}
              </ul>
            </div>
          )}

          {(datos.polizasVencen30 > 0) && (
            <div className={datos.polizasVencen7 > 0 ? 'banner-error' : 'banner-info'}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 8 }}>
                <Icon.AlertTriangle width={16} height={16} />
                <strong>Pólizas por vencer</strong>
              </div>
              <ul style={{ margin: 0, paddingLeft: 22 }}>
                <li>{datos.polizasVencen30} vencen dentro de los próximos 30 días.</li>
                {datos.polizasVencen7 > 0 && <li>{datos.polizasVencen7} vencen dentro de los próximos 7 días.</li>}
              </ul>
              <div style={{ marginTop: 10 }}>
                <Button tone="ghost" size="sm" onClick={() => navigate('/polizas')}>
                  Ver pólizas
                </Button>
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
}
