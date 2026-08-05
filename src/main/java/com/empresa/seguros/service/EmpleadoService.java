package com.empresa.seguros.service;

import com.empresa.seguros.dto.usuario.EmpleadoRequest;
import com.empresa.seguros.dto.usuario.UsuarioResponse;
import com.empresa.seguros.exception.BusinessRuleException;
import com.empresa.seguros.exception.ResourceNotFoundException;
import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.model.enums.Rol;
import com.empresa.seguros.repository.EmpleadoRepository;
import com.empresa.seguros.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Solo el Administrador puede crear/listar Empleados (ver EmpleadoController @PreAuthorize). */
@Service
@RequiredArgsConstructor
public class EmpleadoService {

    private final EmpleadoRepository empleadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse crear(EmpleadoRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Ya existe un usuario registrado con ese email");
        }

        Empleado empleado = new Empleado();
        empleado.setEmail(request.getEmail());
        empleado.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        empleado.setTelefono(request.getTelefono());
        empleado.setLegajo(request.getLegajo());
        empleado.setRol(Rol.EMPLEADO);
        empleado.setActivo(true);

        Empleado guardado = empleadoRepository.save(empleado);
        return toResponse(guardado);
    }

    public List<UsuarioResponse> listar() {
        return empleadoRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public void desactivar(Long id) {
        Empleado empleado = buscar(id);
        empleado.setActivo(false);
        empleadoRepository.save(empleado);
    }

    private Empleado buscar(Long id) {
        return empleadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado: " + id));
    }

    private UsuarioResponse toResponse(Empleado empleado) {
        return UsuarioResponse.builder()
                .id(empleado.getId())
                .email(empleado.getEmail())
                .telefono(empleado.getTelefono())
                .rol(empleado.getRol().name())
                .activo(empleado.isActivo())
                .fechaAlta(empleado.getFechaAlta())
                .legajo(empleado.getLegajo())
                .nombreCompleto(empleado.getEmail())
                .build();
    }
}
