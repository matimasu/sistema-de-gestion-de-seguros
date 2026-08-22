package com.empresa.seguros.service;

import com.empresa.seguros.dto.formulario.FormularioDisponibleResponse;
import com.empresa.seguros.dto.formulario.FormularioRequest;
import com.empresa.seguros.dto.formulario.FormularioResponse;
import com.empresa.seguros.dto.formulario.FormularioResumenResponse;
import com.empresa.seguros.dto.formulario.HistorialFormularioResponse;
import com.empresa.seguros.exception.BusinessRuleException;
import com.empresa.seguros.exception.ForbiddenOperationException;
import com.empresa.seguros.exception.ResourceNotFoundException;
import com.empresa.seguros.mapper.NombreHelper;
import com.empresa.seguros.model.*;
import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.EstadoOperativo;
import com.empresa.seguros.model.enums.Rol;
import com.empresa.seguros.model.enums.TipoFormulario;
import com.empresa.seguros.model.enums.TipoPoliza;
import com.empresa.seguros.repository.EmpleadoRepository;
import com.empresa.seguros.repository.FormularioRepository;
import com.empresa.seguros.repository.spec.FormularioSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Reglas de negocio clave (seccion 3 de la documentacion):
 * - Antes de habilitar un formulario, verificar que exista una Poliza del tipoPoliza
 *   correspondiente, vigente = true y fechaFin >= hoy.
 * - Para "Aviso de salida didactica": exigir ademas que el cliente sea ClienteEmpresa
 *   con esColegio = true y que tenga poliza de RESPONSABILIDAD_CIVIL vigente.
 */
@Service
@RequiredArgsConstructor
public class FormularioService {

    private final FormularioRepository formularioRepository;
    private final ClienteService clienteService;
    private final PolizaService polizaService;
    private final EmpleadoRepository empleadoRepository;
    private final HistorialFormularioService historialFormularioService;

    // =========================================================================
    // Disponibilidad (que formularios puede completar el cliente hoy)
    // =========================================================================

    public List<FormularioDisponibleResponse> disponibles(Long clienteId) {
        Cliente cliente = clienteService.buscar(clienteId);
        return Arrays.stream(TipoFormulario.values())
                .map(tipo -> evaluarDisponibilidad(cliente, tipo))
                .toList();
    }

    private FormularioDisponibleResponse evaluarDisponibilidad(Cliente cliente, TipoFormulario tipo) {
        if (tipo == TipoFormulario.SALIDA_DIDACTICA) {
            if (!(cliente instanceof ClienteEmpresa empresa) || !empresa.isEsColegio()) {
                return deshabilitado(tipo, "Disponible solo para clientes Empresa marcados como colegio");
            }
            Poliza rc = polizaService.buscarVigentePorTipo(cliente.getId(), TipoPoliza.RESPONSABILIDAD_CIVIL);
            if (rc == null) {
                return deshabilitado(tipo, "Requiere una poliza de Responsabilidad Civil vigente");
            }
            return habilitado(tipo);
        }

        TipoPoliza tipoPoliza = mapTipoPoliza(tipo);
        Poliza poliza = polizaService.buscarVigentePorTipo(cliente.getId(), tipoPoliza);
        if (poliza == null) {
            return deshabilitado(tipo, "Requiere una poliza de tipo " + tipoPoliza + " vigente");
        }
        return habilitado(tipo);
    }

    private FormularioDisponibleResponse habilitado(TipoFormulario tipo) {
        return FormularioDisponibleResponse.builder().tipoFormulario(tipo).habilitado(true).motivo(null).build();
    }

    private FormularioDisponibleResponse deshabilitado(TipoFormulario tipo, String motivo) {
        return FormularioDisponibleResponse.builder().tipoFormulario(tipo).habilitado(false).motivo(motivo).build();
    }

    private TipoPoliza mapTipoPoliza(TipoFormulario tipo) {
        return switch (tipo) {
            case AUTOMOTORES -> TipoPoliza.AUTOMOTORES;
            case INCENDIO -> TipoPoliza.INCENDIO;
            case CRISTALES -> TipoPoliza.CRISTALES;
            case RESPONSABILIDAD_CIVIL, SALIDA_DIDACTICA -> TipoPoliza.RESPONSABILIDAD_CIVIL;
        };
    }

    // =========================================================================
    // Creacion (el cliente envia el formulario)
    // =========================================================================

    @Transactional
    public FormularioResponse crear(FormularioRequest request, Usuario solicitante) {
        if (solicitante.getRol() == Rol.CLIENTE && !solicitante.getId().equals(request.getClienteId())) {
            throw new ForbiddenOperationException("No podes enviar un formulario en nombre de otro cliente");
        }

        Cliente cliente = clienteService.buscar(request.getClienteId());
        Formulario formulario = construirEntidad(request, cliente);
        formulario.setCliente(cliente);
        formulario.setTipoFormulario(request.getTipoFormulario());
        formulario.setFechaSiniestro(request.getFechaSiniestro());
        formulario.setHoraSiniestro(request.getHoraSiniestro());
        formulario.setProvincia(request.getProvincia());
        formulario.setLocalidad(request.getLocalidad());
        formulario.setDireccion(request.getDireccion());
        formulario.setDetalleHecho(request.getDetalleHecho());
        formulario.setEstadoLectura(EstadoLectura.NO_LEIDO);

        Formulario guardado = formularioRepository.save(formulario);
        historialFormularioService.registrar(guardado, solicitante, NombreHelper.nombreCliente(cliente) + " envio la denuncia");
        return toResponse(guardado);
    }

    private Formulario construirEntidad(FormularioRequest request, Cliente cliente) {
        TipoFormulario tipo = request.getTipoFormulario();
        Poliza poliza = resolverPolizaYValidarHabilitacion(request, cliente, tipo);

        Formulario formulario = switch (tipo) {
            case AUTOMOTORES -> construirAutomotores(request, poliza);
            case INCENDIO -> construirIncendio(request);
            case CRISTALES -> construirCristales(request);
            case RESPONSABILIDAD_CIVIL -> construirResponsabilidadCivil(request);
            case SALIDA_DIDACTICA -> construirSalidaDidactica(request);
        };
        formulario.setPoliza(poliza);
        return formulario;
    }

    private Poliza resolverPolizaYValidarHabilitacion(FormularioRequest request, Cliente cliente, TipoFormulario tipo) {
        if (tipo == TipoFormulario.SALIDA_DIDACTICA) {
            if (!(cliente instanceof ClienteEmpresa empresa) || !empresa.isEsColegio()) {
                throw new BusinessRuleException("El formulario de Salida didactica solo esta habilitado para clientes Empresa que son colegio");
            }
            Poliza rc = polizaService.buscarVigentePorTipo(cliente.getId(), TipoPoliza.RESPONSABILIDAD_CIVIL);
            if (rc == null) {
                throw new BusinessRuleException("El cliente no posee una poliza de Responsabilidad Civil vigente");
            }
            return rc;
        }

        if (tipo == TipoFormulario.AUTOMOTORES) {
            if (request.getPatente() == null || request.getPatente().isBlank()) {
                throw new BusinessRuleException("Debe indicar la patente para el formulario de Automotores");
            }
            Poliza poliza = polizaService.buscarVigentePorPatente(cliente.getId(), request.getPatente());
            if (poliza == null) {
                throw new BusinessRuleException("No se encontro una poliza de Automotores vigente para esa patente");
            }
            return poliza;
        }

        TipoPoliza tipoPoliza = mapTipoPoliza(tipo);
        Poliza poliza = polizaService.buscarVigentePorTipo(cliente.getId(), tipoPoliza);
        if (poliza == null) {
            throw new BusinessRuleException("El cliente no posee una poliza de tipo " + tipoPoliza + " vigente");
        }
        return poliza;
    }

    private FormularioAutomotores construirAutomotores(FormularioRequest r, Poliza poliza) {
        FormularioAutomotores f = new FormularioAutomotores();
        f.setPatente(r.getPatente());
        // Titular se adjunta automaticamente en base a la poliza/patente (no se le pide al cliente)
        f.setNombreTitularPoliza(poliza.getTitularNombre());
        f.setDocumentoTitularPoliza(poliza.getTitularDni());
        f.setTipoDocumento(r.getTipoDocumento());
        f.setTipoLugar(r.getTipoLugar());
        f.setTipoSiniestro(r.getTipoSiniestro());
        f.setCausaSiniestro(r.getCausaSiniestro());
        f.setDestruccionTotalPosible(r.getDestruccionTotalPosible());
        f.setMagnitudDano(r.getMagnitudDano());
        f.setVehiculoCircula(r.getVehiculoCircula());
        f.setDetalleDanos(r.getDetalleDanos());
        f.setPartesAfectadas(r.getPartesAfectadas());
        f.setEstadoTiempo(r.getEstadoTiempo());
        f.setTipoSenalizacion(r.getTipoSenalizacion());
        f.setEstadoSenalizacion(r.getEstadoSenalizacion());
        f.setTipoCalzada(r.getTipoCalzada());
        f.setEstadoCalzada(r.getEstadoCalzada());
        f.setActaPolicial(r.getActaPolicial());
        f.setNumeroActa(r.getNumeroActa());
        f.setComisaria(r.getComisaria());
        f.setSecretaria(r.getSecretaria());
        f.setCantidadTerceros(r.getCantidadTerceros());
        f.setTitularConducia(r.getTitularConducia());
        f.setTitularDenuncia(r.getTitularDenuncia());
        f.setContacto(r.getContacto());
        f.setTelefonoContacto(r.getTelefonoContacto());
        f.setTieneDatosTercero(Boolean.TRUE.equals(r.getTieneDatosTercero()));
        if (f.isTieneDatosTercero()) {
            f.setTercTipo(r.getTercTipo());
            f.setTercApellidoNombre(r.getTercApellidoNombre());
            f.setTercTipoDocumento(r.getTercTipoDocumento());
            f.setTercNumeroDocumento(r.getTercNumeroDocumento());
            f.setTercSexo(r.getTercSexo());
            f.setTercTelefono(r.getTercTelefono());
            f.setTercCorreo(r.getTercCorreo());
            f.setTercCodigoPostal(r.getTercCodigoPostal());
            f.setTercProvincia(r.getTercProvincia());
            f.setTercLocalidad(r.getTercLocalidad());
            f.setTercVehiculoMarca(r.getTercVehiculoMarca());
            f.setTercVehiculoAnio(r.getTercVehiculoAnio());
            f.setTercVehiculoPatente(r.getTercVehiculoPatente());
            f.setTercVehiculoTipo(r.getTercVehiculoTipo());
            f.setTercUsoVehiculo(r.getTercUsoVehiculo());
            f.setTercNroChasisMotor(r.getTercNroChasisMotor());
            f.setTercCompaniaSeguro(r.getTercCompaniaSeguro());
            f.setTercDescripcionDanos(r.getTercDescripcionDanos());
        }
        return f;
    }

    private FormularioIncendio construirIncendio(FormularioRequest r) {
        FormularioIncendio f = new FormularioIncendio();
        f.setCausaSiniestro(r.getCausaSiniestro());
        return f;
    }

    private FormularioCristales construirCristales(FormularioRequest r) {
        FormularioCristales f = new FormularioCristales();
        f.setCausaSiniestro(r.getCausaSiniestro());
        f.setRepuestoPor(r.getRepuestoPor());
        return f;
    }

    private FormularioResponsabilidadCivil construirResponsabilidadCivil(FormularioRequest r) {
        FormularioResponsabilidadCivil f = new FormularioResponsabilidadCivil();
        f.setCausaSiniestro(r.getCausaSiniestro());
        if ("danios_lesiones".equalsIgnoreCase(r.getCausaSiniestro()) || "daños_lesiones".equalsIgnoreCase(r.getCausaSiniestro())) {
            f.setNombreAlumno(r.getNombreAlumno());
            f.setFechaNacimientoAlumno(r.getFechaNacimientoAlumno());
            f.setDniAlumno(r.getDniAlumno());
            f.setGradoAnio(r.getGradoAnio());
            f.setFechaAccidente(r.getFechaAccidente());
            f.setCausaAccidente(r.getCausaAccidente());
            f.setLugarAccidente(r.getLugarAccidente());
            f.setConsecuenciasAccidente(r.getConsecuenciasAccidente());
        }
        return f;
    }

    private FormularioSalidaDidactica construirSalidaDidactica(FormularioRequest r) {
        FormularioSalidaDidactica f = new FormularioSalidaDidactica();
        f.setHoraInicio(r.getHoraInicio());
        f.setHoraFin(r.getHoraFin());
        f.setNombreLugar(r.getNombreLugar());
        f.setCantidadAlumnos(r.getCantidadAlumnos() != null ? r.getCantidadAlumnos() : 0);
        f.setCantidadDocentes(r.getCantidadDocentes() != null ? r.getCantidadDocentes() : 0);
        f.setObservaciones(r.getObservaciones());
        f.setResponsableNombreCargo(r.getResponsableNombreCargo());
        return f;
    }

    // =========================================================================
    // Bandeja tipo Gmail (Empleado / Admin) - seccion 5
    // =========================================================================

    /**
     * Bandeja paginada con filtros resueltos en backend (secciones 11 y 12 del informe): antes
     * `Bandeja.jsx` traia la lista completa por estado de lectura y filtraba con `.filter()` en
     * React por cliente/tipo/fecha.
     */
    @Transactional(readOnly = true)
    public Page<FormularioResumenResponse> bandeja(EstadoLectura estado, EstadoOperativo estadoOperativo,
                                                     TipoFormulario tipo, String cliente,
                                                     LocalDate desde, LocalDate hasta, Pageable pageable) {
        Specification<Formulario> spec = Specification.<Formulario>unrestricted()
                .and(FormularioSpecifications.estadoLectura(estado))
                .and(FormularioSpecifications.estadoOperativo(estadoOperativo))
                .and(FormularioSpecifications.tipoFormulario(tipo))
                .and(FormularioSpecifications.clienteTexto(cliente))
                .and(FormularioSpecifications.desde(desde != null ? desde.atStartOfDay() : null))
                .and(FormularioSpecifications.hasta(hasta != null ? hasta.atTime(23, 59, 59) : null));
        return formularioRepository.findAll(spec, pageable).map(this::toResumen);
    }

    @Transactional
    public FormularioResponse obtenerYMarcarLeido(Long id, Usuario solicitante) {
        Formulario formulario = buscar(id);
        validarAcceso(formulario, solicitante);
        if (formulario.getEstadoLectura() == EstadoLectura.NO_LEIDO) {
            formulario.marcarLeido(solicitante);
            formularioRepository.save(formulario);
            historialFormularioService.registrar(formulario, solicitante, solicitante.getEmail() + " abrio la denuncia");
        }
        return toResponse(formulario);
    }

    @Transactional
    public FormularioResponse marcarNoLeido(Long id) {
        Formulario formulario = buscar(id);
        formulario.marcarNoLeido();
        return toResponse(formularioRepository.save(formulario));
    }

    @Transactional
    public FormularioResponse marcarRevision(Long id) {
        Formulario formulario = buscar(id);
        formulario.marcarRevision();
        return toResponse(formularioRepository.save(formulario));
    }

    /** Cierra la revision de una denuncia EN_REVISION y la manda a la bandeja de Leidos. */
    @Transactional
    public FormularioResponse finalizarRevision(Long id, Usuario solicitante) {
        Formulario formulario = buscar(id);
        formulario.marcarLeido(solicitante);
        return toResponse(formularioRepository.save(formulario));
    }

    // =========================================================================
    // Workflow operativo: estado, responsable, documentacion, cierre (Fase 2 del informe)
    // =========================================================================

    @Transactional
    public FormularioResponse cambiarEstado(Long id, EstadoOperativo nuevoEstado, String nota, Usuario actor) {
        Formulario formulario = buscar(id);
        formulario.setEstadoOperativo(nuevoEstado);
        formulario.setFechaUltimoCambioEstado(LocalDateTime.now());
        Formulario guardado = formularioRepository.save(formulario);

        String descripcion = actor.getEmail() + " cambio el estado a " + nuevoEstado;
        if (nota != null && !nota.isBlank()) {
            descripcion += ": " + nota;
        }
        historialFormularioService.registrar(guardado, actor, descripcion);
        return toResponse(guardado);
    }

    @Transactional
    public FormularioResponse asignarResponsable(Long id, Long empleadoId, Usuario actor) {
        Formulario formulario = buscar(id);

        String descripcion;
        if (empleadoId == null) {
            formulario.setResponsable(null);
            descripcion = actor.getEmail() + " quito el responsable asignado";
        } else {
            Empleado empleado = empleadoRepository.findById(empleadoId)
                    .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado: " + empleadoId));
            formulario.setResponsable(empleado);
            descripcion = actor.getEmail() + " asigno el caso a " + empleado.getEmail();
        }

        Formulario guardado = formularioRepository.save(formulario);
        historialFormularioService.registrar(guardado, actor, descripcion);
        return toResponse(guardado);
    }

    @Transactional
    public FormularioResponse solicitarDocumentacion(Long id, String mensaje, Usuario actor) {
        Formulario formulario = buscar(id);
        formulario.setEstadoOperativo(EstadoOperativo.DOCUMENTACION_SOLICITADA);
        formulario.setFechaUltimoCambioEstado(LocalDateTime.now());
        Formulario guardado = formularioRepository.save(formulario);

        String descripcion = actor.getEmail() + " solicito documentacion adicional";
        if (mensaje != null && !mensaje.isBlank()) {
            descripcion += ": " + mensaje;
        }
        historialFormularioService.registrar(guardado, actor, descripcion);
        return toResponse(guardado);
    }

    @Transactional
    public FormularioResponse cerrar(Long id, EstadoOperativo resultado, String motivo, Usuario actor) {
        if (resultado != EstadoOperativo.RESUELTO && resultado != EstadoOperativo.RECHAZADO) {
            throw new BusinessRuleException("El resultado del cierre debe ser RESUELTO o RECHAZADO");
        }

        Formulario formulario = buscar(id);
        formulario.setEstadoOperativo(resultado);
        formulario.setFechaUltimoCambioEstado(LocalDateTime.now());
        formulario.setMotivoCierre(motivo);
        Formulario guardado = formularioRepository.save(formulario);

        String descripcion = actor.getEmail() + " cerro el siniestro como " + resultado;
        if (motivo != null && !motivo.isBlank()) {
            descripcion += ": " + motivo;
        }
        historialFormularioService.registrar(guardado, actor, descripcion);
        return toResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<HistorialFormularioResponse> historial(Long id, Usuario solicitante) {
        Formulario formulario = buscar(id);
        validarAcceso(formulario, solicitante);
        return historialFormularioService.listar(formulario.getId());
    }

    @Transactional(readOnly = true)
    public List<FormularioResumenResponse> listarPorCliente(Long clienteId, Usuario solicitante) {
        if (solicitante.getRol() == Rol.CLIENTE && !solicitante.getId().equals(clienteId)) {
            throw new ForbiddenOperationException("No podes ver los formularios de otro cliente");
        }
        return formularioRepository.findByClienteId(clienteId).stream().map(this::toResumen).toList();
    }

    @Transactional(readOnly = true)
    public FormularioResponse obtener(Long id, Usuario solicitante) {
        Formulario formulario = buscar(id);
        validarAcceso(formulario, solicitante);
        return toResponse(formulario);
    }

    private void validarAcceso(Formulario formulario, Usuario solicitante) {
        if (solicitante.getRol() == Rol.CLIENTE && !solicitante.getId().equals(formulario.getCliente().getId())) {
            throw new ForbiddenOperationException("No podes acceder a un formulario de otro cliente");
        }
    }

    private Formulario buscar(Long id) {
        return formularioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Formulario no encontrado: " + id));
    }

    // =========================================================================
    // Mapeo a DTO
    // =========================================================================

    private FormularioResumenResponse toResumen(Formulario f) {
        return FormularioResumenResponse.builder()
                .id(f.getId())
                .tipoFormulario(f.getTipoFormulario())
                .clienteId(f.getCliente().getId())
                .clienteNombre(NombreHelper.nombreCliente(f.getCliente()))
                .fechaEnvio(f.getFechaEnvio())
                .estadoLectura(f.getEstadoLectura())
                .leidoPorNombre(f.getLeidoPor() != null ? f.getLeidoPor().getEmail() : null)
                .fechaLectura(f.getFechaLectura())
                .provincia(f.getProvincia())
                .localidad(f.getLocalidad())
                .estadoOperativo(f.getEstadoOperativo())
                .responsableId(f.getResponsable() != null ? f.getResponsable().getId() : null)
                .responsableNombre(f.getResponsable() != null ? f.getResponsable().getEmail() : null)
                .build();
    }

    public FormularioResponse toResponse(Formulario f) {
        FormularioResponse.FormularioResponseBuilder b = FormularioResponse.builder()
                .id(f.getId())
                .tipoFormulario(f.getTipoFormulario())
                .clienteId(f.getCliente().getId())
                .clienteNombre(NombreHelper.nombreCliente(f.getCliente()))
                .polizaId(f.getPoliza() != null ? f.getPoliza().getId() : null)
                .numeroPoliza(f.getPoliza() != null ? f.getPoliza().getNumeroPoliza() : null)
                .fechaSiniestro(f.getFechaSiniestro())
                .horaSiniestro(f.getHoraSiniestro())
                .fechaEnvio(f.getFechaEnvio())
                .provincia(f.getProvincia())
                .localidad(f.getLocalidad())
                .direccion(f.getDireccion())
                .detalleHecho(f.getDetalleHecho())
                .estadoLectura(f.getEstadoLectura())
                .leidoPorId(f.getLeidoPor() != null ? f.getLeidoPor().getId() : null)
                .leidoPorNombre(f.getLeidoPor() != null ? f.getLeidoPor().getEmail() : null)
                .fechaLectura(f.getFechaLectura())
                .estadoOperativo(f.getEstadoOperativo())
                .responsableId(f.getResponsable() != null ? f.getResponsable().getId() : null)
                .responsableNombre(f.getResponsable() != null ? f.getResponsable().getEmail() : null)
                .fechaUltimoCambioEstado(f.getFechaUltimoCambioEstado())
                .motivoCierre(f.getMotivoCierre());

        if (f instanceof FormularioAutomotores a) {
            b.patente(a.getPatente()).nombreTitularPoliza(a.getNombreTitularPoliza())
                    .documentoTitularPoliza(a.getDocumentoTitularPoliza()).tipoDocumento(a.getTipoDocumento())
                    .tipoLugar(a.getTipoLugar()).tipoSiniestro(a.getTipoSiniestro())
                    .causaSiniestro(a.getCausaSiniestro()).destruccionTotalPosible(a.getDestruccionTotalPosible())
                    .magnitudDano(a.getMagnitudDano()).vehiculoCircula(a.getVehiculoCircula())
                    .detalleDanos(a.getDetalleDanos()).partesAfectadas(a.getPartesAfectadas())
                    .estadoTiempo(a.getEstadoTiempo()).tipoSenalizacion(a.getTipoSenalizacion())
                    .estadoSenalizacion(a.getEstadoSenalizacion()).tipoCalzada(a.getTipoCalzada())
                    .estadoCalzada(a.getEstadoCalzada()).actaPolicial(a.getActaPolicial())
                    .numeroActa(a.getNumeroActa()).comisaria(a.getComisaria()).secretaria(a.getSecretaria())
                    .cantidadTerceros(a.getCantidadTerceros()).titularConducia(a.getTitularConducia())
                    .titularDenuncia(a.getTitularDenuncia()).contacto(a.getContacto())
                    .telefonoContacto(a.getTelefonoContacto()).tieneDatosTercero(a.isTieneDatosTercero())
                    .tercTipo(a.getTercTipo()).tercApellidoNombre(a.getTercApellidoNombre())
                    .tercTipoDocumento(a.getTercTipoDocumento()).tercNumeroDocumento(a.getTercNumeroDocumento())
                    .tercSexo(a.getTercSexo()).tercTelefono(a.getTercTelefono()).tercCorreo(a.getTercCorreo())
                    .tercCodigoPostal(a.getTercCodigoPostal()).tercProvincia(a.getTercProvincia())
                    .tercLocalidad(a.getTercLocalidad()).tercVehiculoMarca(a.getTercVehiculoMarca())
                    .tercVehiculoAnio(a.getTercVehiculoAnio()).tercVehiculoPatente(a.getTercVehiculoPatente())
                    .tercVehiculoTipo(a.getTercVehiculoTipo()).tercUsoVehiculo(a.getTercUsoVehiculo())
                    .tercNroChasisMotor(a.getTercNroChasisMotor()).tercCompaniaSeguro(a.getTercCompaniaSeguro())
                    .tercDescripcionDanos(a.getTercDescripcionDanos());
        } else if (f instanceof FormularioIncendio i) {
            b.causaSiniestro(i.getCausaSiniestro());
        } else if (f instanceof FormularioCristales c) {
            b.causaSiniestro(c.getCausaSiniestro()).repuestoPor(c.getRepuestoPor());
        } else if (f instanceof FormularioResponsabilidadCivil rc) {
            b.causaSiniestro(rc.getCausaSiniestro()).nombreAlumno(rc.getNombreAlumno())
                    .fechaNacimientoAlumno(rc.getFechaNacimientoAlumno()).dniAlumno(rc.getDniAlumno())
                    .gradoAnio(rc.getGradoAnio()).fechaAccidente(rc.getFechaAccidente())
                    .causaAccidente(rc.getCausaAccidente()).lugarAccidente(rc.getLugarAccidente())
                    .consecuenciasAccidente(rc.getConsecuenciasAccidente());
        } else if (f instanceof FormularioSalidaDidactica s) {
            b.horaInicio(s.getHoraInicio()).horaFin(s.getHoraFin())
                    .nombreLugar(s.getNombreLugar())
                    .cantidadAlumnos(s.getCantidadAlumnos()).cantidadDocentes(s.getCantidadDocentes())
                    .observaciones(s.getObservaciones()).responsableNombreCargo(s.getResponsableNombreCargo());
        }

        return b.build();
    }
}
