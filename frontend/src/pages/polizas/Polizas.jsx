import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { listarPolizas, recalcularVigencias } from '../../api/polizas';
import { apiErrorMessage } from '../../api/client';
import { Loading, EmptyState, Badge, Button } from '../../components/ui';
import { TIPOS_POLIZA } from '../../utils/constants';
import { formatDate } from '../../utils/format';
import { useAuth } from '../../context/AuthContext';
import PolizaFormModal from './PolizaFormModal';

export default function Polizas() {
  const navigate = useNavigate();
  const { user } = useAuth();
  const [polizas, setPolizas] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busqueda, setBusqueda] = useState('');
  const [tipo, setTipo] = useState('');
  const [soloVigentes, setSoloVigentes] = useState(false);
  const [showModal, setShowModal] = useState(false);
  const [recalculando, setRecalculando] = useState(false);

  function cargar() {
    setLoading(true);
    setError('');
    listarPolizas()
      .then(setPolizas)
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar el listado de pólizas')))
      .finally(() => setLoading(false));
  }

  useEffect(cargar, []);

  const filtradas = useMemo(() => {
    return polizas.filter((p) => {
      if (tipo && p.tipoPoliza !== tipo) return false;
      if (soloVigentes && !p.vigente) return false;
      if (busqueda) {
        const haystack = `${p.numeroPoliza} ${p.clienteNombre} ${p.patente || ''}`.toLowerCase();
        if (!haystack.includes(busqueda.toLowerCase())) return false;
      }
      return true;
    });
  }, [polizas, busqueda, tipo, soloVigentes]);

  async function handleRecalcular() {
    setRecalculando(true);
    try {
      await recalcularVigencias();
      cargar();
    } catch (err) {
      setError(apiErrorMessage(err));
    } finally {
      setRecalculando(false);
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Pólizas</h1>
          <p className="sub">Pólizas cargadas para todos los clientes.</p>
        </div>
        <div style={{ display: 'flex', gap: 8 }}>
          {user?.rol === 'ADMINISTRADOR' && (
            <Button tone="ghost" onClick={handleRecalcular} disabled={recalculando}>
              {recalculando ? 'Recalculando…' : 'Recalcular vigencias'}
            </Button>
          )}
          <Button tone="primary" onClick={() => setShowModal(true)}>
            + Nueva póliza
          </Button>
        </div>
      </div>

      <div className="card">
        <div className="filters-bar">
          <div className="field">
            <label>Buscar</label>
            <input
              type="text"
              placeholder="N° póliza, cliente o patente…"
              value={busqueda}
              onChange={(e) => setBusqueda(e.target.value)}
            />
          </div>
          <div className="field">
            <label>Tipo</label>
            <select value={tipo} onChange={(e) => setTipo(e.target.value)}>
              <option value="">Todos</option>
              {Object.entries(TIPOS_POLIZA).map(([key, label]) => (
                <option key={key} value={key}>
                  {label}
                </option>
              ))}
            </select>
          </div>
          <div className="checkbox-row" style={{ paddingBottom: 8 }}>
            <input
              type="checkbox"
              id="solo-vigentes"
              checked={soloVigentes}
              onChange={(e) => setSoloVigentes(e.target.checked)}
            />
            <label htmlFor="solo-vigentes">Solo vigentes</label>
          </div>
        </div>

        {loading && <Loading label="Cargando pólizas" />}
        {!loading && error && <div className="banner-error" style={{ margin: 18 }}>{error}</div>}
        {!loading && !error && filtradas.length === 0 && (
          <EmptyState icon="📄" title="Sin resultados" subtitle="No hay pólizas que coincidan con la búsqueda." />
        )}

        {!loading && !error && filtradas.length > 0 && (
          <table className="ledger-table">
            <thead>
              <tr>
                <th>N° póliza</th>
                <th>Cliente</th>
                <th>Tipo</th>
                <th>Vigencia</th>
                <th>Estado</th>
              </tr>
            </thead>
            <tbody>
              {filtradas.map((p) => (
                <tr key={p.id} onClick={() => navigate(`/polizas/${p.id}`)}>
                  <td className="mono" style={{ fontWeight: 600 }}>{p.numeroPoliza}</td>
                  <td>{p.clienteNombre}</td>
                  <td>{TIPOS_POLIZA[p.tipoPoliza]}</td>
                  <td>
                    {formatDate(p.fechaInicio)} — {formatDate(p.fechaFin)}
                  </td>
                  <td>
                    <Badge tone={p.vigente ? 'teal' : 'brick'}>{p.vigente ? 'Vigente' : 'Vencida'}</Badge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {showModal && (
        <PolizaFormModal
          onClose={() => setShowModal(false)}
          onCreated={(nueva) => {
            setShowModal(false);
            setPolizas((prev) => [...prev, nueva]);
            navigate(`/polizas/${nueva.id}`);
          }}
        />
      )}
    </div>
  );
}
