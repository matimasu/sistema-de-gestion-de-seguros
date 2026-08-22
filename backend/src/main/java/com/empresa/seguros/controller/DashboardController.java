package com.empresa.seguros.controller;

import com.empresa.seguros.dto.dashboard.DashboardEmpleadoResponse;
import com.empresa.seguros.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/empleado")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    @Operation(summary = "Indicadores del dashboard de Empleado/Admin (seccion 35 del informe)")
    public ResponseEntity<DashboardEmpleadoResponse> empleado() {
        return ResponseEntity.ok(dashboardService.resumenEmpleado());
    }
}
