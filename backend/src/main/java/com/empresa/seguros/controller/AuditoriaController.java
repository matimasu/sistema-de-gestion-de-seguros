package com.empresa.seguros.controller;

import com.empresa.seguros.dto.auditoria.AuditoriaResponse;
import com.empresa.seguros.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Consulta del registro de auditoria (seccion 9 del informe). Solo Administrador. */
@RestController
@RequestMapping("/api/auditoria")
@RequiredArgsConstructor
@Tag(name = "Auditoria")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    @GetMapping
    @Operation(summary = "Ultimas entradas de auditoria, opcionalmente filtradas por entidad/entidadId")
    public ResponseEntity<List<AuditoriaResponse>> listar(@RequestParam(required = false) String entidad,
                                                            @RequestParam(required = false) Long entidadId) {
        return ResponseEntity.ok(auditoriaService.listar(entidad, entidadId));
    }
}
