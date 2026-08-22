import { useMemo, useState } from 'react';
import { validarArchivo } from '../api/archivos';
import { apiErrorMessage } from '../api/client';
import { Modal, Button, Field } from './ui';
import ArchivoPreviewModal from './ArchivoPreviewModal';

function humanizeKey(key) {
  const spaced = key.replace(/([a-z0-9])([A-Z])/g, '$1 $2').replace(/[_-]/g, ' ');
  return spaced.charAt(0).toUpperCase() + spaced.slice(1).toLowerCase();
}

/** Parsea datosExtraidosJson a un objeto editable; si no es JSON válido, lo deja sin campos. */
function parseDatos(json) {
  if (!json) return {};
  try {
    const parsed = JSON.parse(json);
    return parsed && typeof parsed === 'object' ? parsed : {};
  } catch {
    return {};
  }
}

/**
 * Vista previa de "revisar y validar" (sección 6): permite a Empleado/Admin marcar un archivo
 * como revisado. No hay analisis/extraccion automatica de contenido.
 */
export default function ValidarArchivoModal({ archivo, onClose, onValidado }) {
  const datosIniciales = useMemo(() => parseDatos(archivo.datosExtraidosJson), [archivo.datosExtraidosJson]);
  const [campos, setCampos] = useState(datosIniciales);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [preview, setPreview] = useState(false);

  const claves = Object.keys(datosIniciales);
  const sinDatos = claves.length === 0;

  function setCampo(key, value) {
    setCampos((prev) => ({ ...prev, [key]: value }));
  }

  async function confirmar() {
    setSaving(true);
    setError('');
    try {
      const actualizado = await validarArchivo(
        archivo.id,
        true,
        sinDatos ? archivo.datosExtraidosJson : JSON.stringify(campos)
      );
      onValidado(actualizado);
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo validar el archivo'));
    } finally {
      setSaving(false);
    }
  }

  return (
    <Modal
      title="Revisar datos extraídos"
      onClose={onClose}
      width={560}
      footer={
        <>
          <Button tone="ghost" onClick={onClose} type="button">
            Cancelar
          </Button>
          <Button tone="primary" onClick={confirmar} disabled={saving}>
            {saving ? 'Guardando…' : 'Confirmar y validar'}
          </Button>
        </>
      }
    >
      {error && <div className="banner-error" style={{ marginBottom: 14 }}>{error}</div>}

      <p className="sub" style={{ marginBottom: 14 }}>
        <a
          href="#"
          onClick={(e) => {
            e.preventDefault();
            setPreview(true);
          }}
        >
          Ver {archivo.nombreOriginal}
        </a>{' '}
        antes de confirmar.
      </p>

      {preview && <ArchivoPreviewModal archivo={archivo} onClose={() => setPreview(false)} />}

      {sinDatos ? (
        <p className="sub" style={{ marginBottom: 4 }}>
          El sistema no pudo extraer datos automáticamente de este archivo. Podés validarlo igual.
        </p>
      ) : (
        <div className="form-grid">
          {claves.map((key) => {
            const value = campos[key];

            if (typeof value === 'boolean') {
              return (
                <div key={key} className="checkbox-row span-2">
                  <input
                    type="checkbox"
                    id={`campo-${key}`}
                    checked={value}
                    onChange={(e) => setCampo(key, e.target.checked)}
                  />
                  <label htmlFor={`campo-${key}`}>{humanizeKey(key)}</label>
                </div>
              );
            }

            if (value && typeof value === 'object') {
              return (
                <div key={key} className="span-2">
                  <Field label={humanizeKey(key)}>
                    <textarea
                      value={JSON.stringify(value, null, 2)}
                      onChange={(e) => {
                        try {
                          setCampo(key, JSON.parse(e.target.value));
                        } catch {
                          // mientras el JSON quede inválido, no actualizamos el valor parseado
                        }
                      }}
                    />
                  </Field>
                </div>
              );
            }

            return (
              <Field key={key} label={humanizeKey(key)}>
                <input
                  type={typeof value === 'number' ? 'number' : 'text'}
                  value={value ?? ''}
                  onChange={(e) =>
                    setCampo(key, typeof value === 'number' ? Number(e.target.value) : e.target.value)
                  }
                />
              </Field>
            );
          })}
        </div>
      )}
    </Modal>
  );
}
