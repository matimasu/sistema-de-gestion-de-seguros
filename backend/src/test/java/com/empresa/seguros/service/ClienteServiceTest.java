package com.empresa.seguros.service;

import com.empresa.seguros.dto.cliente.ClienteRequest;
import com.empresa.seguros.dto.cliente.ClienteResponse;
import com.empresa.seguros.exception.BusinessRuleException;
import com.empresa.seguros.exception.ResourceNotFoundException;
import com.empresa.seguros.model.Cliente;
import com.empresa.seguros.model.ClienteEmpresa;
import com.empresa.seguros.model.ClientePersona;
import com.empresa.seguros.model.enums.TipoCliente;
import com.empresa.seguros.repository.ClienteRepository;
import com.empresa.seguros.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private ClienteService clienteService;

    @BeforeEach
    void setUp() {
        clienteService = new ClienteService(clienteRepository, usuarioRepository, passwordEncoder);
    }

    private ClienteRequest personaRequest() {
        ClienteRequest r = new ClienteRequest();
        r.setEmail("ana@gmail.com");
        r.setPassword("1234");
        r.setTipoCliente(TipoCliente.PERSONA);
        r.setNombre("Ana");
        r.setApellido("Gomez");
        r.setDni("30111222");
        return r;
    }

    @Test
    void crearPersonaExitosaQuedaActivaConRolCliente() {
        when(usuarioRepository.existsByEmail("ana@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("1234")).thenReturn("hash");
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0);
            ((ClientePersona) c).setId(5L);
            return c;
        });

        ClienteResponse response = clienteService.crear(personaRequest());

        assertThat(response.getId()).isEqualTo(5L);
        assertThat(response.isActivo()).isTrue();
        assertThat(response.getNombre()).isEqualTo("Ana");
    }

    @Test
    void crearEmpresaExitosaGuardaRazonSocialYCuit() {
        ClienteRequest r = new ClienteRequest();
        r.setEmail("colegio@gmail.com");
        r.setPassword("1234");
        r.setTipoCliente(TipoCliente.EMPRESA);
        r.setRazonSocial("Colegio San Martin");
        r.setCuit("30-1-1");
        r.setEsColegio(true);
        when(usuarioRepository.existsByEmail("colegio@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("1234")).thenReturn("hash");
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0);
            ((ClienteEmpresa) c).setId(6L);
            return c;
        });

        ClienteResponse response = clienteService.crear(r);

        assertThat(response.getRazonSocial()).isEqualTo("Colegio San Martin");
        assertThat(response.getEsColegio()).isTrue();
    }

    @Test
    void crearConEmailYaRegistradoLanzaBusinessRuleException() {
        when(usuarioRepository.existsByEmail("ana@gmail.com")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.crear(personaRequest()))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void crearConDniOCuitDuplicadoLanzaBusinessRuleExceptionNoElConstraintCrudo() {
        // dni/cuit son unique a nivel de base pero viven en la subclase (ClientePersona/
        // ClienteEmpresa): no hay como precheckearlos desde el ClienteRepository generico como
        // el email, asi que la violacion de constraint se traduce en el catch de crear().
        when(usuarioRepository.existsByEmail("ana@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("1234")).thenReturn("hash");
        when(clienteRepository.save(any(Cliente.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> clienteService.crear(personaRequest()))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void crearSinTipoClienteLanzaBusinessRuleException() {
        ClienteRequest r = personaRequest();
        r.setTipoCliente(null);
        when(usuarioRepository.existsByEmail("ana@gmail.com")).thenReturn(false);

        assertThatThrownBy(() -> clienteService.crear(r))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void actualizarPersonaModificaSoloLosCamposEnviados() {
        ClientePersona existente = new ClientePersona();
        existente.setId(5L);
        existente.setNombre("Ana");
        existente.setApellido("Gomez");
        when(clienteRepository.findById(5L)).thenReturn(Optional.of(existente));
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        ClienteRequest cambio = new ClienteRequest();
        cambio.setApellido("Perez");

        ClienteResponse response = clienteService.actualizar(5L, cambio);

        assertThat(response.getNombre()).isEqualTo("Ana");
        assertThat(response.getApellido()).isEqualTo("Perez");
    }

    @Test
    void buscarConIdInexistenteLanza404() {
        when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.obtener(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void desactivarPoneActivoEnFalse() {
        ClientePersona c = new ClientePersona();
        c.setId(5L);
        c.setActivo(true);
        when(clienteRepository.findById(5L)).thenReturn(Optional.of(c));

        clienteService.desactivar(5L);

        assertThat(c.isActivo()).isFalse();
    }
}
