package com.empresa.seguros.service;

import com.empresa.seguros.dto.cliente.ClienteRequest;
import com.empresa.seguros.dto.cliente.ClienteResponse;
import com.empresa.seguros.exception.BusinessRuleException;
import com.empresa.seguros.exception.ResourceNotFoundException;
import com.empresa.seguros.mapper.NombreHelper;
import com.empresa.seguros.model.Cliente;
import com.empresa.seguros.model.ClienteEmpresa;
import com.empresa.seguros.model.ClientePersona;
import com.empresa.seguros.model.enums.Rol;
import com.empresa.seguros.model.enums.TipoCliente;
import com.empresa.seguros.repository.ClienteRepository;
import com.empresa.seguros.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * El cliente NO se auto-registra: lo crea un Empleado o el Admin (ver seccion 6 de la documentacion).
 */
@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ClienteResponse crear(ClienteRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Ya existe un usuario registrado con ese email");
        }
        if (request.getTipoCliente() == null) {
            throw new BusinessRuleException("Debe indicar tipoCliente (PERSONA o EMPRESA)");
        }

        Cliente cliente;
        if (request.getTipoCliente() == TipoCliente.PERSONA) {
            ClientePersona persona = new ClientePersona();
            persona.setDni(request.getDni());
            persona.setNombre(request.getNombre());
            persona.setApellido(request.getApellido());
            persona.setFechaNacimiento(request.getFechaNacimiento());
            cliente = persona;
        } else {
            ClienteEmpresa empresa = new ClienteEmpresa();
            empresa.setRazonSocial(request.getRazonSocial());
            empresa.setCuit(request.getCuit());
            empresa.setEsColegio(Boolean.TRUE.equals(request.getEsColegio()));
            cliente = empresa;
        }

        cliente.setEmail(request.getEmail());
        cliente.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        cliente.setTelefono(request.getTelefono());
        cliente.setTipoCliente(request.getTipoCliente());
        cliente.setRol(Rol.CLIENTE);
        cliente.setActivo(true);

        Cliente guardado;
        try {
            guardado = clienteRepository.save(cliente);
        } catch (DataIntegrityViolationException ex) {
            // dni (ClientePersona) y cuit (ClienteEmpresa) son unicos a nivel de base, pero
            // viven en la subclase: no hay forma simple de precheckearlos como el email desde
            // el repositorio base de Cliente, asi que se traduce la violacion de constraint acá.
            throw new BusinessRuleException("Ya existe un cliente con ese DNI o CUIT");
        }
        return toResponse(guardado);
    }

    public List<ClienteResponse> listar() {
        // Filtro/orden se resuelven en el frontend (ver seccion 9 de la documentacion);
        // el back devuelve el listado completo.
        return clienteRepository.findAll().stream().map(this::toResponse).toList();
    }

    public ClienteResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    public Cliente buscar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + id));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);

        if (request.getTelefono() != null) cliente.setTelefono(request.getTelefono());

        if (cliente instanceof ClientePersona persona) {
            if (request.getNombre() != null) persona.setNombre(request.getNombre());
            if (request.getApellido() != null) persona.setApellido(request.getApellido());
            if (request.getDni() != null) persona.setDni(request.getDni());
            if (request.getFechaNacimiento() != null) persona.setFechaNacimiento(request.getFechaNacimiento());
        } else if (cliente instanceof ClienteEmpresa empresa) {
            if (request.getRazonSocial() != null) empresa.setRazonSocial(request.getRazonSocial());
            if (request.getCuit() != null) empresa.setCuit(request.getCuit());
            if (request.getEsColegio() != null) empresa.setEsColegio(request.getEsColegio());
        }

        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public void desactivar(Long id) {
        Cliente cliente = buscar(id);
        cliente.setActivo(false);
        clienteRepository.save(cliente);
    }

    public ClienteResponse toResponse(Cliente cliente) {
        ClienteResponse.ClienteResponseBuilder builder = ClienteResponse.builder()
                .id(cliente.getId())
                .email(cliente.getEmail())
                .telefono(cliente.getTelefono())
                .activo(cliente.isActivo())
                .fechaAlta(cliente.getFechaAlta())
                .tipoCliente(cliente.getTipoCliente());

        if (cliente instanceof ClientePersona persona) {
            builder.dni(persona.getDni())
                    .nombre(persona.getNombre())
                    .apellido(persona.getApellido())
                    .fechaNacimiento(persona.getFechaNacimiento());
        } else if (cliente instanceof ClienteEmpresa empresa) {
            builder.razonSocial(empresa.getRazonSocial())
                    .cuit(empresa.getCuit())
                    .esColegio(empresa.isEsColegio());
        }
        return builder.build();
    }

    public String nombreCompleto(Cliente cliente) {
        return NombreHelper.nombreCliente(cliente);
    }
}
