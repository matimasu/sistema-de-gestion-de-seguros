package com.empresa.seguros.service;

import com.empresa.seguros.dto.auditoria.AuditoriaResponse;
import com.empresa.seguros.model.Administrador;
import com.empresa.seguros.model.Auditoria;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.repository.AuditoriaRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditoriaServiceTest {

    @Mock
    private AuditoriaRepository auditoriaRepository;

    @Mock
    private HttpServletRequest request;

    private AuditoriaService auditoriaService;
    private Usuario actor;

    @BeforeEach
    void setUp() {
        auditoriaService = new AuditoriaService(auditoriaRepository);
        actor = new Administrador();
        actor.setId(1L);
        actor.setEmail("admin@productora.com");
    }

    @Test
    void registrarGuardaLaEntradaConIpDelRequest() {
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");

        auditoriaService.registrar(actor, "CREAR_CLIENTE", "CLIENTE", 4L, "cliente@test.com", request);

        ArgumentCaptor<Auditoria> captor = ArgumentCaptor.forClass(Auditoria.class);
        verify(auditoriaRepository).save(captor.capture());
        Auditoria guardada = captor.getValue();
        assertThat(guardada.getUsuario()).isSameAs(actor);
        assertThat(guardada.getAccion()).isEqualTo("CREAR_CLIENTE");
        assertThat(guardada.getEntidad()).isEqualTo("CLIENTE");
        assertThat(guardada.getEntidadId()).isEqualTo(4L);
        assertThat(guardada.getIp()).isEqualTo("127.0.0.1");
    }

    @Test
    void registrarNuncaPropagaUnaFallaDelRepositorio() {
        when(auditoriaRepository.save(any())).thenThrow(new RuntimeException("DB caida"));

        assertThatCode(() -> auditoriaService.registrar(actor, "CREAR_CLIENTE", "CLIENTE", 4L, null, request))
                .doesNotThrowAnyException();
    }

    @Test
    void listarMapeaLasEntradasAResponse() {
        Auditoria auditoria = Auditoria.builder()
                .id(1L)
                .usuario(actor)
                .accion("CREAR_CLIENTE")
                .entidad("CLIENTE")
                .entidadId(4L)
                .fecha(LocalDateTime.now())
                .ip("127.0.0.1")
                .build();
        when(auditoriaRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(auditoria)));

        List<AuditoriaResponse> resultado = auditoriaService.listar(null, null);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getAccion()).isEqualTo("CREAR_CLIENTE");
        assertThat(resultado.get(0).getUsuarioEmail()).isEqualTo("admin@productora.com");
    }
}
