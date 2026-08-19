import { useEffect, useRef, useState } from 'react';
import { Modal, Button, Field } from '../../components/ui';
import { actualizarPoliza, crearPoliza, subirArchivoPoliza } from '../../api/polizas';
import { validarArchivo } from '../../api/archivos';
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

function hoyISO() {
  return new Date().toISOString().slice(0, 10);
}

/** Intenta leer los campos de póliza (mismos nombres que PolizaRequest) desde el JSON que extrajo el sistema. */
function camposDesdeExtraccion(datosExtraidosJson) {
  try {
    const parsed = JSON.parse(datosExtraidosJson || 'null');
    return parsed && typeof parsed === 'object' ? parsed : {};
  } catch {
    return {};
  }
}

/** Si se pasa `clienteFijo`, se crea la póliza para ese cliente sin mostrar el selector. */
export default function PolizaFormModal({ onClose, onCreated, clienteFijo }) {
  const fileInputRef = useRef(null);

  const [modo, setModo] = useState('manual'); // 'manual' | 'pdf'
  const [form, setForm] = useState({
    ...EMPTY,
    clienteId: clienteFijo?.id ? String(clienteFijo.id) : '',
  });
  const [clientes, setClientes] = useState([]);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  // Modo PDF: se crea primero un borrador (datos provisorios), se le sube el archivo para que
  // el sistema lo analice, y recién ahí se muestra el formulario pre-completado para revisar.
  const [archivoPdf, setArchivoPdf] = useState(null);
  const [analizando, setAnalizando] = useState(false);
  const [borrador, setBorrador] = useState(null);
  const [archivoSubido, setArchivoSubido] = useState(null);
  const revisando = !!archivoSubido;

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

  async function handleSubmitManual(e) {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const creada = await crearPoliza(construirPayload(form));
      onCreated(creada);
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo crear la póliza'));
    } finally {
      setSaving(false);
    }
  }

  async function handleAnalizarPdf() {
    if (!archivoPdf || !form.clienteId) return;
    setAnalizando(true);
    setError('');
    try {
      let draft = borrador;
      if (!draft) {
        draft = await crearPoliza({
          clienteId: Number(form.clienteId),
          tipoPoliza: form.tipoPoliza,
          numeroPoliza: `PENDIENTE-${Date.now()}`,
          fechaFin: hoyISO(),
          fechaInicio: null,
        });
        setBorrador(draft);
      }
      const archivo = await subirArchivoPoliza(draft.id, archivoPdf);
      setArchivoSubido(archivo);

      const extraidos = camposDesdeExtraccion(archivo.datosExtraidosJson);
      setForm((prev) => ({
        ...prev,
        numeroPoliza: extraidos.numeroPoliza ?? '',
        tipoPoliza: extraidos.tipoPoliza ?? prev.tipoPoliza,
        fechaInicio: extraidos.fechaInicio ?? '',
        fechaFin: extraidos.fechaFin ?? '',
        patente: extraidos.patente ?? '',
        titularNombre: extraidos.titularNombre ?? '',
        titularDni: extraidos.titularDni ?? '',
      }));
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo analizar el PDF'));
    } finally {
      setAnalizando(false);
    }
  }

  async function handleConfirmarPdf(e) {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const payload = construirPayload(form);
      const actualizada = await actualizarPoliza(borrador.id, payload);
      try {
        await validarArchivo(archivoSubido.id, true, JSON.stringify(payload));
      } catch {
        // La póliza ya quedó guardada; si esto falla se puede validar el archivo después desde el detalle.
      }
      onCreated(actualizada);
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo confirmar la póliza'));
    } finally {
      setSaving(false);
    }
  }

  const mostrarCamposPoliza = modo === 'manual' || revisando;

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
          {mostrarCamposPoliza && (
            <Button tone="primary" form="poliza-form" type="submit" disabled={saving}>
              {saving ? 'Guardando…' : modo === 'pdf' ? 'Confirmar y crear póliza' : 'Crear póliza'}
            </Button>
          )}
        </>
      }
    >
      <div style={{ display: 'flex', gap: 8, marginBottom: 18 }}>
        <button
          type="button"
          className={`btn btn-sm ${modo === 'manual' ? 'btn-primary' : 'btn-ghost'}`}
          disabled={!!borrador}
          onClick={() => setModo('manual')}
        >
          Cargar manualmente
        </button>
        <button
          type="button"
          className={`btn btn-sm ${modo === 'pdf' ? 'btn-primary' : 'btn-ghost'}`}
          disabled={!!borrador}
          onClick={() => setModo('pdf')}
        >
          Subir PDF
        </button>
      </div>

      {error && <div className="banner-error" style={{ marginBottom: 14 }}>{error}</div>}

      {borrador && (
        <p className="sub" style={{ marginBottom: 14 }}>
          Ya se creó un registro provisorio para este cliente. Confirmá los datos abajo para completarlo
          {revisando ? '.' : ' (si cancelás ahora vas a tener que completarlo o corregirlo después desde el listado de pólizas).'}
        </p>
      )}

      <form id="poliza-form" onSubmit={modo === 'pdf' ? handleConfirmarPdf : handleSubmitManual}>
        {(!clienteFijo || modo === 'pdf') && !revisando && (
          <div className="form-grid" style={{ marginBottom: modo === 'pdf' ? 14 : 0 }}>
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
        )}

        {clienteFijo && modo === 'manual' && (
          <div className="form-grid">
            <div className="span-2">
              <Field label="Cliente">
                <input type="text" disabled value={nombreCliente(clienteFijo) || clienteFijo.email} />
              </Field>
            </div>
          </div>
        )}

        {modo === 'pdf' && !revisando && (
          <div>
            <Field label="Tipo de póliza">
              <select value={form.tipoPoliza} onChange={(e) => set('tipoPoliza', e.target.value)}>
                {Object.entries(TIPOS_POLIZA).map(([key, label]) => (
                  <option key={key} value={key}>
                    {label}
                  </option>
                ))}
              </select>
            </Field>

            <div style={{ marginTop: 14 }}>
              <input
                ref={fileInputRef}
                type="file"
                accept="application/pdf"
                onChange={(e) => setArchivoPdf(e.target.files?.[0] || null)}
                style={{ display: 'none' }}
              />
              <Button tone="ghost" size="sm" type="button" onClick={() => fileInputRef.current?.click()}>
                {archivoPdf ? archivoPdf.name : '+ Elegir PDF de la póliza'}
              </Button>
            </div>

            <div style={{ marginTop: 16 }}>
              <Button
                tone="amber"
                type="button"
                disabled={!archivoPdf || !form.clienteId || analizando}
                onClick={handleAnalizarPdf}
              >
                {analizando ? 'Analizando…' : 'Analizar PDF'}
              </Button>
            </div>
            <p className="sub" style={{ marginTop: 10 }}>
              El sistema extrae los datos del PDF automáticamente; en el siguiente paso los vas a poder revisar y
              corregir antes de confirmar la póliza.
            </p>
          </div>
        )}

        {mostrarCamposPoliza && (
          <div className="form-grid" style={{ marginTop: modo === 'pdf' ? 14 : 0 }}>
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
        )}
      </form>
    </Modal>
  );
}
