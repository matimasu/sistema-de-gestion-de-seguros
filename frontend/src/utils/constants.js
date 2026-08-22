export const TIPOS_FORMULARIO = {
  AUTOMOTORES: 'Automotores',
  INCENDIO: 'Incendio',
  CRISTALES: 'Cristales',
  RESPONSABILIDAD_CIVIL: 'Responsabilidad Civil',
  SALIDA_DIDACTICA: 'Aviso de salida didáctica',
};

export const TIPOS_POLIZA = {
  AUTOMOTORES: 'Automotores',
  INCENDIO: 'Incendio',
  CRISTALES: 'Cristales',
  RESPONSABILIDAD_CIVIL: 'Responsabilidad Civil',
};

export const TIPOS_CLIENTE = {
  PERSONA: 'Persona',
  EMPRESA: 'Empresa',
};

export const ESTADOS_LECTURA = {
  NO_LEIDO: { label: 'No leído', tone: 'amber' },
  LEIDO: { label: 'Leído', tone: 'teal' },
  EN_REVISION: { label: 'A revisión', tone: 'brick' },
};

/** Estado operativo (workflow) del siniestro, independiente de si fue leído o no (sección 5). */
export const ESTADOS_OPERATIVOS = {
  NUEVO: { label: 'Nuevo', tone: 'neutral' },
  EN_ANALISIS: { label: 'En análisis', tone: 'amber' },
  DOCUMENTACION_SOLICITADA: { label: 'Documentación solicitada', tone: 'brick' },
  ENVIADO_A_COMPANIA: { label: 'Enviado a compañía', tone: 'teal' },
  RESUELTO: { label: 'Resuelto', tone: 'teal' },
  RECHAZADO: { label: 'Rechazado', tone: 'brick' },
};

/**
 * Mismo estado operativo, pero en lenguaje llano para el cliente (Fase 3 — UX cliente):
 * evita jerga interna de bandeja ("análisis", "leído") y da una idea de qué esperar.
 */
export const ESTADOS_OPERATIVOS_CLIENTE = {
  NUEVO: { label: 'Recibida', tone: 'neutral', descripcion: 'Recibimos tu denuncia y todavía no empezamos a revisarla.' },
  EN_ANALISIS: { label: 'En revisión', tone: 'amber', descripcion: 'La estamos revisando.' },
  DOCUMENTACION_SOLICITADA: { label: 'Necesitamos documentación', tone: 'brick', descripcion: 'Nos falta documentación tuya para poder seguir. Revisá el detalle.' },
  ENVIADO_A_COMPANIA: { label: 'Enviada a la compañía', tone: 'teal', descripcion: 'La enviamos a la compañía aseguradora.' },
  RESUELTO: { label: 'Resuelta', tone: 'teal', descripcion: 'El siniestro fue resuelto.' },
  RECHAZADO: { label: 'Rechazada', tone: 'brick', descripcion: 'El siniestro fue rechazado.' },
};

export const ROLES = {
  ADMINISTRADOR: 'Administrador',
  EMPLEADO: 'Empleado',
  CLIENTE: 'Cliente',
};
