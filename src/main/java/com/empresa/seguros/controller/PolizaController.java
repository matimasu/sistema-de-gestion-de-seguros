package com.empresa.seguros.controller;

import com.empresa.seguros.dto.poliza.PolizaRequest;
import com.empresa.seguros.dto.poliza.PolizaResponse;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.service.ArchivoAdjuntoService;
import com.empresa.seguros.service.PolizaService;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import com.empresa.seguros.dto.archivo.ArchivoAdjuntoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/polizas")
@RequiredArgsConstructor
@Tag(name = "Polizas")
public class PolizaController {

    private final PolizaService polizaService;
    private final ArchivoAdjuntoService archivoAdjuntoService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Carga una poliza para un cliente")
    public ResponseEntity<PolizaResponse> crear(@Valid @RequestBody PolizaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(polizaService.crear(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public ResponseEntity<List<PolizaResponse>> listarTodas() {
        return ResponseEntity.ok(polizaService.listarTodas());
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Polizas de un cliente. El propio cliente solo puede ver las suyas (seccion 6)")
    public ResponseEntity<List<PolizaResponse>> listarPorCliente(@PathVariable Long clienteId,
                                                                   @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(polizaService.listarPorCliente(clienteId, usuario));
    }

    @GetMapping("/cliente/{clienteId}/automotores")
    @Operation(summary = "Patentes/polizas de Automotores del cliente, para el desplegable del formulario")
    public ResponseEntity<List<PolizaResponse>> listarAutomotoresPorCliente(@PathVariable Long clienteId,
                                                                              @AuthenticationPrincipal Usuario usuario) {
        polizaService.validarAccesoCliente(clienteId, usuario);
        return ResponseEntity.ok(polizaService.listarPolizasAutomotores(clienteId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle/descarga de una poliza. Solo el cliente titular, Empleado o Admin")
    public ResponseEntity<PolizaResponse> obtener(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(polizaService.obtener(id, usuario));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public ResponseEntity<PolizaResponse> actualizar(@PathVariable Long id, @RequestBody PolizaRequest request) {
        return ResponseEntity.ok(polizaService.actualizar(id, request));
    }

    @PostMapping("/{id}/archivos")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Sube el PDF/adjunto de la poliza (se identifica y extraen datos automaticamente)")
    public ResponseEntity<ArchivoAdjuntoResponse> subirArchivo(@PathVariable Long id,
                                                                 @RequestParam("file") MultipartFile file,
                                                                 @AuthenticationPrincipal Usuario usuario) {
        ArchivoAdjuntoResponse response = archivoAdjuntoService.subir(file, TipoEntidadArchivo.POLIZA, id, usuario);
        polizaService.actualizarRutaArchivo(id, response.getUrl());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/archivos")
    public ResponseEntity<List<ArchivoAdjuntoResponse>> listarArchivos(@PathVariable Long id,
                                                                         @AuthenticationPrincipal Usuario usuario) {
        polizaService.validarAccesoCliente(polizaService.buscar(id).getCliente().getId(), usuario);
        return ResponseEntity.ok(archivoAdjuntoService.listarPorEntidad(TipoEntidadArchivo.POLIZA, id));
    }

    @PostMapping("/recalcular-vigencias")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Recalcula manualmente el flag `vigente` de todas las polizas (tambien corre como job diario)")
    public ResponseEntity<Void> recalcularVigencias() {
        polizaService.recalcularVigencias();
        return ResponseEntity.noContent().build();
    }
}
