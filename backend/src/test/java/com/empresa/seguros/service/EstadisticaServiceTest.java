package com.empresa.seguros.service;

import com.empresa.seguros.dto.estadistica.EstadisticasResponse;
import com.empresa.seguros.model.ClientePersona;
import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.model.Formulario;
import com.empresa.seguros.model.FormularioIncendio;
import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.EstadoOperativo;
import com.empresa.seguros.model.enums.TipoFormulario;
import com.empresa.seguros.repository.FormularioRepository;
import com.empresa.seguros.repository.PolizaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EstadisticaServiceTest {

    @Mock
    private FormularioRepository formularioRepository;
    @Mock
    private PolizaRepository polizaRepository;

    private EstadisticaService estadisticaService;
    private ClientePersona cliente;
    private Empleado empleado;

    @BeforeEach
    void setUp() {
        estadisticaService = new EstadisticaService(formularioRepository, polizaRepository);

        cliente = new ClientePersona();
        cliente.setId(1L);
        cliente.setNombre("Ana");
        cliente.setApellido("Gomez");

        empleado = new Empleado();
        empleado.setId(2L);
        empleado.setEmail("juan@productora.com");

        lenient().when(polizaRepository.findByVigenteTrueAndFechaFinBetweenOrderByFechaFinAsc(any(), any()))
                .thenReturn(List.of());
    }

    private Formulario formulario(EstadoLectura lectura, EstadoOperativo operativo, LocalDateTime envio, LocalDateTime ultimoCambio) {
        Formulario f = new FormularioIncendio();
        f.setCliente(cliente);
        f.setTipoFormulario(TipoFormulario.INCENDIO);
        f.setEstadoLectura(lectura);
        f.setEstadoOperativo(operativo);
        f.setFechaEnvio(envio);
        f.setFechaUltimoCambioEstado(ultimoCambio);
        return f;
    }

    @SuppressWarnings("unchecked")
    private void stubFormularios(List<Formulario> formularios) {
        when(formularioRepository.findAll(any(Specification.class))).thenReturn(formularios);
    }

    @Test
    void calcularCuentaAbiertosCerradosYPorcentajes() {
        LocalDateTime hoy = LocalDateTime.now();
        Formulario nuevo = formulario(EstadoLectura.NO_LEIDO, EstadoOperativo.NUEVO, hoy, hoy);
        Formulario docSolicitada = formulario(EstadoLectura.LEIDO, EstadoOperativo.DOCUMENTACION_SOLICITADA, hoy, hoy);
        Formulario resuelto = formulario(EstadoLectura.LEIDO, EstadoOperativo.RESUELTO, hoy.minusHours(2), hoy);
        stubFormularios(List.of(nuevo, docSolicitada, resuelto));

        EstadisticasResponse response = estadisticaService.calcular(null, null, null, null);

        assertThat(response.getTotalFormularios()).isEqualTo(3);
        assertThat(response.getSiniestrosAbiertos()).isEqualTo(2);
        assertThat(response.getSiniestrosCerrados()).isEqualTo(1);
        assertThat(response.getPorcentajeResuelto()).isEqualTo(33.33);
        assertThat(response.getPorcentajeDocumentacionSolicitada()).isEqualTo(33.33);
        assertThat(response.getTiempoPromedioResolucionMinutos()).isEqualTo(120.0);
    }

    @Test
    void calcularConListaVaciaNoDividePorCero() {
        stubFormularios(List.of());

        EstadisticasResponse response = estadisticaService.calcular(null, null, null, null);

        assertThat(response.getTotalFormularios()).isZero();
        assertThat(response.getPorcentajeResuelto()).isZero();
        assertThat(response.getPorcentajeDocumentacionSolicitada()).isZero();
    }

    @Test
    void calcularConTipoSiniestroInvalidoLanzaIllegalArgumentException() {
        assertThatThrownBy(() -> estadisticaService.calcular(null, null, null, "NOEXISTE"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void calcularAgrupaSiniestrosPorEmpleadoResponsable() {
        Formulario asignado = formulario(EstadoLectura.LEIDO, EstadoOperativo.EN_ANALISIS, LocalDateTime.now(), LocalDateTime.now());
        asignado.setResponsable(empleado);
        stubFormularios(List.of(asignado));

        EstadisticasResponse response = estadisticaService.calcular(null, null, null, null);

        assertThat(response.getSiniestrosPorEmpleado()).hasSize(1);
        assertThat(response.getSiniestrosPorEmpleado().get(0).getEmpleadoEmail()).isEqualTo("juan@productora.com");
        assertThat(response.getSiniestrosPorEmpleado().get(0).getCantidadAsignados()).isEqualTo(1);
    }
}
