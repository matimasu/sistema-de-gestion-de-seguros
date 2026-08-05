package com.empresa.seguros.controller;

import com.empresa.seguros.dto.archivo.ArchivoAdjuntoResponse;
import com.empresa.seguros.dto.archivo.ValidarArchivoRequest;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.service.ArchivoAdjuntoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * La identificacion automatica de a que cliente/poliza corresponde un archivo y la
 * validacion de los datos extraidos las hace el sistema al subir el archivo (ver
 * PolizaController/FormularioController), pero la CONFIRMACION FINAL la hace
 * Empleado o Admin desde esta pantalla de "revisar y validar" (seccion 6).
 */
@RestController
@RequestMapping("/api/archivos")
@RequiredArgsConstructor
@Tag(name = "Archivos adjuntos")
@PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
public class ArchivoAdjuntoController {

    private final ArchivoAdjuntoService archivoAdjuntoService;

    @PutMapping("/{id}/validar")
    @Operation(summary = "Confirmacion final de los datos extraidos automaticamente de un archivo")
    public ResponseEntity<ArchivoAdjuntoResponse> validar(@PathVariable Long id,
                                                            @RequestBody ValidarArchivoRequest request,
                                                            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(archivoAdjuntoService.validar(
                id, request.isValidado(), request.getDatosExtraidosJsonCorregido(), usuario));
    }
}
