import { useState } from 'react';
import { Modal, Button, Field } from '../../components/ui';
import { crearEmpleado } from '../../api/empleados';
import { apiErrorMessage } from '../../api/client';

const EMPTY = { email: '', password: '', telefono: '', legajo: '' };

export default function EmpleadoFormModal({ onClose, onCreated }) {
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
      const creado = await crearEmpleado(form);
      onCreated(creado);
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo crear el empleado'));
    } finally {
      setSaving(false);
    }
  }

  return (
    <Modal
      title="Nuevo empleado"
      onClose={onClose}
      width={480}
      footer={
        <>
          <Button tone="ghost" onClick={onClose} type="button">
            Cancelar
          </Button>
          <Button tone="primary" form="empleado-form" type="submit" disabled={saving}>
            {saving ? 'Guardando…' : 'Crear empleado'}
          </Button>
        </>
      }
    >
      <form id="empleado-form" onSubmit={handleSubmit}>
        {error && <div className="banner-error">{error}</div>}

        <div className="form-grid">
          <div className="span-2">
            <Field label="Email">
              <input type="email" required value={form.email} onChange={(e) => set('email', e.target.value)} />
            </Field>
          </div>
          <Field label="Contraseña inicial">
            <input type="password" required value={form.password} onChange={(e) => set('password', e.target.value)} />
          </Field>
          <Field label="Legajo">
            <input type="text" value={form.legajo} onChange={(e) => set('legajo', e.target.value)} />
          </Field>
          <div className="span-2">
            <Field label="Teléfono">
              <input type="text" value={form.telefono} onChange={(e) => set('telefono', e.target.value)} />
            </Field>
          </div>
        </div>
      </form>
    </Modal>
  );
}
