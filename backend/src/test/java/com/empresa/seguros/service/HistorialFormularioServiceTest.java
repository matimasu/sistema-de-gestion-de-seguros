package com.empresa.seguros.service;

import com.empresa.seguros.dto.formulario.HistorialFormularioResponse;
import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.model.Formulario;
import com.empresa.seguros.model.FormularioIncendio;
import com.empresa.seguros.model.HistorialFormulario;
import com.empresa.seguros.repository.HistorialFormularioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistorialFormularioServiceTest {

    @Mock
    private HistorialFormularioRepository historialFormularioRepository;

    private HistorialFormularioService historialFormularioService;

    @BeforeEach
    void setUp() {
        historialFormularioService = new HistorialFormularioService(historialFormularioRepository);
    }

    @Test
    void registrarGuardaUnaEntradaConFormularioUsuarioYDescripcion() {
        Formulario formulario = new FormularioIncendio();
        formulario.setId(2L);
        Empleado usuario = new Empleado();
        usuario.setId(1L);
        usuario.setEmail("maria@productora.com");

        historialFormularioService.registrar(formulario, usuario, "cambio el estado a EN_ANALISIS");

        ArgumentCaptor<HistorialFormulario> captor = ArgumentCaptor.forClass(HistorialFormulario.class);
        verify(historialFormularioRepository).save(captor.capture());
        HistorialFormulario guardado = captor.getValue();
        assertThat(guardado.getFormulario()).isSameAs(formulario);
        assertThat(guardado.getUsuario()).isSameAs(usuario);
        assertThat(guardado.getDescripcion()).isEqualTo("cambio el estado a EN_ANALISIS");
    }

    @Test
    void listarDevuelveLasEntradasOrdenadasMapeadasAResponse() {
        Empleado usuario = new Empleado();
        usuario.setEmail("maria@productora.com");
        HistorialFormulario entrada = HistorialFormulario.builder()
                .id(1L)
                .usuario(usuario)
                .descripcion("Cliente envio la denuncia")
                .fecha(LocalDateTime.now())
                .build();
        when(historialFormularioRepository.findByFormularioIdOrderByFechaAsc(2L)).thenReturn(List.of(entrada));

        List<HistorialFormularioResponse> resultado = historialFormularioService.listar(2L);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getDescripcion()).isEqualTo("Cliente envio la denuncia");
        assertThat(resultado.get(0).getUsuarioEmail()).isEqualTo("maria@productora.com");
    }
}
