package com.empresa.seguros.controller;

import com.empresa.seguros.dto.archivo.ArchivoAdjuntoResponse;
import com.empresa.seguros.dto.archivo.ValidarArchivoRequest;
import com.empresa.seguros.exception.ForbiddenOperationException;
import com.empresa.seguros.exception.ResourceNotFoundException;
import com.empresa.seguros.model.ArchivoAdjunto;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.service.ArchivoAccessService;
import com.empresa.seguros.service.ArchivoAdjuntoService;
import com.empresa.seguros.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * La descarga (`/{id}/descargar`) esta disponible para cualquier usuario autenticado que tenga
 * acceso a la poliza/formulario dueño del archivo (verificado por ArchivoAccessService, seccion 3
 * del informe). La validacion y la eliminacion quedan restringidas a Empleado/Admin (seccion 4).
 */
@RestController
@RequestMapping("/api/archivos")
@RequiredArgsConstructor
@Tag(name = "Archivos adjuntos")
public class ArchivoAdjuntoController {

    private final ArchivoAdjuntoService archivoAdjuntoService;
    private final ArchivoAccessService archivoAccessService;
    private final AuditoriaService auditoriaService;

    @GetMapping("/{id}/descargar")
    @Operation(summary = "Descarga un archivo si el usuario tiene acceso a la poliza/formulario al que pertenece")
    public ResponseEntity<Resource> descargar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        ArchivoAdjunto archivo = archivoAdjuntoService.buscar(id);
        if (!archivoAccessService.puedeDescargarArchivo(usuario, archivo)) {
            throw new ForbiddenOperationException("No tenes permisos para descargar este archivo");
        }

        Path ruta = Path.of(archivo.getRutaAlmacenamiento());
        if (!Files.exists(ruta)) {
            throw new ResourceNotFoundException("El archivo ya no esta disponible en el servidor");
        }
        Resource recurso = new FileSystemResource(ruta);
        MediaType contentType = probarContentType(ruta);

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + archivo.getNombreOriginal() + "\"")
                .body(recurso);
    }

    private MediaType probarContentType(Path ruta) {
        try {
            String tipo = Files.probeContentType(ruta);
            return tipo != null ? MediaType.parseMediaType(tipo) : MediaType.APPLICATION_OCTET_STREAM;
        } catch (Exception ex) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    @PutMapping("/{id}/validar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Marca un archivo como revisado/validado por Empleado o Admin")
    public ResponseEntity<ArchivoAdjuntoResponse> validar(@PathVariable Long id,
                                                            @RequestBody ValidarArchivoRequest request,
                                                            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(archivoAdjuntoService.validar(
                id, request.isValidado(), request.getDatosExtraidosJsonCorregido(), usuario));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Elimina un archivo adjunto (solo Empleado/Admin, seccion 4 del informe)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario,
                                          HttpServletRequest httpRequest) {
        archivoAdjuntoService.eliminar(id);
        auditoriaService.registrar(usuario, "ELIMINAR_ARCHIVO", "ARCHIVO_ADJUNTO", id, null, httpRequest);
        return ResponseEntity.noContent().build();
    }
}
