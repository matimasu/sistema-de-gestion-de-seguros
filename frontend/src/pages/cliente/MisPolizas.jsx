import { useEffect, useState } from 'react';
import { listarPolizasPorCliente } from '../../api/polizas';
import { abrirArchivo } from '../../api/archivos';
import { apiErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { Loading, EmptyState, Badge, Button } from '../../components/ui';
import ArchivoPreviewModal from '../../components/ArchivoPreviewModal';
import { TIPOS_POLIZA } from '../../utils/constants';
import { alertaVigencia } from '../../utils/polizas';
import { formatDate } from '../../utils/format';

/**
 * El cliente ve (y descarga) únicamente sus propias pólizas (sección 6 de la documentación).
 * `GET /api/polizas/cliente/{id}` ya trae los archivos de cada póliza embebidos (sección 13 del
 * informe): antes se pedía un request de archivos extra por cada póliza.
 */
export default function MisPolizas() {
  const { user } = useAuth();
  const [polizas, setPolizas] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [previewArchivo, setPreviewArchivo] = useState(null);

  useEffect(() => {
    setLoading(true);
    setError('');
    listarPolizasPorCliente(user.id)
      .then(setPolizas)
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
          {polizas.map((p) => {
            const alerta = alertaVigencia(p);
            return (
            <div className="card card-pad" key={p.id}>
              <div className="page-head" style={{ marginBottom: 12 }}>
                <div>
                  <span className="auth-eyebrow">{TIPOS_POLIZA[p.tipoPoliza] || p.tipoPoliza}</span>
                  <h2 className="mono">{p.numeroPoliza}</h2>
                </div>
                <div style={{ display: 'flex', gap: 8 }}>
                  {alerta && <Badge tone={alerta.tone}>{alerta.mensaje}</Badge>}
                  <Badge tone={p.vigente ? 'teal' : 'brick'}>{p.vigente ? 'Vigente' : 'Vencida'}</Badge>
                </div>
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
              {(p.archivos || []).length === 0 && (
                <p className="sub" style={{ marginBottom: 8 }}>No hay archivos cargados para esta póliza todavía.</p>
              )}
              {(p.archivos || []).map((a) => (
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
                  <Button
                    tone="ghost"
                    size="sm"
                    onClick={() => abrirArchivo(a.id, { nombreOriginal: a.nombreOriginal, forzarDescarga: true })}
                  >
                    Descargar
                  </Button>
                </div>
              ))}
            </div>
            );
          })}
        </div>
      )}

      {previewArchivo && <ArchivoPreviewModal archivo={previewArchivo} onClose={() => setPreviewArchivo(null)} />}
    </div>
  );
}
