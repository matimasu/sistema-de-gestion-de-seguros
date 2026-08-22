package com.empresa.seguros.controller;

import com.empresa.seguros.dto.archivo.ArchivoAdjuntoResponse;
import com.empresa.seguros.dto.formulario.AsignarResponsableRequest;
import com.empresa.seguros.dto.formulario.CambiarEstadoRequest;
import com.empresa.seguros.dto.formulario.CerrarFormularioRequest;
import com.empresa.seguros.dto.formulario.FormularioDisponibleResponse;
import com.empresa.seguros.dto.formulario.FormularioRequest;
import com.empresa.seguros.dto.formulario.FormularioResponse;
import com.empresa.seguros.dto.formulario.FormularioResumenResponse;
import com.empresa.seguros.dto.formulario.HistorialFormularioResponse;
import com.empresa.seguros.dto.formulario.SolicitarDocumentacionRequest;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.EstadoOperativo;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import com.empresa.seguros.model.enums.TipoFormulario;
import com.empresa.seguros.service.ArchivoAdjuntoService;
import com.empresa.seguros.service.AuditoriaService;
import com.empresa.seguros.service.FormularioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/formularios")
@RequiredArgsConstructor
@Tag(name = "Formularios de siniestro")
public class FormularioController {

    private final FormularioService formularioService;
    private final ArchivoAdjuntoService archivoAdjuntoService;
    private final AuditoriaService auditoriaService;

    // ---- Cliente ----

    @GetMapping("/disponibles/{clienteId}")
    @Operation(summary = "Que formularios puede completar el cliente hoy, segun sus polizas vigentes (seccion 3)")
    public ResponseEntity<List<FormularioDisponibleResponse>> disponibles(@PathVariable Long clienteId,
                                                                            @AuthenticationPrincipal Usuario usuario) {
        validarClientePropioOStaff(clienteId, usuario);
        return ResponseEntity.ok(formularioService.disponibles(clienteId));
    }

    @PostMapping
    @Operation(summary = "Envia un formulario de siniestro (Cliente, o Empleado/Admin en su nombre)")
    public ResponseEntity<FormularioResponse> crear(@Valid @RequestBody FormularioRequest request,
                                                      @AuthenticationPrincipal Usuario usuario,
                                                      HttpServletRequest httpRequest) {
        FormularioResponse creado = formularioService.crear(request, usuario);
        auditoriaService.registrar(usuario, "CREAR_FORMULARIO", "FORMULARIO", creado.getId(),
                "Tipo " + creado.getTipoFormulario(), httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PostMapping("/{id}/archivos")
    @Operation(summary = "Adjunta un archivo (opcional) a un formulario ya enviado")
    public ResponseEntity<ArchivoAdjuntoResponse> subirArchivo(@PathVariable Long id,
                                                                 @RequestParam("file") MultipartFile file,
                                                                 @AuthenticationPrincipal Usuario usuario) {
        formularioService.obtener(id, usuario); // valida acceso
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(archivoAdjuntoService.subir(file, TipoEntidadArchivo.FORMULARIO, id, usuario));
    }

    @GetMapping("/{id}/archivos")
    public ResponseEntity<List<ArchivoAdjuntoResponse>> listarArchivos(@PathVariable Long id,
                                                                         @AuthenticationPrincipal Usuario usuario) {
        formularioService.obtener(id, usuario);
        return ResponseEntity.ok(archivoAdjuntoService.listarPorEntidad(TipoEntidadArchivo.FORMULARIO, id));
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Historial de formularios (denuncias) enviados por un cliente")
    public ResponseEntity<List<FormularioResumenResponse>> listarPorCliente(@PathVariable Long clienteId,
                                                                              @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(formularioService.listarPorCliente(clienteId, usuario));
    }

    @GetMapping("/mis-formularios")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Atajo para que el propio Cliente vea su historial de denuncias sin pasar su id")
    public ResponseEntity<List<FormularioResumenResponse>> misFormularios(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(formularioService.listarPorCliente(usuario.getId(), usuario));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un formulario. Si el que consulta es Empleado/Admin y estaba NO_LEIDO, pasa a LEIDO")
    public ResponseEntity<FormularioResponse> obtener(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        boolean esStaff = usuario.getRol().name().equals("ADMINISTRADOR") || usuario.getRol().name().equals("EMPLEADO");
        if (esStaff) {
            return ResponseEntity.ok(formularioService.obtenerYMarcarLeido(id, usuario));
        }
        return ResponseEntity.ok(formularioService.obtener(id, usuario));
    }

    // ---- Bandeja tipo Gmail (Empleado / Admin) - seccion 5 ----

    @GetMapping("/bandeja")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Bandeja principal: NO_LEIDO, paginada y con filtros resueltos en backend (secciones 11 y 12)")
    public ResponseEntity<Page<FormularioResumenResponse>> bandejaPrincipal(
            @RequestParam(required = false) EstadoOperativo estadoOperativo,
            @RequestParam(required = false) TipoFormulario tipo,
            @RequestParam(required = false) String cliente,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @PageableDefault(size = 25, sort = "fechaEnvio", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(formularioService.bandeja(EstadoLectura.NO_LEIDO, estadoOperativo, tipo, cliente, desde, hasta, pageable));
    }

    @GetMapping("/leidos")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public ResponseEntity<Page<FormularioResumenResponse>> leidos(
            @RequestParam(required = false) EstadoOperativo estadoOperativo,
            @RequestParam(required = false) TipoFormulario tipo,
            @RequestParam(required = false) String cliente,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @PageableDefault(size = 25, sort = "fechaEnvio", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(formularioService.bandeja(EstadoLectura.LEIDO, estadoOperativo, tipo, cliente, desde, hasta, pageable));
    }

    @GetMapping("/en-revision")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public ResponseEntity<Page<FormularioResumenResponse>> enRevision(
            @RequestParam(required = false) EstadoOperativo estadoOperativo,
            @RequestParam(required = false) TipoFormulario tipo,
            @RequestParam(required = false) String cliente,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @PageableDefault(size = 25, sort = "fechaEnvio", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(formularioService.bandeja(EstadoLectura.EN_REVISION, estadoOperativo, tipo, cliente, desde, hasta, pageable));
    }

    @GetMapping("/por-estado-operativo")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Bandeja filtrada por estado operativo, sin restringir el estado de lectura " +
            "(pestañas de En análisis / Documentación solicitada / Rechazados / Resueltos)")
    public ResponseEntity<Page<FormularioResumenResponse>> porEstadoOperativo(
            @RequestParam EstadoOperativo estadoOperativo,
            @RequestParam(required = false) TipoFormulario tipo,
            @RequestParam(required = false) String cliente,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @PageableDefault(size = 25, sort = "fechaUltimoCambioEstado", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(formularioService.bandeja(null, estadoOperativo, tipo, cliente, desde, hasta, pageable));
    }

    @PutMapping("/{id}/marcar-no-leido")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public ResponseEntity<FormularioResponse> marcarNoLeido(@PathVariable Long id) {
        return ResponseEntity.ok(formularioService.marcarNoLeido(id));
    }

    @PutMapping("/{id}/marcar-revision")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public ResponseEntity<FormularioResponse> marcarRevision(@PathVariable Long id) {
        return ResponseEntity.ok(formularioService.marcarRevision(id));
    }

    @PutMapping("/{id}/finalizar-revision")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Cierra la revision de una denuncia EN_REVISION y la manda a Leidos")
    public ResponseEntity<FormularioResponse> finalizarRevision(@PathVariable Long id,
                                                                   @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(formularioService.finalizarRevision(id, usuario));
    }

    // ---- Workflow operativo: estado, responsable, documentacion, cierre (Fase 2 del informe) ----

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Cambia el estado operativo del siniestro (independiente del estado de lectura)")
    public ResponseEntity<FormularioResponse> cambiarEstado(@PathVariable Long id,
                                                              @Valid @RequestBody CambiarEstadoRequest request,
                                                              @AuthenticationPrincipal Usuario usuario,
                                                              HttpServletRequest httpRequest) {
        FormularioResponse actualizado = formularioService.cambiarEstado(id, request.getEstadoOperativo(), request.getNota(), usuario);
        auditoriaService.registrar(usuario, "CAMBIAR_ESTADO_FORMULARIO", "FORMULARIO", id,
                "Nuevo estado: " + request.getEstadoOperativo(), httpRequest);
        return ResponseEntity.ok(actualizado);
    }

    @PutMapping("/{id}/responsable")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Asigna (o quita, si empleadoId es null) el responsable del siniestro")
    public ResponseEntity<FormularioResponse> asignarResponsable(@PathVariable Long id,
                                                                    @RequestBody AsignarResponsableRequest request,
                                                                    @AuthenticationPrincipal Usuario usuario,
                                                                    HttpServletRequest httpRequest) {
        FormularioResponse actualizado = formularioService.asignarResponsable(id, request.getEmpleadoId(), usuario);
        auditoriaService.registrar(usuario, "ASIGNAR_RESPONSABLE_FORMULARIO", "FORMULARIO", id,
                "Responsable: " + request.getEmpleadoId(), httpRequest);
        return ResponseEntity.ok(actualizado);
    }

    @PutMapping("/{id}/solicitar-documentacion")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Marca el siniestro como esperando documentacion adicional del cliente")
    public ResponseEntity<FormularioResponse> solicitarDocumentacion(@PathVariable Long id,
                                                                        @RequestBody SolicitarDocumentacionRequest request,
                                                                        @AuthenticationPrincipal Usuario usuario,
                                                                        HttpServletRequest httpRequest) {
        FormularioResponse actualizado = formularioService.solicitarDocumentacion(id, request.getMensaje(), usuario);
        auditoriaService.registrar(usuario, "SOLICITAR_DOCUMENTACION", "FORMULARIO", id, request.getMensaje(), httpRequest);
        return ResponseEntity.ok(actualizado);
    }

    @PutMapping("/{id}/cerrar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Cierra el siniestro como RESUELTO o RECHAZADO")
    public ResponseEntity<FormularioResponse> cerrar(@PathVariable Long id,
                                                       @Valid @RequestBody CerrarFormularioRequest request,
                                                       @AuthenticationPrincipal Usuario usuario,
                                                       HttpServletRequest httpRequest) {
        FormularioResponse actualizado = formularioService.cerrar(id, request.getResultado(), request.getMotivo(), usuario);
        auditoriaService.registrar(usuario, "CERRAR_FORMULARIO", "FORMULARIO", id,
                "Resultado: " + request.getResultado(), httpRequest);
        return ResponseEntity.ok(actualizado);
    }

    @GetMapping("/{id}/historial")
    @Operation(summary = "Timeline del siniestro: quien hizo que y cuando (seccion 8 del informe)")
    public ResponseEntity<List<HistorialFormularioResponse>> historial(@PathVariable Long id,
                                                                          @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(formularioService.historial(id, usuario));
    }

    private void validarClientePropioOStaff(Long clienteId, Usuario usuario) {
        boolean esStaff = usuario.getRol().name().equals("ADMINISTRADOR") || usuario.getRol().name().equals("EMPLEADO");
        if (!esStaff && !usuario.getId().equals(clienteId)) {
            throw new AccessDeniedException("No podes acceder a los formularios disponibles de otro cliente");
        }
    }
}
