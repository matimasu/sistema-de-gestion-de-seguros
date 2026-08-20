package com.empresa.seguros.controller;

import com.empresa.seguros.dto.usuario.EmpleadoRequest;
import com.empresa.seguros.dto.usuario.UsuarioResponse;
import com.empresa.seguros.service.EmpleadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Solo el Administrador puede crear/gestionar Empleados (seccion 3 de la documentacion). */
@RestController
@RequestMapping("/api/empleados")
@RequiredArgsConstructor
@Tag(name = "Empleados")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class EmpleadoController {

    private final EmpleadoService empleadoService;

    @PostMapping
    @Operation(summary = "Crea un Empleado (solo Admin)")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody EmpleadoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(empleadoService.crear(request));
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(empleadoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(empleadoService.obtener(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactiva un Empleado (baja logica)")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        empleadoService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
