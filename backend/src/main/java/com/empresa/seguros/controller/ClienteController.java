package com.empresa.seguros.controller;

import com.empresa.seguros.dto.cliente.ClienteRequest;
import com.empresa.seguros.dto.cliente.ClienteResponse;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.service.AuditoriaService;
import com.empresa.seguros.service.ClienteService;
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
 * Alta de Cliente: la hace Empleado o Admin (POST /api/clientes) — el cliente
 * nunca se auto-registra (seccion 6). Listado/edicion: Empleado o Admin.
 */
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@Tag(name = "Clientes")
public class ClienteController {

    private final ClienteService clienteService;
    private final AuditoriaService auditoriaService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Crea un Cliente Persona o Empresa (Empleado o Admin)")
    public ResponseEntity<ClienteResponse> crear(@Valid @RequestBody ClienteRequest request,
                                                  @AuthenticationPrincipal Usuario usuario,
                                                  HttpServletRequest httpRequest) {
        ClienteResponse creado = clienteService.crear(request);
        auditoriaService.registrar(usuario, "CREAR_CLIENTE", "CLIENTE", creado.getId(), creado.getEmail(), httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Listado completo de clientes (filtro/orden se resuelven en el frontend)")
    public ResponseEntity<List<ClienteResponse>> listar() {
        return ResponseEntity.ok(clienteService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO') or (hasRole('CLIENTE') and #id == authentication.principal.id)")
    public ResponseEntity<ClienteResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.obtener(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public ResponseEntity<ClienteResponse> actualizar(@PathVariable Long id, @RequestBody ClienteRequest request,
                                                       @AuthenticationPrincipal Usuario usuario,
                                                       HttpServletRequest httpRequest) {
        ClienteResponse actualizado = clienteService.actualizar(id, request);
        auditoriaService.registrar(usuario, "ACTUALIZAR_CLIENTE", "CLIENTE", id, null, httpRequest);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Desactiva un Cliente (baja logica)")
    public ResponseEntity<Void> desactivar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario,
                                            HttpServletRequest httpRequest) {
        clienteService.desactivar(id);
        auditoriaService.registrar(usuario, "DESACTIVAR_CLIENTE", "CLIENTE", id, null, httpRequest);
        return ResponseEntity.noContent().build();
    }
}
