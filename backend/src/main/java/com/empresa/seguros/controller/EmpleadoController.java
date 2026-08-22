package com.empresa.seguros.controller;

import com.empresa.seguros.dto.usuario.EmpleadoRequest;
import com.empresa.seguros.dto.usuario.UsuarioResponse;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.service.AuditoriaService;
import com.empresa.seguros.service.EmpleadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Solo el Administrador puede crear/desactivar Empleados (seccion 3 de la documentacion). El
 * listado queda disponible tambien para Empleado: lo necesita para elegir "Responsable" en el
 * workflow de siniestros (Fase 2).
 */
@RestController
@RequestMapping("/api/empleados")
@RequiredArgsConstructor
@Tag(name = "Empleados")
public class EmpleadoController {

    private final EmpleadoService empleadoService;
    private final AuditoriaService auditoriaService;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Crea un Empleado (solo Admin)")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody EmpleadoRequest request,
                                                  @AuthenticationPrincipal Usuario usuario,
                                                  HttpServletRequest httpRequest) {
        UsuarioResponse creado = empleadoService.crear(request);
        auditoriaService.registrar(usuario, "CREAR_EMPLEADO", "EMPLEADO", creado.getId(), creado.getEmail(), httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(empleadoService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public ResponseEntity<UsuarioResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(empleadoService.obtener(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Desactiva un Empleado (baja logica)")
    public ResponseEntity<Void> desactivar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario,
                                            HttpServletRequest httpRequest) {
        empleadoService.desactivar(id);
        auditoriaService.registrar(usuario, "DESACTIVAR_EMPLEADO", "EMPLEADO", id, null, httpRequest);
        return ResponseEntity.noContent().build();
    }
}
