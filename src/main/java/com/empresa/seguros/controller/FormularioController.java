package com.empresa.seguros.controller;

import com.empresa.seguros.dto.archivo.ArchivoAdjuntoResponse;
import com.empresa.seguros.dto.formulario.FormularioDisponibleResponse;
import com.empresa.seguros.dto.formulario.FormularioRequest;
import com.empresa.seguros.dto.formulario.FormularioResponse;
import com.empresa.seguros.dto.formulario.FormularioResumenResponse;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import com.empresa.seguros.service.ArchivoAdjuntoService;
import com.empresa.seguros.service.FormularioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/formularios")
@RequiredArgsConstructor
@Tag(name = "Formularios de siniestro")
public class FormularioController {

    private final FormularioService formularioService;
    private final ArchivoAdjuntoService archivoAdjuntoService;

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
                                                      @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(formularioService.crear(request, usuario));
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
    @Operation(summary = "Bandeja principal: NO_LEIDO ordenado por fecha_envio ASC")
    public ResponseEntity<List<FormularioResumenResponse>> bandejaPrincipal() {
        return ResponseEntity.ok(formularioService.bandeja(EstadoLectura.NO_LEIDO));
    }

    @GetMapping("/leidos")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public ResponseEntity<List<FormularioResumenResponse>> leidos() {
        return ResponseEntity.ok(formularioService.bandeja(EstadoLectura.LEIDO));
    }

    @GetMapping("/en-revision")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public ResponseEntity<List<FormularioResumenResponse>> enRevision() {
        return ResponseEntity.ok(formularioService.bandeja(EstadoLectura.EN_REVISION));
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

    private void validarClientePropioOStaff(Long clienteId, Usuario usuario) {
        boolean esStaff = usuario.getRol().name().equals("ADMINISTRADOR") || usuario.getRol().name().equals("EMPLEADO");
        if (!esStaff && !usuario.getId().equals(clienteId)) {
            throw new AccessDeniedException("No podes acceder a los formularios disponibles de otro cliente");
        }
    }
}
