import { useState } from 'react';
import { Modal, Button, Field } from './ui';

/** Cierre del siniestro (sección 65 del informe): Resuelto o Rechazado, con un motivo opcional. */
export default function CerrarSiniestroModal({ onClose, onConfirm, saving }) {
  const [resultado, setResultado] = useState('RESUELTO');
  const [motivo, setMotivo] = useState('');

  return (
    <Modal
      title="Cerrar siniestro"
      onClose={onClose}
      width={480}
      footer={
        <>
          <Button tone="ghost" onClick={onClose} type="button">
            Cancelar
          </Button>
          <Button tone="primary" disabled={saving} onClick={() => onConfirm(resultado, motivo)}>
            {saving ? 'Guardando…' : 'Confirmar cierre'}
          </Button>
        </>
      }
    >
      <div className="form-grid">
        <div className="span-2">
          <Field label="Resultado">
            <select value={resultado} onChange={(e) => setResultado(e.target.value)}>
              <option value="RESUELTO">Resuelto</option>
              <option value="RECHAZADO">Rechazado</option>
            </select>
          </Field>
        </div>
        <div className="span-2">
          <Field label="Motivo (opcional)">
            <textarea value={motivo} onChange={(e) => setMotivo(e.target.value)} />
          </Field>
        </div>
      </div>
    </Modal>
  );
}
