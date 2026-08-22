import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { crearFormulario, formulariosDisponibles, subirArchivoFormulario } from '../../api/formularios';
import { listarPolizasAutomotoresPorCliente } from '../../api/polizas';
import { apiErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { Button, DynamicField, Dropzone, Loading, Modal, Spinner, Stepper } from '../../components/ui';
import { TIPOS_FORMULARIO } from '../../utils/constants';
import { formatDateTime } from '../../utils/format';
import { DEFAULT_FORM, getGruposEditables } from './formularioSchema';

const TIPOS = Object.keys(TIPOS_FORMULARIO);

function borradorKey(clienteId) {
  return `denuncia_borrador_${clienteId}`;
}

function leerBorrador(clienteId) {
  try {
    const raw = localStorage.getItem(borradorKey(clienteId));
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

function tieneContenido(form) {
  return Object.entries(form).some(([key, value]) => key !== 'patente' && value !== '' && value !== false);
}

function formatValor(field, form) {
  const value = form[field.name];
  if (field.type === 'checkbox') return value ? 'Sí' : 'No';
  if (value === '' || value === null || value === undefined) return '—';
  if (field.type === 'select') {
    const opt = (field.options || []).find((o) => o.value === value);
    return opt ? opt.label : value;
  }
  return value;
}

export default function NuevaDenuncia() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [disponibles, setDisponibles] = useState(null);
  const [loadingDisponibles, setLoadingDisponibles] = useState(true);
  const [error, setError] = useState('');

  const [tipoSeleccionado, setTipoSeleccionado] = useState(null);
  const [patentes, setPatentes] = useState([]);
  const [form, setForm] = useState(DEFAULT_FORM);
  const [paso, setPaso] = useState(0);
  const [stepError, setStepError] = useState('');
  const [archivos, setArchivos] = useState([]);
  const [enviando, setEnviando] = useState(false);
  const [enviado, setEnviado] = useState(false);
  const [denunciaCreada, setDenunciaCreada] = useState(null);
  const [subiendoArchivos, setSubiendoArchivos] = useState(false);
  const [uploadWarning, setUploadWarning] = useState('');
  const [borrador, setBorrador] = useState(null);

  useEffect(() => {
    setLoadingDisponibles(true);
    formulariosDisponibles(user.id)
      .then(setDisponibles)
      .catch((err) => setError(apiErrorMessage(err, 'No se pudo consultar qué formularios podés completar')))
      .finally(() => setLoadingDisponibles(false));
  }, [user.id]);

  // Borradores (Fase 3): se guardan en localStorage, no en el backend. Al entrar a la
  // pantalla, si hay uno pendiente se ofrece continuarlo en vez de perder lo ya cargado.
  useEffect(() => {
    const guardado = leerBorrador(user.id);
    if (guardado && guardado.tipoFormulario && tieneContenido(guardado.form || {})) {
      setBorrador(guardado);
    }
  }, [user.id]);

  useEffect(() => {
    if (!tipoSeleccionado || enviado) return;
    const timer = setTimeout(() => {
      localStorage.setItem(
        borradorKey(user.id),
        JSON.stringify({ tipoFormulario: tipoSeleccionado, form, paso, guardadoEn: new Date().toISOString() })
      );
    }, 600);
    return () => clearTimeout(timer);
  }, [tipoSeleccionado, form, paso, enviado, user.id]);

  function cargarPatentesSi(tipo) {
    if (tipo === 'AUTOMOTORES') {
      listarPolizasAutomotoresPorCliente(user.id)
        .then((polizas) => setPatentes(polizas.map((p) => p.patente).filter(Boolean)))
        .catch(() => setPatentes([]));
    }
  }

  function elegirTipo(tipo) {
    setTipoSeleccionado(tipo);
    setForm(DEFAULT_FORM);
    setPaso(0);
    setStepError('');
    setArchivos([]);
    setError('');
    setEnviado(false);
    setDenunciaCreada(null);
    setUploadWarning('');
    setBorrador(null);
    cargarPatentesSi(tipo);
  }

  function continuarBorrador() {
    setTipoSeleccionado(borrador.tipoFormulario);
    setForm({ ...DEFAULT_FORM, ...borrador.form });
    setPaso(borrador.paso || 0);
    cargarPatentesSi(borrador.tipoFormulario);
    setBorrador(null);
  }

  function descartarBorrador() {
    localStorage.removeItem(borradorKey(user.id));
    setBorrador(null);
  }

  const grupos = useMemo(
    () => (tipoSeleccionado ? getGruposEditables(tipoSeleccionado, { patentes }) : []),
    [tipoSeleccionado, patentes]
  );
  const gruposVisibles = useMemo(() => grupos.filter((g) => !g.showIf || g.showIf(form)), [grupos, form]);

  const pasos = useMemo(() => {
    if (!tipoSeleccionado) return [];
    return [
      ...gruposVisibles.map((g, i) => ({ key: `grupo-${i}`, label: g.label, tipo: 'grupo', grupo: g })),
      { key: 'adjuntos', label: 'Adjuntos', tipo: 'adjuntos' },
      { key: 'resumen', label: 'Resumen', tipo: 'resumen' },
    ];
  }, [gruposVisibles, tipoSeleccionado]);

  useEffect(() => {
    setPaso((p) => Math.min(p, Math.max(pasos.length - 1, 0)));
  }, [pasos.length]);

  function set(name, value) {
    setForm((prev) => ({ ...prev, [name]: value }));
  }

  function agregarArchivos(files) {
    setArchivos((prev) => [...prev, ...files]);
  }

  function quitarArchivo(idx) {
    setArchivos((prev) => prev.filter((_, i) => i !== idx));
  }

  function pasoValido(pasoObj) {
    if (!pasoObj || pasoObj.tipo !== 'grupo') return true;
    const activo = pasoObj.grupo.toggle ? !!form[pasoObj.grupo.toggle] : true;
    if (!activo) return true;
    return pasoObj.grupo.fields.every((f) => !f.required || (form[f.name] !== '' && form[f.name] !== null && form[f.name] !== undefined));
  }

  function siguiente() {
    if (!pasoValido(pasos[paso])) {
      setStepError('Completá los campos obligatorios antes de continuar.');
      return;
    }
    setStepError('');
    setPaso((p) => Math.min(p + 1, pasos.length - 1));
  }

  function anterior() {
    setStepError('');
    setPaso((p) => Math.max(p - 1, 0));
  }

  async function handleSubmit() {
    setEnviando(true);
    setError('');
    setUploadWarning('');
    try {
      const payload = { ...form, tipoFormulario: tipoSeleccionado, clienteId: user.id };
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

      localStorage.removeItem(borradorKey(user.id));
      setEnviado(true);
      setDenunciaCreada(creado);
    } catch (err) {
      setError(apiErrorMessage(err, 'No se pudo enviar la denuncia'));
    } finally {
      setEnviando(false);
    }
  }

  if (loadingDisponibles) return <Loading label="Consultando tus pólizas" />;

  const pasoActual = pasos[paso];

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

      {borrador && (
        <div className="banner-info" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 12, flexWrap: 'wrap' }}>
          <span>
            Tenés una denuncia sin terminar de <strong>{TIPOS_FORMULARIO[borrador.tipoFormulario]}</strong>, guardada el{' '}
            {formatDateTime(borrador.guardadoEn)}.
          </span>
          <div style={{ display: 'flex', gap: 8 }}>
            <Button type="button" tone="ghost" size="sm" onClick={descartarBorrador}>
              Descartar
            </Button>
            <Button type="button" tone="primary" size="sm" onClick={continuarBorrador}>
              Continuar
            </Button>
          </div>
        </div>
      )}

      {!tipoSeleccionado && (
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
      )}

      {tipoSeleccionado && (
        <div className="card card-pad">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20 }}>
            <h2>{TIPOS_FORMULARIO[tipoSeleccionado]}</h2>
            <Button type="button" tone="ghost" size="sm" onClick={() => setTipoSeleccionado(null)}>
              Cambiar tipo
            </Button>
          </div>

          <Stepper steps={pasos} current={paso} onStepClick={setPaso} />

          {pasoActual?.tipo === 'grupo' && (
            <div>
              <div className="section-label" style={{ marginTop: 0 }}>{pasoActual.grupo.label}</div>

              {pasoActual.grupo.toggle && (
                <div className="checkbox-row" style={{ marginBottom: 14 }}>
                  <input
                    type="checkbox"
                    id={pasoActual.grupo.toggle}
                    checked={!!form[pasoActual.grupo.toggle]}
                    onChange={(e) => set(pasoActual.grupo.toggle, e.target.checked)}
                  />
                  <label htmlFor={pasoActual.grupo.toggle}>{pasoActual.grupo.toggleLabel}</label>
                </div>
              )}

              {(!pasoActual.grupo.toggle || form[pasoActual.grupo.toggle]) && (
                <div className="form-grid">
                  {pasoActual.grupo.fields.map((field) => (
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
          )}

          {pasoActual?.tipo === 'adjuntos' && (
            <div>
              <div className="section-label" style={{ marginTop: 0 }}>Adjuntos (opcionales)</div>
              <p className="sub" style={{ marginBottom: 14 }}>
                Podés adjuntar fotos o documentación del siniestro; se envían junto con la denuncia.
              </p>
              {archivos.map((file, idx) => (
                <div className="file-row" key={`${file.name}-${file.lastModified}-${idx}`}>
                  <span>{file.name}</span>
                  <button type="button" className="link-btn" onClick={() => quitarArchivo(idx)}>
                    Quitar
                  </button>
                </div>
              ))}
              <div style={{ marginTop: 10 }}>
                <Dropzone accept=".pdf,.jpg,.jpeg,.png" hint="PDF, JPG o PNG" onFiles={agregarArchivos} />
              </div>
            </div>
          )}

          {pasoActual?.tipo === 'resumen' && (
            <div>
              <div className="section-label" style={{ marginTop: 0 }}>Revisá antes de enviar</div>
              {gruposVisibles.map((grupo, idx) => {
                const activo = grupo.toggle ? !!form[grupo.toggle] : true;
                if (!activo) return null;
                return (
                  <div key={grupo.label} style={{ marginBottom: 18 }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <strong style={{ fontSize: 13 }}>{grupo.label}</strong>
                      <button type="button" className="link-btn" onClick={() => setPaso(idx)}>
                        Editar
                      </button>
                    </div>
                    <dl className="deflist" style={{ marginTop: 8 }}>
                      {grupo.fields.map((field) => (
                        <div className="item" key={field.name}>
                          <dt>{field.label}</dt>
                          <dd>{formatValor(field, form)}</dd>
                        </div>
                      ))}
                    </dl>
                  </div>
                );
              })}

              <div className="section-label">Adjuntos</div>
              {archivos.length === 0 ? (
                <p className="sub">No adjuntaste archivos.</p>
              ) : (
                archivos.map((file, idx) => (
                  <div className="file-row" key={`${file.name}-${idx}`}>
                    <span>{file.name}</span>
                  </div>
                ))
              )}
            </div>
          )}

          {stepError && <div className="banner-error" style={{ marginTop: 16 }}>{stepError}</div>}

          <div style={{ display: 'flex', justifyContent: 'space-between', gap: 10, marginTop: 24 }}>
            <Button type="button" tone="ghost" disabled={paso === 0} onClick={anterior}>
              Anterior
            </Button>
            {pasoActual?.tipo === 'resumen' ? (
              <Button type="button" tone="primary" disabled={enviando} onClick={handleSubmit}>
                {enviando ? (
                  <>
                    <Spinner /> {subiendoArchivos ? 'Subiendo adjuntos…' : 'Enviando…'}
                  </>
                ) : (
                  'Confirmar y enviar'
                )}
              </Button>
            ) : (
              <Button type="button" tone="primary" onClick={siguiente}>
                Siguiente
              </Button>
            )}
          </div>
        </div>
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
