package com.empresa.seguros.service;

import com.empresa.seguros.dto.dashboard.DashboardEmpleadoResponse;
import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.EstadoOperativo;
import com.empresa.seguros.repository.FormularioRepository;
import com.empresa.seguros.repository.PolizaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Indicadores agregados para el dashboard de Empleado/Admin (seccion 35 del informe). Usa
 * consultas de conteo (no findAll + stream) para no repetir el problema de performance descrito
 * en la seccion 10.
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final List<EstadoOperativo> ESTADOS_CERRADOS = List.of(EstadoOperativo.RESUELTO, EstadoOperativo.RECHAZADO);

    private final FormularioRepository formularioRepository;
    private final PolizaRepository polizaRepository;

    @Transactional(readOnly = true)
    public DashboardEmpleadoResponse resumenEmpleado() {
        LocalDate hoy = LocalDate.now();
        return DashboardEmpleadoResponse.builder()
                .nuevos(formularioRepository.countByEstadoOperativo(EstadoOperativo.NUEVO))
                .enAnalisis(formularioRepository.countByEstadoOperativo(EstadoOperativo.EN_ANALISIS))
                .documentacionSolicitada(formularioRepository.countByEstadoOperativo(EstadoOperativo.DOCUMENTACION_SOLICITADA))
                .sinLeer(formularioRepository.countByEstadoLectura(EstadoLectura.NO_LEIDO))
                .sinActualizar24h(formularioRepository.countByFechaUltimoCambioEstadoBeforeAndEstadoOperativoNotIn(
                        LocalDateTime.now().minusHours(24), ESTADOS_CERRADOS))
                .polizasVencen30(polizaRepository.countByVigenteTrueAndFechaFinBetween(hoy, hoy.plusDays(30)))
                .polizasVencen7(polizaRepository.countByVigenteTrueAndFechaFinBetween(hoy, hoy.plusDays(7)))
                .build();
    }
}
