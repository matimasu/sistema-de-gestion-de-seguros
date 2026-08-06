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
          className={`folder-tab ${active === tab.key ? 'active' : ''}`}
          onClick={() => onChange(tab.key)}
        >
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
