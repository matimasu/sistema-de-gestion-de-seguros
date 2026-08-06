import { useEffect, useState } from 'react';
import { Modal, Button, Field } from '../../components/ui';
import { crearPoliza } from '../../api/polizas';
import { listarClientes } from '../../api/clientes';
import { apiErrorMessage } from '../../api/client';
import { TIPOS_POLIZA } from '../../utils/constants';

const EMPTY = {
  clienteId: '',
  numeroPoliza: '',
  tipoPoliza: 'AUTOMOTORES',
  fechaInicio: '',
  fechaFin: '',
  patente: '',
  titularNombre: '',
  titularDni: '',
};

/** Si se pasa `clienteFijo`, se crea la póliza para ese cliente sin mostrar el selector. */
export default function PolizaFormModal({ onClose, onCreated, clienteFijo }) {
  const [form, setForm] = useState({
    ...EMPTY,
    clienteId: clienteFijo?.id ? String(clienteFijo.id) : '',
  });
  const [clientes, setClientes] = useState([]);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!clienteFijo) {
      listarClientes()
        .then(setClientes)
        .catch(() => setClientes([]));
    }
  }, [clienteFijo]);

  function set(field, value) {
    setForm((prev) => ({ ...prev, [field]: value }));
  }

  function nombreCliente(c) {
    return c.tipoCliente === 'EMPRESA' ? c.razonSocial : `${c.nombre || ''} ${c.apellido || ''}`.trim();
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const payload = {
        ...form,
        clienteId: Number(form.clienteId),
        fechaInicio: form.fechaInicio || null,
      };
      if (form.tipoPoliza !== 'AUTOMOTORES') {
        delete payload.patente;
        delete payload.titularNombre;
        delete payload.titularDni;
      }
      const creada = await crearPoliza(payload);
      onCreated(creada);
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo crear la póliza'));
    } finally {
      setSaving(false);
    }
  }

  return (
    <Modal
      title="Nueva póliza"
      onClose={onClose}
      width={560}
      footer={
        <>
          <Button tone="ghost" onClick={onClose} type="button">
            Cancelar
          </Button>
          <Button tone="primary" form="poliza-form" type="submit" disabled={saving}>
            {saving ? 'Guardando…' : 'Crear póliza'}
          </Button>
        </>
      }
    >
      <form id="poliza-form" onSubmit={handleSubmit}>
        {error && <div className="banner-error">{error}</div>}

        <div className="form-grid">
          {clienteFijo ? (
            <div className="span-2">
              <Field label="Cliente">
                <input type="text" disabled value={nombreCliente(clienteFijo) || clienteFijo.email} />
              </Field>
            </div>
          ) : (
            <div className="span-2">
              <Field label="Cliente">
                <select required value={form.clienteId} onChange={(e) => set('clienteId', e.target.value)}>
                  <option value="">Seleccioná un cliente…</option>
                  {clientes.map((c) => (
                    <option key={c.id} value={c.id}>
                      {nombreCliente(c) || c.email}
                    </option>
                  ))}
                </select>
              </Field>
            </div>
          )}

          <Field label="N° de póliza">
            <input
              type="text"
              required
              value={form.numeroPoliza}
              onChange={(e) => set('numeroPoliza', e.target.value)}
            />
          </Field>

          <Field label="Tipo de póliza">
            <select value={form.tipoPoliza} onChange={(e) => set('tipoPoliza', e.target.value)}>
              {Object.entries(TIPOS_POLIZA).map(([key, label]) => (
                <option key={key} value={key}>
                  {label}
                </option>
              ))}
            </select>
          </Field>

          <Field label="Fecha de inicio">
            <input type="date" value={form.fechaInicio} onChange={(e) => set('fechaInicio', e.target.value)} />
          </Field>
          <Field label="Fecha de fin">
            <input
              type="date"
              required
              value={form.fechaFin}
              onChange={(e) => set('fechaFin', e.target.value)}
            />
          </Field>

          {form.tipoPoliza === 'AUTOMOTORES' && (
            <>
              <Field label="Patente" hint="Se usa para autocompletar el formulario de siniestro">
                <input type="text" value={form.patente} onChange={(e) => set('patente', e.target.value)} />
              </Field>
              <Field label="Nombre del titular">
                <input
                  type="text"
                  value={form.titularNombre}
                  onChange={(e) => set('titularNombre', e.target.value)}
                />
              </Field>
              <Field label="DNI del titular">
                <input type="text" value={form.titularDni} onChange={(e) => set('titularDni', e.target.value)} />
              </Field>
            </>
          )}
        </div>
      </form>
    </Modal>
  );
}
