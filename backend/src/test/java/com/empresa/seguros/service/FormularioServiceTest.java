package com.empresa.seguros.service;

import com.empresa.seguros.dto.formulario.FormularioResponse;
import com.empresa.seguros.exception.BusinessRuleException;
import com.empresa.seguros.exception.ResourceNotFoundException;
import com.empresa.seguros.model.ClientePersona;
import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.model.Formulario;
import com.empresa.seguros.model.FormularioIncendio;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.model.enums.EstadoOperativo;
import com.empresa.seguros.model.enums.Rol;
import com.empresa.seguros.repository.EmpleadoRepository;
import com.empresa.seguros.repository.FormularioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Cubre las acciones nuevas de workflow de la Fase 2 (estado, responsable, documentacion, cierre). */
@ExtendWith(MockitoExtension.class)
class FormularioServiceTest {

    @Mock
    private FormularioRepository formularioRepository;
    @Mock
    private ClienteService clienteService;
    @Mock
    private PolizaService polizaService;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private HistorialFormularioService historialFormularioService;

    private FormularioService formularioService;
    private Formulario formulario;
    private Usuario actor;

    @BeforeEach
    void setUp() {
        formularioService = new FormularioService(formularioRepository, clienteService, polizaService,
                empleadoRepository, historialFormularioService);

        ClientePersona cliente = new ClientePersona();
        cliente.setId(3L);
        cliente.setNombre("Juan");
        cliente.setApellido("Perez");

        formulario = new FormularioIncendio();
        formulario.setId(2L);
        formulario.setCliente(cliente);
        formulario.setEstadoOperativo(EstadoOperativo.NUEVO);
        lenient().when(formularioRepository.findById(2L)).thenReturn(Optional.of(formulario));
        lenient().when(formularioRepository.save(any(Formulario.class))).thenAnswer(inv -> inv.getArgument(0));

        actor = new Empleado();
        actor.setId(1L);
        actor.setEmail("maria@productora.com");
        actor.setRol(Rol.EMPLEADO);
    }

    @Test
    void cambiarEstadoActualizaElFormularioYRegistraHistorial() {
        FormularioResponse response = formularioService.cambiarEstado(2L, EstadoOperativo.EN_ANALISIS, "arranco", actor);

        assertThat(response.getEstadoOperativo()).isEqualTo(EstadoOperativo.EN_ANALISIS);
        assertThat(formulario.getFechaUltimoCambioEstado()).isNotNull();
        verify(historialFormularioService).registrar(eq(formulario), eq(actor), anyString());
    }

    @Test
    void asignarResponsableConEmpleadoIdValidoLoAsigna() {
        Empleado empleado = new Empleado();
        empleado.setId(5L);
        empleado.setEmail("juan@productora.com");
        when(empleadoRepository.findById(5L)).thenReturn(Optional.of(empleado));

        FormularioResponse response = formularioService.asignarResponsable(2L, 5L, actor);

        assertThat(response.getResponsableId()).isEqualTo(5L);
        verify(historialFormularioService).registrar(eq(formulario), eq(actor), anyString());
    }

    @Test
    void asignarResponsableConEmpleadoInexistenteLanza404() {
        when(empleadoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> formularioService.asignarResponsable(2L, 999L, actor))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(historialFormularioService, never()).registrar(any(), any(), anyString());
    }

    @Test
    void asignarResponsableConNullLoDesasigna() {
        formulario.setResponsable(actor);

        FormularioResponse response = formularioService.asignarResponsable(2L, null, actor);

        assertThat(response.getResponsableId()).isNull();
        verify(historialFormularioService).registrar(eq(formulario), eq(actor), anyString());
    }

    @Test
    void solicitarDocumentacionCambiaEstadoYRegistraElMensaje() {
        FormularioResponse response = formularioService.solicitarDocumentacion(2L, "Falta el presupuesto", actor);

        assertThat(response.getEstadoOperativo()).isEqualTo(EstadoOperativo.DOCUMENTACION_SOLICITADA);
        verify(historialFormularioService).registrar(eq(formulario), eq(actor),
                org.mockito.ArgumentMatchers.contains("Falta el presupuesto"));
    }

    @Test
    void cerrarConResultadoValidoFunciona() {
        FormularioResponse response = formularioService.cerrar(2L, EstadoOperativo.RESUELTO, "Cubierto", actor);

        assertThat(response.getEstadoOperativo()).isEqualTo(EstadoOperativo.RESUELTO);
        assertThat(response.getMotivoCierre()).isEqualTo("Cubierto");
        verify(historialFormularioService).registrar(eq(formulario), eq(actor), anyString());
    }

    @Test
    void cerrarConResultadoInvalidoLanzaBusinessRuleException() {
        assertThatThrownBy(() -> formularioService.cerrar(2L, EstadoOperativo.NUEVO, null, actor))
                .isInstanceOf(BusinessRuleException.class);
        verify(formularioRepository, never()).save(any());
        verify(historialFormularioService, never()).registrar(any(), any(), anyString());
    }
}
