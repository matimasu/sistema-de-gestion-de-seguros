import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { misFormularios } from '../../api/formularios';
import { apiErrorMessage } from '../../api/client';
import { Loading, EmptyState, EstadoBadge, Button } from '../../components/ui';
import { ESTADOS_OPERATIVOS_CLIENTE, TIPOS_FORMULARIO } from '../../utils/constants';
import { formatDateTime } from '../../utils/format';

export default function MisDenuncias() {
  const navigate = useNavigate();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    setLoading(true);
    setError('');
    misFormularios()
      .then(setItems)
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar tu historial de denuncias')))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Mis denuncias</h1>
          <p className="sub">Historial de los siniestros que enviaste.</p>
        </div>
        <Button tone="primary" onClick={() => navigate('/panel-cliente/nueva-denuncia')}>
          + Enviar denuncia
        </Button>
      </div>

      {loading && <Loading label="Cargando denuncias" />}
      {!loading && error && <div className="banner-error">{error}</div>}
      {!loading && !error && items.length === 0 && (
        <EmptyState icon="📬" title="Todavía no enviaste ninguna denuncia" subtitle="Cuando envíes una, la vas a poder ver acá con su estado." />
      )}

      {!loading && !error && items.length > 0 && (
        <div className="card">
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
              {items.map((f) => (
                <tr key={f.id} onClick={() => navigate(`/panel-cliente/denuncias/${f.id}`)}>
                  <td style={{ fontWeight: 600 }}>{TIPOS_FORMULARIO[f.tipoFormulario] || f.tipoFormulario}</td>
                  <td>{[f.localidad, f.provincia].filter(Boolean).join(', ') || '—'}</td>
                  <td className="mono">{formatDateTime(f.fechaEnvio)}</td>
                  <td>
                    <EstadoBadge estado={f.estadoOperativo} config={ESTADOS_OPERATIVOS_CLIENTE} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
