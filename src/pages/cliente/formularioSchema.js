/**
 * Define, por tipo de formulario, qué campos completa el CLIENTE al enviar una denuncia
 * (sección 4 de la documentación). Los datos que salen de la póliza (número de póliza,
 * titular, etc.) NO se piden acá: los resuelve el backend automáticamente.
 *
 * Cada campo: { name, label, type: 'text'|'textarea'|'select'|'checkbox'|'date'|'time'|'number',
 *               options?: [{value,label}], hint?, required? }
 */

const COMUNES = [
  { name: 'fechaSiniestro', label: 'Fecha del siniestro', type: 'date', required: true },
  { name: 'horaSiniestro', label: 'Hora del siniestro', type: 'time' },
  { name: 'provincia', label: 'Provincia', type: 'text' },
  { name: 'localidad', label: 'Localidad', type: 'text' },
  { name: 'direccion', label: 'Dirección', type: 'text' },
  { name: 'detalleHecho', label: 'Detalle del hecho', type: 'textarea' },
];

const OPTS = {
  tipoDireccion: ['autopista', 'avenida', 'bocacalle', 'calle', 'ruta', 'otros'],
  tipoLugar: ['playa de estacionamiento', 'otro'],
  tipoSiniestro: ['choque', 'robo total', 'robo parcial', 'daño solo de cristales', 'robo de ruedas', 'intento de robo'],
  causaSiniestroAuto: ['choque', 'granizo', 'inundación', 'incendio parcial', 'incendio total', 'vuelco', 'otras causas'],
  magnitudDano: ['leve', 'medio', 'grave', 'sin daños al vehículo asegurado'],
  partesAfectadas: ['cristales laterales', 'luneta', 'parabrisas', 'otros'],
  estadoTiempo: ['granizo', 'lluvia', 'niebla', 'nieve', 'seco'],
  tipoSenalizacion: ['no violada', 'barrera violada', 'cartel de pare violado', 'semáforo violado', 'otros'],
  tipoCalzada: ['asfalto', 'ripio/tierra', 'otros'],
  estadoCalzada: ['húmedo', 'seco', 'otros'],
  tercTipo: [
    'automóvil', 'moto', 'peatón', 'ciclista', 'vivienda',
    'pasajero transportado por el asegurado', 'pasajero transportado por otro vehículo',
    'colectivo', 'camión', 'otro bien',
  ],
  causaSiniestroIncendio: [
    'contenido', 'daños de la naturaleza', 'edificio', 'falta de frío',
    'granizo', 'impacto de vehículo', 'rayo', 'seguro técnico', 'vandalismo',
  ],
  repuestoPor: ['asegurado', 'proveedor'],
  causaRC: [
    { value: 'danios_lesiones', label: 'Daños/lesiones' },
    { value: 'danios_materiales', label: 'Daños materiales' },
  ],
};

function opts(list) {
  return list.map((v) => (typeof v === 'string' ? { value: v, label: v } : v));
}

export function getGruposEditables(tipo, { patentes = [] } = {}) {
  if (tipo === 'AUTOMOTORES') {
    return [
      {
        label: 'Vehículo',
        fields: [
          {
            name: 'patente',
            label: 'Patente',
            type: 'select',
            required: true,
            options: patentes.map((p) => ({ value: p, label: p })),
            hint: 'El número de póliza y el titular se adjuntan automáticamente según la patente elegida',
          },
        ],
      },
      { label: 'Datos del hecho', fields: COMUNES },
      {
        label: 'Circunstancias',
        fields: [
          { name: 'tipoDireccion', label: 'Tipo de dirección', type: 'select', options: opts(OPTS.tipoDireccion) },
          { name: 'tipoLugar', label: 'Lugar', type: 'select', options: opts(OPTS.tipoLugar) },
          { name: 'tipoSiniestro', label: 'Tipo de siniestro', type: 'select', options: opts(OPTS.tipoSiniestro) },
          { name: 'causaSiniestro', label: 'Causa', type: 'select', options: opts(OPTS.causaSiniestroAuto) },
          { name: 'destruccionTotalPosible', label: '¿Posible destrucción total?', type: 'checkbox' },
          { name: 'magnitudDano', label: 'Magnitud del daño', type: 'select', options: opts(OPTS.magnitudDano) },
          { name: 'vehiculoCircula', label: '¿El vehículo está en condiciones de circular?', type: 'checkbox' },
          { name: 'detalleDanos', label: 'Detalle de daños', type: 'textarea' },
          { name: 'partesAfectadas', label: 'Partes afectadas', type: 'select', options: opts(OPTS.partesAfectadas) },
        ],
      },
      {
        label: 'Contexto',
        fields: [
          { name: 'estadoTiempo', label: 'Estado del tiempo', type: 'select', options: opts(OPTS.estadoTiempo) },
          { name: 'tipoSenalizacion', label: 'Señalización', type: 'select', options: opts(OPTS.tipoSenalizacion) },
          { name: 'estadoSenalizacion', label: 'Estado de la señalización', type: 'text' },
          { name: 'tipoCalzada', label: 'Tipo de calzada', type: 'select', options: opts(OPTS.tipoCalzada) },
          { name: 'estadoCalzada', label: 'Estado de la calzada', type: 'select', options: opts(OPTS.estadoCalzada) },
        ],
      },
      {
        label: 'Acta policial y terceros',
        fields: [
          { name: 'actaPolicial', label: '¿Hay acta policial?', type: 'checkbox' },
          { name: 'numeroActa', label: 'N° de acta', type: 'text' },
          { name: 'comisaria', label: 'Comisaría', type: 'text' },
          { name: 'secretaria', label: 'Secretaría', type: 'text' },
          { name: 'cantidadTerceros', label: 'Cantidad de terceros/vehículos o bienes afectados', type: 'number' },
          { name: 'titularConducia', label: '¿El titular conducía?', type: 'checkbox' },
          { name: 'titularDenuncia', label: '¿El titular denuncia?', type: 'checkbox' },
          { name: 'contacto', label: 'Contacto', type: 'text' },
          { name: 'telefonoContacto', label: 'Teléfono de contacto', type: 'text' },
        ],
      },
      {
        label: 'Datos del tercero (opcional)',
        toggle: 'tieneDatosTercero',
        toggleLabel: 'Cargar datos de un tercero',
        fields: [
          { name: 'tercTipo', label: 'Tipo de tercero', type: 'select', options: opts(OPTS.tercTipo) },
          { name: 'tercApellidoNombre', label: 'Apellido y nombre', type: 'text' },
          { name: 'tercTipoDocumento', label: 'Tipo de documento', type: 'text' },
          { name: 'tercNumeroDocumento', label: 'N° de documento', type: 'text' },
          { name: 'tercSexo', label: 'Sexo', type: 'text' },
          { name: 'tercTelefono', label: 'Teléfono', type: 'text' },
          { name: 'tercCorreo', label: 'Correo', type: 'text' },
          { name: 'tercCodigoPostal', label: 'Código postal', type: 'text' },
          { name: 'tercProvincia', label: 'Provincia', type: 'text' },
          { name: 'tercLocalidad', label: 'Localidad', type: 'text' },
          { name: 'tercVehiculoMarca', label: 'Marca del vehículo', type: 'text' },
          { name: 'tercVehiculoAnio', label: 'Año', type: 'text' },
          { name: 'tercVehiculoPatente', label: 'Patente', type: 'text' },
          { name: 'tercVehiculoTipo', label: 'Tipo de vehículo', type: 'text' },
          { name: 'tercUsoVehiculo', label: 'Uso del vehículo', type: 'text' },
          { name: 'tercNroChasisMotor', label: 'N° de chasis/motor', type: 'text' },
          { name: 'tercCompaniaSeguro', label: 'Compañía aseguradora', type: 'text' },
          { name: 'tercDescripcionDanos', label: 'Descripción de daños', type: 'textarea' },
        ],
      },
    ];
  }

  if (tipo === 'INCENDIO') {
    return [
      { label: 'Datos del hecho', fields: COMUNES },
      {
        label: 'Incendio',
        fields: [{ name: 'causaSiniestro', label: 'Causa', type: 'select', options: opts(OPTS.causaSiniestroIncendio) }],
      },
    ];
  }

  if (tipo === 'CRISTALES') {
    return [
      { label: 'Datos del hecho', fields: COMUNES },
      {
        label: 'Cristales',
        fields: [{ name: 'repuestoPor', label: 'Repuesto por', type: 'select', options: opts(OPTS.repuestoPor) }],
      },
    ];
  }

  if (tipo === 'RESPONSABILIDAD_CIVIL') {
    return [
      { label: 'Datos del hecho', fields: COMUNES },
      {
        label: 'Responsabilidad Civil',
        fields: [{ name: 'causaSiniestro', label: 'Causa', type: 'select', options: OPTS.causaRC }],
      },
      {
        label: 'Datos del alumno',
        showIf: (form) => form.causaSiniestro === 'danios_lesiones',
        fields: [
          { name: 'nombreAlumno', label: 'Nombre', type: 'text' },
          { name: 'fechaNacimientoAlumno', label: 'Fecha de nacimiento', type: 'date' },
          { name: 'dniAlumno', label: 'DNI', type: 'text' },
          { name: 'gradoAnio', label: 'Grado/Año', type: 'text' },
          { name: 'fechaAccidente', label: 'Fecha del accidente', type: 'date' },
          { name: 'causaAccidente', label: 'Causa del accidente', type: 'text' },
          { name: 'lugarAccidente', label: 'Lugar del accidente', type: 'text' },
          { name: 'consecuenciasAccidente', label: 'Consecuencias', type: 'textarea' },
        ],
      },
    ];
  }

  if (tipo === 'SALIDA_DIDACTICA') {
    return [
      {
        label: 'Salida didáctica',
        fields: [
          { name: 'fecha', label: 'Fecha', type: 'date', required: true },
          { name: 'horaInicio', label: 'Hora de inicio', type: 'time' },
          { name: 'horaFin', label: 'Hora de fin', type: 'time' },
          { name: 'provincia', label: 'Provincia', type: 'text' },
          { name: 'localidad', label: 'Localidad', type: 'text' },
          { name: 'nombreLugar', label: 'Nombre del lugar', type: 'text' },
          { name: 'direccionLugar', label: 'Dirección del lugar', type: 'text' },
          { name: 'cantidadAlumnos', label: 'Cantidad de alumnos', type: 'number' },
          { name: 'cantidadDocentes', label: 'Cantidad de docentes acompañantes', type: 'number' },
          { name: 'observaciones', label: 'Observaciones (motivo y detalle de la salida)', type: 'textarea' },
          { name: 'responsableNombreCargo', label: 'Nombre y cargo de quien completa el formulario', type: 'text' },
        ],
      },
    ];
  }

  return [{ label: 'Datos del hecho', fields: COMUNES }];
}

export const DEFAULT_FORM = {
  patente: '',
  fechaSiniestro: '',
  horaSiniestro: '',
  provincia: '',
  localidad: '',
  direccion: '',
  detalleHecho: '',
  tipoDireccion: '',
  tipoLugar: '',
  tipoSiniestro: '',
  causaSiniestro: '',
  destruccionTotalPosible: false,
  magnitudDano: '',
  vehiculoCircula: false,
  detalleDanos: '',
  partesAfectadas: '',
  estadoTiempo: '',
  tipoSenalizacion: '',
  estadoSenalizacion: '',
  tipoCalzada: '',
  estadoCalzada: '',
  actaPolicial: false,
  numeroActa: '',
  comisaria: '',
  secretaria: '',
  cantidadTerceros: '',
  titularConducia: false,
  titularDenuncia: false,
  contacto: '',
  telefonoContacto: '',
  tieneDatosTercero: false,
  tercTipo: '',
  tercApellidoNombre: '',
  tercTipoDocumento: '',
  tercNumeroDocumento: '',
  tercSexo: '',
  tercTelefono: '',
  tercCorreo: '',
  tercCodigoPostal: '',
  tercProvincia: '',
  tercLocalidad: '',
  tercVehiculoMarca: '',
  tercVehiculoAnio: '',
  tercVehiculoPatente: '',
  tercVehiculoTipo: '',
  tercUsoVehiculo: '',
  tercNroChasisMotor: '',
  tercCompaniaSeguro: '',
  tercDescripcionDanos: '',
  repuestoPor: '',
  nombreAlumno: '',
  fechaNacimientoAlumno: '',
  dniAlumno: '',
  gradoAnio: '',
  fechaAccidente: '',
  causaAccidente: '',
  lugarAccidente: '',
  consecuenciasAccidente: '',
  fecha: '',
  horaInicio: '',
  horaFin: '',
  nombreLugar: '',
  direccionLugar: '',
  cantidadAlumnos: '',
  cantidadDocentes: '',
  observaciones: '',
  responsableNombreCargo: '',
};
