package com.empresa.seguros.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Indicadores del dashboard de Empleado/Admin (seccion 35 del informe). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardEmpleadoResponse {
    private long nuevos;
    private long enAnalisis;
    private long documentacionSolicitada;
    private long sinLeer;

    /** Siniestros abiertos (no RESUELTO/RECHAZADO) sin cambios de estado en las ultimas 24hs. */
    private long sinActualizar24h;

    private long polizasVencen30;
    private long polizasVencen7;
}
