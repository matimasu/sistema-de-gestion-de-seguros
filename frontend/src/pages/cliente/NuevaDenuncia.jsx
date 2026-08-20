import { useEffect, useMemo, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { crearFormulario, formulariosDisponibles, subirArchivoFormulario } from '../../api/formularios';
import { listarPolizasAutomotoresPorCliente } from '../../api/polizas';
import { apiErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { Button, DynamicField, Loading, Modal, Spinner } from '../../components/ui';
import { TIPOS_FORMULARIO } from '../../utils/constants';
import { DEFAULT_FORM, getGruposEditables } from './formularioSchema';

const TIPOS = Object.keys(TIPOS_FORMULARIO);

export default function NuevaDenuncia() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const fileInputRef = useRef(null);

  const [disponibles, setDisponibles] = useState(null);
  const [loadingDisponibles, setLoadingDisponibles] = useState(true);
  const [error, setError] = useState('');

  const [tipoSeleccionado, setTipoSeleccionado] = useState(null);
  const [patentes, setPatentes] = useState([]);
  const [form, setForm] = useState(DEFAULT_FORM);
  const [archivos, setArchivos] = useState([]);
  const [enviando, setEnviando] = useState(false);
  const [enviado, setEnviado] = useState(false);
  const [denunciaCreada, setDenunciaCreada] = useState(null);
  const [subiendoArchivos, setSubiendoArchivos] = useState(false);
  const [uploadWarning, setUploadWarning] = useState('');

  useEffect(() => {
    setLoadingDisponibles(true);
    formulariosDisponibles(user.id)
      .then(setDisponibles)
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo consultar qué formularios podés completar')))
      .finally(() => setLoadingDisponibles(false));
  }, [user.id]);

  function elegirTipo(tipo) {
    setTipoSeleccionado(tipo);
    setForm(DEFAULT_FORM);
    setArchivos([]);
    setError('');
    setEnviado(false);
    setDenunciaCreada(null);
    setUploadWarning('');
    if (tipo === 'AUTOMOTORES') {
      listarPolizasAutomotoresPorCliente(user.id)
        .then((polizas) => setPatentes(polizas.map((p) => p.patente).filter(Boolean)))
        .catch(() => setPatentes([]));
    }
  }

  const grupos = useMemo(
    () => (tipoSeleccionado ? getGruposEditables(tipoSeleccionado, { patentes }) : []),
    [tipoSeleccionado, patentes]
  );

  function set(name, value) {
    setForm((prev) => ({ ...prev, [name]: value }));
  }

  function agregarArchivos(e) {
    const nuevos = Array.from(e.target.files || []);
    if (nuevos.length) setArchivos((prev) => [...prev, ...nuevos]);
    if (fileInputRef.current) fileInputRef.current.value = '';
  }

  function quitarArchivo(idx) {
    setArchivos((prev) => prev.filter((_, i) => i !== idx));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setEnviando(true);
    setError('');
    setUploadWarning('');
    try {
      const payload = { ...form, tipoFormulario: tipoSeleccionado, clienteId: user.id };
      // Limpieza básica: números vacíos a null, booleans ya vienen resueltos por el checkbox.
      ['cantidadTerceros', 'cantidadAlumnos', 'cantidadDocentes'].forEach((k) => {
        payload[k] = payload[k] === '' ? null : Number(payload[k]);
      });
      const creado = await crearFormulario(payload);

      if (archivos.length) {
        setSubiendoArchivos(true);
        const fallidos = [];
        for (const file of archivos) {
          try {
            await subirArchivoFormulario(creado.id, file);
          } catch {
            fallidos.push(file.name);
          }
        }
        setSubiendoArchivos(false);
        if (fallidos.length) {
          setUploadWarning(
            `La denuncia se envió, pero no se pudieron adjuntar estos archivos: ${fallidos.join(', ')}. Podés reintentar desde el detalle.`
          );
        }
      }

      setEnviado(true);
      setDenunciaCreada(creado);
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo enviar la denuncia'));
    } finally {
      setEnviando(false);
    }
  }

  if (loadingDisponibles) return <Loading label="Consultando tus pólizas" />;

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Enviar denuncia de siniestro</h1>
          <p className="sub">Elegí el tipo de siniestro. Solo se pueden enviar los formularios habilitados según tus pólizas vigentes.</p>
        </div>
      </div>

      {error && <div className="banner-error">{error}</div>}
      {uploadWarning && <div className="banner-error">{uploadWarning}</div>}

      <div className="stat-row" style={{ marginBottom: 24 }}>
        {TIPOS.map((tipo) => {
          const info = disponibles?.find((d) => d.tipoFormulario === tipo);
          const habilitado = !!info?.habilitado;
          return (
            <button
              key={tipo}
              type="button"
              disabled={!habilitado}
              onClick={() => elegirTipo(tipo)}
              className="stat-tile"
              style={{
                textAlign: 'left',
                cursor: habilitado ? 'pointer' : 'not-allowed',
                opacity: habilitado ? 1 : 0.5,
                borderColor: tipoSeleccionado === tipo ? 'var(--amber-600)' : undefined,
                borderWidth: tipoSeleccionado === tipo ? 2 : undefined,
              }}
            >
              <div className="lbl" style={{ fontWeight: 600, color: 'var(--ink-900)', fontSize: 13 }}>
                {TIPOS_FORMULARIO[tipo]}
              </div>
              <div className="lbl" style={{ marginTop: 4 }}>
                {habilitado ? 'Habilitado' : info?.motivo || 'No disponible'}
              </div>
            </button>
          );
        })}
      </div>

      {tipoSeleccionado && (
        <form className="card card-pad" onSubmit={handleSubmit}>
          <h2 style={{ marginBottom: 16 }}>{TIPOS_FORMULARIO[tipoSeleccionado]}</h2>

          {grupos.map((grupo) => {
            const mostrar = grupo.showIf ? grupo.showIf(form) : true;
            if (!mostrar) return null;

            const activo = grupo.toggle ? !!form[grupo.toggle] : true;

            return (
              <div key={grupo.label}>
                <div className="section-label">{grupo.label}</div>

                {grupo.toggle && (
                  <div className="checkbox-row" style={{ marginBottom: 14 }}>
                    <input
                      type="checkbox"
                      id={grupo.toggle}
                      checked={!!form[grupo.toggle]}
                      onChange={(e) => set(grupo.toggle, e.target.checked)}
                    />
                    <label htmlFor={grupo.toggle}>{grupo.toggleLabel}</label>
                  </div>
                )}

                {activo && (
                  <div className="form-grid" style={{ marginBottom: 10 }}>
                    {grupo.fields.map((field) => (
                      <DynamicField
                        key={field.name}
                        field={field}
                        value={form[field.name]}
                        onChange={(v) => set(field.name, v)}
                      />
                    ))}
                  </div>
                )}
              </div>
            );
          })}

          <div>
            <div className="section-label">Adjuntos (opcionales)</div>
            {archivos.map((file, idx) => (
              <div className="file-row" key={`${file.name}-${file.lastModified}-${idx}`}>
                <span>{file.name}</span>
                <button type="button" className="link-btn" onClick={() => quitarArchivo(idx)}>
                  Quitar
                </button>
              </div>
            ))}
            <div style={{ marginTop: 10 }}>
              <input ref={fileInputRef} type="file" multiple onChange={agregarArchivos} style={{ display: 'none' }} />
              <Button type="button" tone="ghost" size="sm" onClick={() => fileInputRef.current?.click()}>
                + Adjuntar archivo
              </Button>
            </div>
            <p className="sub" style={{ marginTop: 10 }}>
              Podés adjuntar fotos o documentación del siniestro; se envían junto con la denuncia.
            </p>
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10, marginTop: 20 }}>
            <Button type="button" tone="ghost" onClick={() => setTipoSeleccionado(null)}>
              Cancelar
            </Button>
            <Button type="submit" tone="primary" disabled={enviando}>
              {enviando ? (
                <>
                  <Spinner /> {subiendoArchivos ? 'Subiendo adjuntos…' : 'Enviando…'}
                </>
              ) : (
                'Enviar denuncia'
              )}
            </Button>
          </div>
        </form>
      )}

      {enviado && denunciaCreada && (
        <Modal
          title="¡Listo!"
          onClose={() => navigate(`/panel-cliente/denuncias/${denunciaCreada.id}`)}
          footer={
            <Button
              tone="primary"
              onClick={() => navigate(`/panel-cliente/denuncias/${denunciaCreada.id}`)}
            >
              Aceptar
            </Button>
          }
        >
          <p>Denuncia de {TIPOS_FORMULARIO[tipoSeleccionado]} enviada correctamente.</p>
        </Modal>
      )}
    </div>
  );
}
