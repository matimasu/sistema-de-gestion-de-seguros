package com.empresa.seguros.dto.estadistica;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * DTO agregable generico para /api/estadisticas. El front arma distintos
 * graficos a partir de este mismo payload (sin necesitar un endpoint por tablero).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadisticasResponse {

    private long totalFormularios;
    private long formulariosNoLeidos;
    private long formulariosLeidos;
    private long formulariosEnRevision;

    /** Cantidad de formularios por tipo de siniestro. */
    private Map<String, Long> formulariosPorTipo;

    /** Cantidad de formularios por periodo (clave = fecha en formato yyyy-MM-dd). */
    private Map<String, Long> formulariosPorFecha;

    /** Ranking de clientes con mas denuncias (top 10). */
    private List<ClienteRankingDTO> rankingClientes;

    /** Tiempo promedio de lectura (minutos) por empleado. */
    private List<TiempoLecturaEmpleadoDTO> tiempoPromedioLecturaPorEmpleado;

    /** Polizas proximas a vencer (dentro de los proximos 30 dias). */
    private List<PolizaPorVencerDTO> polizasProximasAVencer;

    // ---- Seccion 37 del informe ----

    /** Siniestros cuyo estado operativo no es RESUELTO ni RECHAZADO. */
    private long siniestrosAbiertos;

    /** Siniestros RESUELTO o RECHAZADO. */
    private long siniestrosCerrados;

    /** % de siniestros (del total filtrado) que terminaron RESUELTO. */
    private double porcentajeResuelto;

    /** % de siniestros (del total filtrado) que hoy estan esperando documentacion (DOCUMENTACION_SOLICITADA). */
    private double porcentajeDocumentacionSolicitada;

    /** Promedio en minutos entre fechaEnvio y el cierre (RESUELTO/RECHAZADO), solo sobre los cerrados. */
    private double tiempoPromedioResolucionMinutos;

    /** Cantidad de siniestros asignados por empleado (responsable). */
    private List<SiniestroPorEmpleadoDTO> siniestrosPorEmpleado;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ClienteRankingDTO {
        private Long clienteId;
        private String clienteNombre;
        private long cantidadFormularios;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TiempoLecturaEmpleadoDTO {
        private Long empleadoId;
        private String empleadoEmail;
        private double promedioMinutos;
        private long cantidadLeidos;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PolizaPorVencerDTO {
        private Long polizaId;
        private String numeroPoliza;
        private String clienteNombre;
        private String fechaFin;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SiniestroPorEmpleadoDTO {
        private Long empleadoId;
        private String empleadoEmail;
        private long cantidadAsignados;
    }
}
