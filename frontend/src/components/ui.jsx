import { useRef, useState } from 'react';

const iconBase = {
  viewBox: '0 0 24 24',
  width: 17,
  height: 17,
  fill: 'none',
  stroke: 'currentColor',
  strokeWidth: 1.75,
  strokeLinecap: 'round',
  strokeLinejoin: 'round',
  'aria-hidden': true,
};

/** Set de íconos de línea propio (reemplaza emojis) para un look consistente y sobrio en nav/estados. */
export const Icon = {
  Inbox: (p) => (
    <svg {...iconBase} {...p}>
      <path d="M21 12h-5l-1.7 2.5h-4.6L8 12H3" />
      <path d="M5.2 5.6 3 12v6.2A1.8 1.8 0 0 0 4.8 20h14.4a1.8 1.8 0 0 0 1.8-1.8V12l-2.2-6.4A1.8 1.8 0 0 0 17.1 4.4H6.9a1.8 1.8 0 0 0-1.7 1.2z" />
    </svg>
  ),
  Folder: (p) => (
    <svg {...iconBase} {...p}>
      <path d="M3 7.2A1.2 1.2 0 0 1 4.2 6h5l1.8 2h8.8A1.2 1.2 0 0 1 21 9.2v9.6A1.2 1.2 0 0 1 19.8 20H4.2A1.2 1.2 0 0 1 3 18.8z" />
    </svg>
  ),
  FileText: (p) => (
    <svg {...iconBase} {...p}>
      <path d="M7 3.5h7l4 4V19a1.5 1.5 0 0 1-1.5 1.5h-9A1.5 1.5 0 0 1 6 19V5A1.5 1.5 0 0 1 7 3.5Z" />
      <path d="M13.5 3.5V8h4.2" />
      <path d="M9 12.5h6M9 15.8h6M9 9.3h2.5" />
    </svg>
  ),
  BarChart: (p) => (
    <svg {...iconBase} {...p}>
      <path d="M4 20V10.5M10 20V4M16 20v-6.5M4 20h16" />
    </svg>
  ),
  Users: (p) => (
    <svg {...iconBase} {...p}>
      <circle cx="9" cy="8.2" r="3.1" />
      <path d="M3.3 19.5a5.7 5.7 0 0 1 11.4 0" />
      <path d="M16 5.3a3.1 3.1 0 0 1 0 6" />
      <path d="M18.6 13.8a5.4 5.4 0 0 1 2.7 4.7" />
    </svg>
  ),
  Send: (p) => (
    <svg {...iconBase} {...p}>
      <path d="M21 3 3 10.6l7 2.9 2.9 7z" />
      <path d="M21 3 12.9 13.5" />
    </svg>
  ),
  ClipboardList: (p) => (
    <svg {...iconBase} {...p}>
      <path d="M8.5 4h7A1.5 1.5 0 0 1 17 5.5V6H7v-.5A1.5 1.5 0 0 1 8.5 4Z" />
      <path d="M6.5 6h11A1.5 1.5 0 0 1 19 7.5v11A1.5 1.5 0 0 1 17.5 20h-11A1.5 1.5 0 0 1 5 18.5v-11A1.5 1.5 0 0 1 6.5 6Z" />
      <path d="M9 11h6M9 14.3h6M9 8.3h3" />
    </svg>
  ),
  Lock: (p) => (
    <svg {...iconBase} {...p}>
      <rect x="5.5" y="10.5" width="13" height="9.5" rx="1.6" />
      <path d="M8 10.5V7.8a4 4 0 0 1 8 0v2.7" />
    </svg>
  ),
  Eye: (p) => (
    <svg {...iconBase} {...p}>
      <path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12Z" />
      <circle cx="12" cy="12" r="2.6" />
    </svg>
  ),
  AlertTriangle: (p) => (
    <svg {...iconBase} {...p}>
      <path d="M12 4.3 21.2 20H2.8Z" />
      <path d="M12 10v4M12 17.2v.1" />
    </svg>
  ),
  MapPin: (p) => (
    <svg {...iconBase} {...p}>
      <path d="M12 21.5S5 15.3 5 10a7 7 0 0 1 14 0c0 5.3-7 11.5-7 11.5Z" />
      <circle cx="12" cy="10" r="2.4" />
    </svg>
  ),
  Search: (p) => (
    <svg {...iconBase} {...p}>
      <circle cx="10.8" cy="10.8" r="6.3" />
      <path d="m20 20-4.3-4.3" />
    </svg>
  ),
  Home: (p) => (
    <svg {...iconBase} {...p}>
      <path d="M4 11.2 12 4l8 7.2" />
      <path d="M6 9.7V19a1 1 0 0 0 1 1h3.2v-5.2h3.6V20H17a1 1 0 0 0 1-1V9.7" />
    </svg>
  ),
  Upload: (p) => (
    <svg {...iconBase} {...p}>
      <path d="M12 15.5V4.5" />
      <path d="m7.5 9 4.5-4.5L16.5 9" />
      <path d="M4.5 15.5v3A1.5 1.5 0 0 0 6 20h12a1.5 1.5 0 0 0 1.5-1.5v-3" />
    </svg>
  ),
  Check: (p) => (
    <svg {...iconBase} {...p}>
      <path d="m4.5 12.5 5 5 10-10" />
    </svg>
  ),
};

export function Badge({ tone = 'neutral', children, ...rest }) {
  return (
    <span className={`badge ${tone}`} {...rest}>
      {children}
    </span>
  );
}

export function EstadoBadge({ estado, config }) {
  const meta = config[estado] || { label: estado, tone: 'neutral' };
  return <Badge tone={meta.tone}>{meta.label}</Badge>;
}

export function FolderTabs({ tabs, active, onChange }) {
  return (
    <div className="folder-tabs">
      {tabs.map((tab) => (
        <button
          key={tab.key}
          type="button"
          data-tone={tab.tone || 'amber'}
          className={`folder-tab ${active === tab.key ? 'active' : ''}`}
          onClick={() => onChange(tab.key)}
        >
          {tab.icon && (
            <span className="tab-icon">
              <tab.icon />
            </span>
          )}
          {tab.label}
          {typeof tab.count === 'number' && <span className="count">{tab.count}</span>}
        </button>
      ))}
    </div>
  );
}

export function Button({ tone = 'primary', size, children, className = '', ...rest }) {
  const cls = ['btn', `btn-${tone}`, size === 'sm' ? 'btn-sm' : '', className]
    .filter(Boolean)
    .join(' ');
  return (
    <button className={cls} {...rest}>
      {children}
    </button>
  );
}

export function Modal({ title, onClose, children, footer, width }) {
  return (
    <div className="modal-overlay" onMouseDown={(e) => e.target === e.currentTarget && onClose()}>
      <div className="modal" style={width ? { maxWidth: width } : undefined}>
        <div className="modal-head">
          <h2>{title}</h2>
          <button className="modal-close" onClick={onClose} aria-label="Cerrar">
            ✕
          </button>
        </div>
        <div className="modal-body">{children}</div>
        {footer && <div className="modal-foot">{footer}</div>}
      </div>
    </div>
  );
}

export function EmptyState({ icon = '📋', title, subtitle }) {
  return (
    <div className="empty-state">
      <div className="icon">{icon}</div>
      <h3>{title}</h3>
      {subtitle && <p>{subtitle}</p>}
    </div>
  );
}

export function Loading({ label = 'Cargando' }) {
  return <div className="loading-block">{label}…</div>;
}

export function Spinner({ size = 14 }) {
  return <span className="spinner" style={{ width: size, height: size }} aria-hidden="true" />;
}

export function Field({ label, hint, children }) {
  return (
    <div className="field">
      <label>{label}</label>
      {children}
      {hint && <span className="hint">{hint}</span>}
    </div>
  );
}

/**
 * Renderiza un campo genérico { name, label, type, options?, hint?, required? } contra
 * un objeto `form`/`onChange`. Usado por el wizard de "nueva denuncia" del cliente para no
 * repetir un <input>/<select> por cada uno de los ~40 campos posibles entre los 5 formularios.
 */
export function DynamicField({ field, value, onChange }) {
  const common = { id: field.name, name: field.name };

  if (field.type === 'checkbox') {
    return (
      <div className="checkbox-row span-2">
        <input
          type="checkbox"
          checked={!!value}
          onChange={(e) => onChange(e.target.checked)}
          {...common}
        />
        <label htmlFor={field.name}>{field.label}</label>
      </div>
    );
  }

  if (field.type === 'select') {
    return (
      <Field label={field.label} hint={field.hint}>
        <select value={value ?? ''} onChange={(e) => onChange(e.target.value)} required={field.required} {...common}>
          <option value="">Seleccioná…</option>
          {(field.options || []).map((opt) => (
            <option key={opt.value} value={opt.value}>
              {opt.label}
            </option>
          ))}
        </select>
      </Field>
    );
  }

  if (field.type === 'textarea') {
    return (
      <div className="span-2">
        <Field label={field.label} hint={field.hint}>
          <textarea value={value ?? ''} onChange={(e) => onChange(e.target.value)} required={field.required} {...common} />
        </Field>
      </div>
    );
  }

  return (
    <Field label={field.label} hint={field.hint}>
      <input
        type={field.type === 'number' ? 'number' : field.type || 'text'}
        value={value ?? ''}
        onChange={(e) => onChange(e.target.value)}
        required={field.required}
        {...common}
      />
    </Field>
  );
}

/**
 * Zona de arrastrar-y-soltar para adjuntar archivos (Fase 3 — UX cliente). Envuelve el mismo
 * patrón de `<input type="file">` oculto que ya usaban las pantallas de cliente, sumando
 * drag&drop. La validación real de tipo/tamaño la sigue haciendo el backend.
 */
export function Dropzone({ accept, multiple = true, hint, onFiles }) {
  const inputRef = useRef(null);
  const [arrastrando, setArrastrando] = useState(false);

  function agregar(fileList) {
    const files = Array.from(fileList || []);
    if (files.length) onFiles(files);
  }

  return (
    <div
      className={`dropzone ${arrastrando ? 'active' : ''}`}
      onClick={() => inputRef.current?.click()}
      onDragOver={(e) => {
        e.preventDefault();
        setArrastrando(true);
      }}
      onDragLeave={() => setArrastrando(false)}
      onDrop={(e) => {
        e.preventDefault();
        setArrastrando(false);
        agregar(e.dataTransfer.files);
      }}
      role="button"
      tabIndex={0}
    >
      <Icon.Upload width={22} height={22} />
      <p>
        <strong>Arrastrá archivos acá</strong> o hacé clic para elegirlos
      </p>
      {hint && <span className="hint">{hint}</span>}
      <input
        ref={inputRef}
        type="file"
        accept={accept}
        multiple={multiple}
        onChange={(e) => {
          agregar(e.target.files);
          e.target.value = '';
        }}
        style={{ display: 'none' }}
      />
    </div>
  );
}

/**
 * Barra de progreso por pasos, usada por el wizard de "Enviar denuncia". Solo permite volver
 * a un paso ya visitado (`index < current`); no deja saltar hacia adelante saltándose la
 * validación de los pasos intermedios.
 */
export function Stepper({ steps, current, onStepClick }) {
  return (
    <div className="stepper">
      {steps.map((step, idx) => {
        const estado = idx < current ? 'done' : idx === current ? 'active' : 'pending';
        const clickable = idx < current;
        return (
          <div key={step.key} className={`step ${estado}`}>
            <button
              type="button"
              className="step-dot"
              disabled={!clickable}
              onClick={() => clickable && onStepClick(idx)}
              aria-current={idx === current ? 'step' : undefined}
            >
              {estado === 'done' ? <Icon.Check width={13} height={13} /> : idx + 1}
            </button>
            <span className="step-label">{step.label}</span>
          </div>
        );
      })}
    </div>
  );
}
