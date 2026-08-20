package com.empresa.seguros.controller;

import com.empresa.seguros.dto.estadistica.EstadisticasResponse;
import com.empresa.seguros.service.EstadisticaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/** Dashboard/estadisticas — solo Admin (seccion 8 de la documentacion). */
@RestController
@RequestMapping("/api/estadisticas")
@RequiredArgsConstructor
@Tag(name = "Estadisticas (Admin)")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class EstadisticaController {

    private final EstadisticaService estadisticaService;

    @GetMapping
    @Operation(summary = "DTO agregable generico: cantidades por tipo/fecha, ranking, tiempos de lectura, polizas por vencer")
    public ResponseEntity<EstadisticasResponse> obtener(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) String tipoSiniestro) {
        return ResponseEntity.ok(estadisticaService.calcular(desde, hasta, clienteId, tipoSiniestro));
    }
}
