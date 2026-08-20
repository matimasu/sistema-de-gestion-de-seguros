import { useEffect, useState } from 'react';
import { listarPolizasPorCliente, listarArchivosPoliza } from '../../api/polizas';
import { apiErrorMessage, API_URL } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { Loading, EmptyState, Badge, Button } from '../../components/ui';
import { TIPOS_POLIZA } from '../../utils/constants';
import { formatDate } from '../../utils/format';

/** El cliente ve (y descarga) únicamente sus propias pólizas (sección 6 de la documentación). */
export default function MisPolizas() {
  const { user } = useAuth();
  const [polizas, setPolizas] = useState([]);
  const [archivosPorPoliza, setArchivosPorPoliza] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    setLoading(true);
    setError('');
    listarPolizasPorCliente(user.id)
      .then(async (data) => {
        setPolizas(data);
        const entries = await Promise.all(
          data.map((p) => listarArchivosPoliza(p.id).then((a) => [p.id, a]).catch(() => [p.id, []]))
        );
        setArchivosPorPoliza(Object.fromEntries(entries));
      })
      .catch((err) => setError(apiErrorMessage(err, 'No se pudieron cargar tus pólizas')))
      .finally(() => setLoading(false));
  }, [user.id]);

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Mis pólizas</h1>
          <p className="sub">Pólizas vigentes o vencidas a tu nombre. Podés descargar la documentación adjunta.</p>
        </div>
      </div>

      {loading && <Loading label="Cargando pólizas" />}
      {!loading && error && <div className="banner-error">{error}</div>}
      {!loading && !error && polizas.length === 0 && (
        <EmptyState icon="📄" title="Todavía no tenés pólizas cargadas" subtitle="Comunicate con la productora si esperabas ver una acá." />
      )}

      {!loading && !error && polizas.length > 0 && (
        <div style={{ display: 'grid', gap: 14 }}>
          {polizas.map((p) => (
            <div className="card card-pad" key={p.id}>
              <div className="page-head" style={{ marginBottom: 12 }}>
                <div>
                  <span className="auth-eyebrow">{TIPOS_POLIZA[p.tipoPoliza] || p.tipoPoliza}</span>
                  <h2 className="mono">{p.numeroPoliza}</h2>
                </div>
                <Badge tone={p.vigente ? 'teal' : 'brick'}>{p.vigente ? 'Vigente' : 'Vencida'}</Badge>
              </div>
              <dl className="deflist">
                <div className="item">
                  <dt>Vigencia</dt>
                  <dd>{formatDate(p.fechaInicio)} — {formatDate(p.fechaFin)}</dd>
                </div>
                {p.tipoPoliza === 'AUTOMOTORES' && (
                  <div className="item">
                    <dt>Patente</dt>
                    <dd className="mono">{p.patente || '—'}</dd>
                  </div>
                )}
              </dl>

              <div className="section-label">Documentación</div>
              {(archivosPorPoliza[p.id] || []).length === 0 && (
                <p className="sub" style={{ marginBottom: 8 }}>No hay archivos cargados para esta póliza todavía.</p>
              )}
              {(archivosPorPoliza[p.id] || []).map((a) => (
                <div className="file-row" key={a.id}>
                  <a href={`${API_URL}${a.url}`} target="_blank" rel="noreferrer">
                    {a.nombreOriginal}
                  </a>
                  <Button
                    tone="ghost"
                    size="sm"
                    onClick={() => window.open(`${API_URL}${a.url}`, '_blank')}
                  >
                    Descargar
                  </Button>
                </div>
              ))}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
