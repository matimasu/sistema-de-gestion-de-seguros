package com.empresa.seguros.service;

import com.empresa.seguros.dto.usuario.EmpleadoRequest;
import com.empresa.seguros.dto.usuario.UsuarioResponse;
import com.empresa.seguros.exception.BusinessRuleException;
import com.empresa.seguros.exception.ResourceNotFoundException;
import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.repository.EmpleadoRepository;
import com.empresa.seguros.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmpleadoServiceTest {

    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private EmpleadoService empleadoService;

    @BeforeEach
    void setUp() {
        empleadoService = new EmpleadoService(empleadoRepository, usuarioRepository, passwordEncoder);
    }

    @Test
    void crearConEmailNuevoLoGuardaActivo() {
        when(usuarioRepository.existsByEmail("juan@productora.com")).thenReturn(false);
        when(passwordEncoder.encode("1234")).thenReturn("hash");
        when(empleadoRepository.save(any(Empleado.class))).thenAnswer(inv -> {
            Empleado e = inv.getArgument(0);
            e.setId(9L);
            return e;
        });

        UsuarioResponse response = empleadoService.crear(new EmpleadoRequest("juan@productora.com", "1234", "1122", "L-01"));

        assertThat(response.getId()).isEqualTo(9L);
        assertThat(response.isActivo()).isTrue();
        assertThat(response.getRol()).isEqualTo("EMPLEADO");
    }

    @Test
    void crearConEmailYaRegistradoLanzaBusinessRuleException() {
        when(usuarioRepository.existsByEmail("juan@productora.com")).thenReturn(true);

        assertThatThrownBy(() -> empleadoService.crear(new EmpleadoRequest("juan@productora.com", "1234", null, null)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void listarDevuelveTodosLosEmpleados() {
        Empleado e1 = new Empleado();
        e1.setId(1L);
        e1.setEmail("uno@productora.com");
        e1.setRol(com.empresa.seguros.model.enums.Rol.EMPLEADO);
        when(empleadoRepository.findAll()).thenReturn(List.of(e1));

        List<UsuarioResponse> resultado = empleadoService.listar();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getEmail()).isEqualTo("uno@productora.com");
    }

    @Test
    void obtenerConIdInexistenteLanza404() {
        when(empleadoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> empleadoService.obtener(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void desactivarPoneActivoEnFalse() {
        Empleado e = new Empleado();
        e.setId(3L);
        e.setActivo(true);
        when(empleadoRepository.findById(3L)).thenReturn(Optional.of(e));

        empleadoService.desactivar(3L);

        assertThat(e.isActivo()).isFalse();
    }
}
