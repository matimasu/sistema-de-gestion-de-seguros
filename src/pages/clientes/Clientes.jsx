import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { listarClientes } from '../../api/clientes';
import { apiErrorMessage } from '../../api/client';
import { Loading, EmptyState, Badge, Button, Icon } from '../../components/ui';
import { TIPOS_CLIENTE } from '../../utils/constants';
import { initials } from '../../utils/format';
import ClienteFormModal from './ClienteFormModal';

export default function Clientes() {
  const navigate = useNavigate();
  const [clientes, setClientes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busqueda, setBusqueda] = useState('');
  const [tipo, setTipo] = useState('');
  const [orden, setOrden] = useState('nombre');
  const [showModal, setShowModal] = useState(false);

  function cargar() {
    setLoading(true);
    setError('');
    listarClientes()
      .then(setClientes)
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar el listado de clientes')))
      .finally(() => setLoading(false));
  }

  useEffect(cargar, []);

  function nombreCliente(c) {
    return c.tipoCliente === 'EMPRESA' ? c.razonSocial : `${c.nombre || ''} ${c.apellido || ''}`.trim();
  }

  const filtrados = useMemo(() => {
    let list = clientes.filter((c) => {
      if (tipo && c.tipoCliente !== tipo) return false;
      if (busqueda) {
        const haystack = `${nombreCliente(c)} ${c.email} ${c.dni || ''} ${c.cuit || ''}`.toLowerCase();
        if (!haystack.includes(busqueda.toLowerCase())) return false;
      }
      return true;
    });
    list = [...list].sort((a, b) => {
      if (orden === 'nombre') return nombreCliente(a).localeCompare(nombreCliente(b));
      if (orden === 'fecha') return new Date(b.fechaAlta) - new Date(a.fechaAlta);
      return 0;
    });
    return list;
  }, [clientes, busqueda, tipo, orden]);

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Clientes</h1>
          <p className="sub">Personas y empresas aseguradas. El alta de usuario la hace un Empleado o Admin.</p>
        </div>
        <Button tone="primary" onClick={() => setShowModal(true)}>
          + Nuevo cliente
        </Button>
      </div>

      <div className="card">
        <div className="filters-bar" data-tone="ink">
          <div className="field field-search">
            <label>Buscar</label>
            <div className="input-icon">
              <Icon.Search />
              <input
                type="text"
                placeholder="Nombre, email, DNI o CUIT…"
                value={busqueda}
                onChange={(e) => setBusqueda(e.target.value)}
              />
            </div>
          </div>
          <div className="field">
            <label>Tipo</label>
            <select value={tipo} onChange={(e) => setTipo(e.target.value)}>
              <option value="">Todos</option>
              <option value="PERSONA">Persona</option>
              <option value="EMPRESA">Empresa</option>
            </select>
          </div>
          <div className="field">
            <label>Ordenar por</label>
            <select value={orden} onChange={(e) => setOrden(e.target.value)}>
              <option value="nombre">Nombre</option>
              <option value="fecha">Alta más reciente</option>
            </select>
          </div>
        </div>

        {loading && <Loading label="Cargando clientes" />}
        {!loading && error && <div className="banner-error" style={{ margin: 18 }}>{error}</div>}
        {!loading && !error && filtrados.length === 0 && (
          <EmptyState icon={<Icon.Folder width={26} height={26} />} title="Sin resultados" subtitle="No hay clientes que coincidan con la búsqueda." />
        )}

        {!loading && !error && filtrados.length > 0 && (
          <table className="ledger-table">
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Tipo</th>
                <th>Email</th>
                <th>Documento</th>
                <th>Estado</th>
              </tr>
            </thead>
            <tbody>
              {filtrados.map((c) => (
                <tr key={c.id} onClick={() => navigate(`/clientes/${c.id}`)}>
                  <td>
                    <div className="row-client">
                      <span className="row-avatar">{initials(nombreCliente(c))}</span>
                      <span style={{ fontWeight: 600 }}>
                        {nombreCliente(c)}
                        {c.esColegio && (
                          <Badge tone="amber" style={{ marginLeft: 8 }}>
                            Colegio
                          </Badge>
                        )}
                      </span>
                    </div>
                  </td>
                  <td>
                    <span className="tag-chip">{TIPOS_CLIENTE[c.tipoCliente]}</span>
                  </td>
                  <td>{c.email}</td>
                  <td className="mono">{c.dni || c.cuit || '—'}</td>
                  <td>
                    <Badge tone={c.activo ? 'teal' : 'neutral'}>{c.activo ? 'Activo' : 'Inactivo'}</Badge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {showModal && (
        <ClienteFormModal
          onClose={() => setShowModal(false)}
          onCreated={(nuevo) => {
            setShowModal(false);
            setClientes((prev) => [...prev, nuevo]);
            navigate(`/clientes/${nuevo.id}`);
          }}
        />
      )}
    </div>
  );
}
