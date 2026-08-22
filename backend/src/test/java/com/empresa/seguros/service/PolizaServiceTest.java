package com.empresa.seguros.service;

import com.empresa.seguros.dto.archivo.ArchivoAdjuntoResponse;
import com.empresa.seguros.dto.poliza.PolizaRequest;
import com.empresa.seguros.dto.poliza.PolizaResponse;
import com.empresa.seguros.exception.BusinessRuleException;
import com.empresa.seguros.exception.ForbiddenOperationException;
import com.empresa.seguros.model.Cliente;
import com.empresa.seguros.model.ClientePersona;
import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.model.Poliza;
import com.empresa.seguros.model.enums.Rol;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import com.empresa.seguros.model.enums.TipoPoliza;
import com.empresa.seguros.repository.PolizaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolizaServiceTest {

    @Mock
    private PolizaRepository polizaRepository;
    @Mock
    private ClienteService clienteService;
    @Mock
    private ArchivoAdjuntoService archivoAdjuntoService;

    private PolizaService polizaService;
    private ClientePersona cliente;

    @BeforeEach
    void setUp() {
        polizaService = new PolizaService(polizaRepository, clienteService, archivoAdjuntoService);

        cliente = new ClientePersona();
        cliente.setId(6L);
        cliente.setNombre("Fase");
        cliente.setApellido("Test");
        lenient().when(clienteService.buscar(6L)).thenReturn(cliente);
        lenient().when(clienteService.nombreCompleto(cliente)).thenReturn("Fase Test");
        lenient().when(polizaRepository.save(any(Poliza.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void crearConNumeroDuplicadoLanzaBusinessRuleException() {
        when(polizaRepository.existsByNumeroPoliza("123")).thenReturn(true);

        PolizaRequest request = new PolizaRequest();
        request.setClienteId(6L);
        request.setNumeroPoliza("123");
        request.setTipoPoliza(TipoPoliza.INCENDIO);
        request.setFechaFin(LocalDate.now().plusYears(1));

        assertThatThrownBy(() -> polizaService.crear(request))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void crearCalculaVigenteSegunLasFechas() {
        when(polizaRepository.existsByNumeroPoliza("123")).thenReturn(false);

        PolizaRequest request = new PolizaRequest();
        request.setClienteId(6L);
        request.setNumeroPoliza("123");
        request.setTipoPoliza(TipoPoliza.INCENDIO);
        request.setFechaInicio(LocalDate.now().minusMonths(1));
        request.setFechaFin(LocalDate.now().plusYears(1));

        PolizaResponse response = polizaService.crear(request);

        assertThat(response.isVigente()).isTrue();
        assertThat(response.getClienteNombre()).isEqualTo("Fase Test");
    }

    @Test
    void buscarVigentePorTipoDevuelveLaDeVencimientoMasLejanoEntreVigentes() {
        Poliza vieja = poliza(1L, TipoPoliza.RESPONSABILIDAD_CIVIL, LocalDate.now().plusDays(10));
        Poliza nueva = poliza(2L, TipoPoliza.RESPONSABILIDAD_CIVIL, LocalDate.now().plusDays(60));
        when(polizaRepository.findByClienteIdAndTipoPoliza(6L, TipoPoliza.RESPONSABILIDAD_CIVIL))
                .thenReturn(List.of(vieja, nueva));

        Poliza resultado = polizaService.buscarVigentePorTipo(6L, TipoPoliza.RESPONSABILIDAD_CIVIL);

        assertThat(resultado.getId()).isEqualTo(2L);
    }

    @Test
    void buscarVigentePorTipoIgnoraLasVencidas() {
        Poliza vencida = poliza(1L, TipoPoliza.CRISTALES, LocalDate.now().minusDays(1));
        when(polizaRepository.findByClienteIdAndTipoPoliza(6L, TipoPoliza.CRISTALES)).thenReturn(List.of(vencida));

        Poliza resultado = polizaService.buscarVigentePorTipo(6L, TipoPoliza.CRISTALES);

        assertThat(resultado).isNull();
    }

    @Test
    void listarPorClienteDeOtroClienteEsForbidden() {
        Cliente otro = new ClientePersona();
        otro.setId(999L);
        otro.setRol(Rol.CLIENTE);

        assertThatThrownBy(() -> polizaService.listarPorCliente(6L, otro))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    @Test
    void listarPorClienteIncluyeArchivosEmbebidosSinPedirlosUnoPorUno() {
        Poliza p1 = poliza(1L, TipoPoliza.INCENDIO, LocalDate.now().plusDays(30));
        Poliza p2 = poliza(2L, TipoPoliza.CRISTALES, LocalDate.now().plusDays(30));
        when(polizaRepository.findByClienteId(6L)).thenReturn(List.of(p1, p2));

        ArchivoAdjuntoResponse archivo = ArchivoAdjuntoResponse.builder().id(10L).entidadId(1L).nombreOriginal("a.pdf").build();
        when(archivoAdjuntoService.listarPorEntidades(TipoEntidadArchivo.POLIZA, List.of(1L, 2L)))
                .thenReturn(Map.of(1L, List.of(archivo)));

        Empleado staff = new Empleado();
        staff.setRol(Rol.EMPLEADO);

        List<PolizaResponse> resultado = polizaService.listarPorCliente(6L, staff);

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getArchivos()).containsExactly(archivo);
        assertThat(resultado.get(1).getArchivos()).isEmpty();
    }

    private Poliza poliza(Long id, TipoPoliza tipo, LocalDate fechaFin) {
        Poliza p = Poliza.builder()
                .numeroPoliza("N-" + id)
                .tipoPoliza(tipo)
                .fechaInicio(LocalDate.now().minusMonths(6))
                .fechaFin(fechaFin)
                .cliente(cliente)
                .build();
        p.setId(id);
        return p;
    }
}
