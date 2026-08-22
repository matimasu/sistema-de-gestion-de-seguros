package com.empresa.seguros.service;

import com.empresa.seguros.dto.dashboard.DashboardEmpleadoResponse;
import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.EstadoOperativo;
import com.empresa.seguros.repository.FormularioRepository;
import com.empresa.seguros.repository.PolizaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private FormularioRepository formularioRepository;
    @Mock
    private PolizaRepository polizaRepository;

    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        dashboardService = new DashboardService(formularioRepository, polizaRepository);
    }

    @Test
    void resumenEmpleadoArmaElDtoConLosConteosDelRepositorio() {
        when(formularioRepository.countByEstadoOperativo(EstadoOperativo.NUEVO)).thenReturn(4L);
        when(formularioRepository.countByEstadoOperativo(EstadoOperativo.EN_ANALISIS)).thenReturn(2L);
        when(formularioRepository.countByEstadoOperativo(EstadoOperativo.DOCUMENTACION_SOLICITADA)).thenReturn(1L);
        when(formularioRepository.countByEstadoLectura(EstadoLectura.NO_LEIDO)).thenReturn(7L);
        when(formularioRepository.countByFechaUltimoCambioEstadoBeforeAndEstadoOperativoNotIn(
                any(LocalDateTime.class), any())).thenReturn(3L);
        when(polizaRepository.countByVigenteTrueAndFechaFinBetween(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(5L);

        DashboardEmpleadoResponse response = dashboardService.resumenEmpleado();

        assertThat(response.getNuevos()).isEqualTo(4L);
        assertThat(response.getEnAnalisis()).isEqualTo(2L);
        assertThat(response.getDocumentacionSolicitada()).isEqualTo(1L);
        assertThat(response.getSinLeer()).isEqualTo(7L);
        assertThat(response.getSinActualizar24h()).isEqualTo(3L);
        assertThat(response.getPolizasVencen30()).isEqualTo(5L);
        assertThat(response.getPolizasVencen7()).isEqualTo(5L);
    }
}
