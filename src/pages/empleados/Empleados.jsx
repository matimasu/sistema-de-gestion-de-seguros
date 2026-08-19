import { useEffect, useState } from 'react';
import { listarEmpleados, desactivarEmpleado } from '../../api/empleados';
import { apiErrorMessage } from '../../api/client';
import { Loading, EmptyState, Badge, Button, Icon } from '../../components/ui';
import { formatDateTime, initials } from '../../utils/format';
import EmpleadoFormModal from './EmpleadoFormModal';

export default function Empleados() {
  const [empleados, setEmpleados] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [busy, setBusy] = useState(null);

  function cargar() {
    setLoading(true);
    setError('');
    listarEmpleados()
      .then(setEmpleados)
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo cargar el listado de empleados')))
      .finally(() => setLoading(false));
  }

  useEffect(cargar, []);

  async function handleDesactivar(id) {
    setBusy(id);
    try {
      await desactivarEmpleado(id);
      setEmpleados((prev) => prev.map((e) => (e.id === id ? { ...e, activo: false } : e)));
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo desactivar el empleado'));
    } finally {
      setBusy(null);
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Empleados</h1>
          <p className="sub">Alta y baja de usuarios Empleado. Solo el Administrador puede gestionarlos.</p>
        </div>
        <Button tone="primary" onClick={() => setShowModal(true)}>
          + Nuevo empleado
        </Button>
      </div>

      <div className="card">
        {loading && <Loading label="Cargando empleados" />}
        {!loading && error && <div className="banner-error" style={{ margin: 18 }}>{error}</div>}
        {!loading && !error && empleados.length === 0 && (
          <EmptyState icon={<Icon.Users width={26} height={26} />} title="Todavía no hay empleados cargados" />
        )}

        {!loading && !error && empleados.length > 0 && (
          <table className="ledger-table">
            <thead>
              <tr>
                <th>Email</th>
                <th>Legajo</th>
                <th>Teléfono</th>
                <th>Alta</th>
                <th>Estado</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {empleados.map((emp) => (
                <tr key={emp.id} className="no-hover">
                  <td>
                    <div className="row-client">
                      <span className="row-avatar">{initials(emp.email)}</span>
                      <span style={{ fontWeight: 600 }}>{emp.email}</span>
                    </div>
                  </td>
                  <td className="mono">{emp.legajo || '—'}</td>
                  <td>{emp.telefono || '—'}</td>
                  <td className="mono">{formatDateTime(emp.fechaAlta)}</td>
                  <td>
                    <Badge tone={emp.activo ? 'teal' : 'neutral'}>{emp.activo ? 'Activo' : 'Inactivo'}</Badge>
                  </td>
                  <td>
                    {emp.activo && (
                      <Button
                        tone="danger"
                        size="sm"
                        disabled={busy === emp.id}
                        onClick={() => handleDesactivar(emp.id)}
                      >
                        {busy === emp.id ? 'Desactivando…' : 'Desactivar'}
                      </Button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {showModal && (
        <EmpleadoFormModal
          onClose={() => setShowModal(false)}
          onCreated={(nuevo) => {
            setShowModal(false);
            setEmpleados((prev) => [...prev, nuevo]);
          }}
        />
      )}
    </div>
  );
}
