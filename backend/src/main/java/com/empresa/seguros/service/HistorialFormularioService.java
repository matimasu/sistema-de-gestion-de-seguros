package com.empresa.seguros.service;

import com.empresa.seguros.dto.formulario.HistorialFormularioResponse;
import com.empresa.seguros.model.Formulario;
import com.empresa.seguros.model.HistorialFormulario;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.repository.HistorialFormularioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Timeline de un siniestro (seccion 8 del informe). */
@Service
@RequiredArgsConstructor
public class HistorialFormularioService {

    private final HistorialFormularioRepository historialFormularioRepository;

    @Transactional
    public void registrar(Formulario formulario, Usuario usuario, String descripcion) {
        HistorialFormulario entrada = HistorialFormulario.builder()
                .formulario(formulario)
                .usuario(usuario)
                .descripcion(descripcion)
                .build();
        historialFormularioRepository.save(entrada);
    }

    @Transactional(readOnly = true)
    public List<HistorialFormularioResponse> listar(Long formularioId) {
        return historialFormularioRepository.findByFormularioIdOrderByFechaAsc(formularioId)
                .stream()
                .map(h -> HistorialFormularioResponse.builder()
                        .id(h.getId())
                        .descripcion(h.getDescripcion())
                        .fecha(h.getFecha())
                        .usuarioEmail(h.getUsuario() != null ? h.getUsuario().getEmail() : null)
                        .build())
                .toList();
    }
}
