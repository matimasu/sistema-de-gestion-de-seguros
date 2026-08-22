import { useEffect, useRef, useState } from 'react';
import { Modal, Button, Field } from '../../components/ui';
import { crearPoliza, subirArchivoPoliza } from '../../api/polizas';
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
  const fileInputRef = useRef(null);

  const [form, setForm] = useState({
    ...EMPTY,
    clienteId: clienteFijo?.id ? String(clienteFijo.id) : '',
  });
  const [clientes, setClientes] = useState([]);
  const [archivos, setArchivos] = useState([]);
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

  function construirPayload(f) {
    const payload = {
      ...f,
      clienteId: Number(f.clienteId),
      fechaInicio: f.fechaInicio || null,
    };
    if (f.tipoPoliza !== 'AUTOMOTORES') {
      delete payload.patente;
      delete payload.titularNombre;
      delete payload.titularDni;
    }
    return payload;
  }

  function agregarArchivos(e) {
    const nuevos = Array.from(e.target.files || []);
    setArchivos((prev) => [...prev, ...nuevos]);
    if (fileInputRef.current) fileInputRef.current.value = '';
  }

  function quitarArchivo(index) {
    setArchivos((prev) => prev.filter((_, i) => i !== index));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const creada = await crearPoliza(construirPayload(form));
      for (const archivo of archivos) {
        await subirArchivoPoliza(creada.id, archivo);
      }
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
      {error && <div className="banner-error" style={{ marginBottom: 14 }}>{error}</div>}

      <form id="poliza-form" onSubmit={handleSubmit}>
        <div className="form-grid">
          <div className="span-2">
            <Field label="Cliente">
              {clienteFijo ? (
                <input type="text" disabled value={nombreCliente(clienteFijo) || clienteFijo.email} />
              ) : (
                <select required value={form.clienteId} onChange={(e) => set('clienteId', e.target.value)}>
                  <option value="">Seleccioná un cliente…</option>
                  {clientes.map((c) => (
                    <option key={c.id} value={c.id}>
                      {nombreCliente(c) || c.email}
                    </option>
                  ))}
                </select>
              )}
            </Field>
          </div>
        </div>

        <div className="form-grid" style={{ marginTop: 0 }}>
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

        <div style={{ marginTop: 16 }}>
          <input
            ref={fileInputRef}
            type="file"
            multiple
            accept=".pdf,.jpg,.jpeg,.png"
            onChange={agregarArchivos}
            style={{ display: 'none' }}
          />
          <Button tone="ghost" size="sm" type="button" onClick={() => fileInputRef.current?.click()}>
            + Adjuntar archivos (opcional)
          </Button>
          <p className="sub" style={{ marginTop: 8 }}>
            PDF, JPG o PNG. Podés adjuntar la póliza y otra documentación ahora, o hacerlo después desde el detalle.
          </p>
          {archivos.length > 0 && (
            <div style={{ marginTop: 10 }}>
              {archivos.map((a, i) => (
                <div className="file-row" key={`${a.name}-${i}`}>
                  <span>{a.name}</span>
                  <Button tone="ghost" size="sm" type="button" onClick={() => quitarArchivo(i)}>
                    Quitar
                  </Button>
                </div>
              ))}
            </div>
          )}
        </div>
      </form>
    </Modal>
  );
}
