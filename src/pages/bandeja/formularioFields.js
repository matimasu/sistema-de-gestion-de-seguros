import { formatBool, formatDate, formatText, formatTime } from '../../utils/format';

/**
 * Define, por tipo de formulario, qué secciones/campos de FormularioResponse
 * se muestran en el detalle (seccion 4 de la documentación).
 */
export function getSecciones(f) {
  const comunes = {
    label: 'Datos del hecho',
    items: [
      ['Fecha del siniestro', formatDate(f.fechaSiniestro)],
      ['Hora del siniestro', formatTime(f.horaSiniestro)],
      ['Provincia', formatText(f.provincia)],
      ['Localidad', formatText(f.localidad)],
      ['Dirección', formatText(f.direccion)],
      ['Detalle del hecho', formatText(f.detalleHecho)],
    ],
  };

  if (f.tipoFormulario === 'AUTOMOTORES') {
    const secciones = [
      comunes,
      {
        label: 'Vehículo y titular (autocompletado desde la póliza)',
        items: [
          ['Patente', formatText(f.patente)],
          ['Titular', formatText(f.nombreTitularPoliza)],
          ['DNI titular', formatText(f.dniTitularPoliza)],
        ],
      },
      {
        label: 'Circunstancias',
        items: [
          ['Tipo de dirección', formatText(f.tipoDireccion)],
          ['Lugar', formatText(f.tipoLugar)],
          ['Tipo de siniestro', formatText(f.tipoSiniestro)],
          ['Causa', formatText(f.causaSiniestro)],
          ['¿Posible destrucción total?', formatBool(f.destruccionTotalPosible)],
          ['Magnitud del daño', formatText(f.magnitudDano)],
          ['¿Vehículo en condiciones de circular?', formatBool(f.vehiculoCircula)],
          ['Detalle de daños', formatText(f.detalleDanos)],
          ['Partes afectadas', formatText(f.partesAfectadas)],
        ],
      },
      {
        label: 'Contexto',
        items: [
          ['Estado del tiempo', formatText(f.estadoTiempo)],
          ['Señalización', formatText(f.tipoSenalizacion)],
          ['Estado de la señalización', formatText(f.estadoSenalizacion)],
          ['Tipo de calzada', formatText(f.tipoCalzada)],
          ['Estado de la calzada', formatText(f.estadoCalzada)],
        ],
      },
      {
        label: 'Acta policial y terceros',
        items: [
          ['¿Acta policial?', formatBool(f.actaPolicial)],
          ['N° de acta', formatText(f.numeroActa)],
          ['Comisaría', formatText(f.comisaria)],
          ['Secretaría', formatText(f.secretaria)],
          ['Cantidad de terceros/bienes afectados', formatText(f.cantidadTerceros)],
          ['¿El titular conducía?', formatBool(f.titularConducia)],
          ['¿El titular denuncia?', formatBool(f.titularDenuncia)],
          ['Contacto', formatText(f.contacto)],
          ['Teléfono de contacto', formatText(f.telefonoContacto)],
        ],
      },
    ];

    if (f.tieneDatosTercero) {
      secciones.push({
        label: 'Datos del tercero',
        items: [
          ['Tipo de tercero', formatText(f.tercTipo)],
          ['Apellido y nombre', formatText(f.tercApellidoNombre)],
          ['Tipo de documento', formatText(f.tercTipoDocumento)],
          ['N° de documento', formatText(f.tercNumeroDocumento)],
          ['Sexo', formatText(f.tercSexo)],
          ['Teléfono', formatText(f.tercTelefono)],
          ['Correo', formatText(f.tercCorreo)],
          ['Código postal', formatText(f.tercCodigoPostal)],
          ['Provincia', formatText(f.tercProvincia)],
          ['Localidad', formatText(f.tercLocalidad)],
          ['Marca del vehículo', formatText(f.tercVehiculoMarca)],
          ['Año', formatText(f.tercVehiculoAnio)],
          ['Patente', formatText(f.tercVehiculoPatente)],
          ['Tipo de vehículo', formatText(f.tercVehiculoTipo)],
          ['Uso del vehículo', formatText(f.tercUsoVehiculo)],
          ['N° chasis/motor', formatText(f.tercNroChasisMotor)],
          ['Compañía aseguradora', formatText(f.tercCompaniaSeguro)],
          ['Descripción de daños', formatText(f.tercDescripcionDanos)],
        ],
      });
    }

    return secciones;
  }

  if (f.tipoFormulario === 'INCENDIO') {
    return [comunes, { label: 'Incendio', items: [['Causa', formatText(f.causaSiniestro)]] }];
  }

  if (f.tipoFormulario === 'CRISTALES') {
    return [
      comunes,
      {
        label: 'Cristales',
        items: [
          ['Causa', formatText(f.causaSiniestro)],
          ['Repuesto por', formatText(f.repuestoPor)],
        ],
      },
    ];
  }

  if (f.tipoFormulario === 'RESPONSABILIDAD_CIVIL') {
    const secciones = [
      comunes,
      { label: 'Responsabilidad Civil', items: [['Causa', formatText(f.causaSiniestro)]] },
    ];
    if (f.nombreAlumno || f.dniAlumno) {
      secciones.push({
        label: 'Datos del alumno',
        items: [
          ['Nombre', formatText(f.nombreAlumno)],
          ['Fecha de nacimiento', formatDate(f.fechaNacimientoAlumno)],
          ['DNI', formatText(f.dniAlumno)],
          ['Grado/Año', formatText(f.gradoAnio)],
          ['Fecha del accidente', formatDate(f.fechaAccidente)],
          ['Causa', formatText(f.causaAccidente)],
          ['Lugar', formatText(f.lugarAccidente)],
          ['Consecuencias', formatText(f.consecuenciasAccidente)],
        ],
      });
    }
    return secciones;
  }

  if (f.tipoFormulario === 'SALIDA_DIDACTICA') {
    return [
      {
        label: 'Salida didáctica',
        items: [
          ['Fecha', formatDate(f.fecha)],
          ['Hora inicio', formatTime(f.horaInicio)],
          ['Hora fin', formatTime(f.horaFin)],
          ['Provincia', formatText(f.provincia)],
          ['Localidad', formatText(f.localidad)],
          ['Lugar', formatText(f.nombreLugar)],
          ['Dirección del lugar', formatText(f.direccionLugar)],
          ['Cantidad de alumnos', formatText(f.cantidadAlumnos)],
          ['Cantidad de docentes acompañantes', formatText(f.cantidadDocentes)],
          ['Observaciones', formatText(f.observaciones)],
          ['Completado por', formatText(f.responsableNombreCargo)],
        ],
      },
    ];
  }

  return [comunes];
}
