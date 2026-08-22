import { useState } from 'react';
import { Modal, Button, Field } from '../../components/ui';
import { crearCliente } from '../../api/clientes';
import { apiErrorMessage } from '../../api/client';

const EMPTY = {
  tipoCliente: 'PERSONA',
  email: '',
  password: '',
  telefono: '',
  dni: '',
  nombre: '',
  apellido: '',
  fechaNacimiento: '',
  razonSocial: '',
  cuit: '',
  esColegio: false,
};

export default function ClienteFormModal({ onClose, onCreated }) {
  const [form, setForm] = useState(EMPTY);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  function set(field, value) {
    setForm((prev) => ({ ...prev, [field]: value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const payload = { ...form };
      if (payload.tipoCliente === 'PERSONA') {
        delete payload.razonSocial;
        delete payload.cuit;
        delete payload.esColegio;
      } else {
        delete payload.dni;
        delete payload.nombre;
        delete payload.apellido;
        delete payload.fechaNacimiento;
      }
      const creado = await crearCliente(payload);
      onCreated(creado);
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo crear el cliente'));
    } finally {
      setSaving(false);
    }
  }

  const esPersona = form.tipoCliente === 'PERSONA';

  return (
    <Modal
      title="Nuevo cliente"
      onClose={onClose}
      width={560}
      footer={
        <>
          <Button tone="ghost" onClick={onClose} type="button">
            Cancelar
          </Button>
          <Button tone="primary" form="cliente-form" type="submit" disabled={saving}>
            {saving ? 'Guardando…' : 'Crear cliente'}
          </Button>
        </>
      }
    >
      <form id="cliente-form" onSubmit={handleSubmit}>
        {error && <div className="banner-error">{error}</div>}

        <div className="form-grid">
          <div className="span-2">
            <Field label="Tipo de cliente">
              <select value={form.tipoCliente} onChange={(e) => set('tipoCliente', e.target.value)}>
                <option value="PERSONA">Persona</option>
                <option value="EMPRESA">Empresa</option>
              </select>
            </Field>
          </div>

          <Field label="Email">
            <input
              type="email"
              required
              value={form.email}
              onChange={(e) => set('email', e.target.value)}
            />
          </Field>
          <Field label="Contraseña inicial">
            <input
              type="password"
              required
              value={form.password}
              onChange={(e) => set('password', e.target.value)}
            />
          </Field>
          <Field label="Teléfono">
            <input type="text" value={form.telefono} onChange={(e) => set('telefono', e.target.value)} />
          </Field>

          {esPersona ? (
            <>
              <Field label="DNI">
                <input type="text" value={form.dni} onChange={(e) => set('dni', e.target.value)} />
              </Field>
              <Field label="Nombre">
                <input type="text" value={form.nombre} onChange={(e) => set('nombre', e.target.value)} />
              </Field>
              <Field label="Apellido">
                <input type="text" value={form.apellido} onChange={(e) => set('apellido', e.target.value)} />
              </Field>
              <Field label="Fecha de nacimiento">
                <input
                  type="date"
                  value={form.fechaNacimiento}
                  onChange={(e) => set('fechaNacimiento', e.target.value)}
                />
              </Field>
            </>
          ) : (
            <>
              <Field label="Razón social">
                <input
                  type="text"
                  value={form.razonSocial}
                  onChange={(e) => set('razonSocial', e.target.value)}
                />
              </Field>
              <Field label="CUIT">
                <input type="text" value={form.cuit} onChange={(e) => set('cuit', e.target.value)} />
              </Field>
              <div className="span-2 checkbox-row">
                <input
                  type="checkbox"
                  id="es-colegio"
                  checked={form.esColegio}
                  onChange={(e) => set('esColegio', e.target.checked)}
                />
                <label htmlFor="es-colegio">
                  Es colegio (habilita el formulario de &quot;Aviso de salida didáctica&quot; si además tiene
                  una póliza de Responsabilidad Civil vigente)
                </label>
              </div>
            </>
          )}
        </div>
      </form>
    </Modal>
  );
}
