package com.empresa.seguros.service;

import com.empresa.seguros.dto.auditoria.AuditoriaResponse;
import com.empresa.seguros.model.Auditoria;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.repository.AuditoriaRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Auditoria de "quien hizo que cambio" (seccion 9 del informe), cubriendo Cliente/Poliza/Empleado/
 * Formulario/Archivos. Se llama desde los controllers luego de que la operacion real ya termino;
 * una falla aca nunca debe romper la operacion de negocio que la origino.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditoriaService {

    private static final int LIMITE_RESULTADOS = 200;

    private final AuditoriaRepository auditoriaRepository;

    @Transactional
    public void registrar(Usuario actor, String accion, String entidad, Long entidadId, String descripcion, HttpServletRequest request) {
        try {
            Auditoria auditoria = Auditoria.builder()
                    .usuario(actor)
                    .accion(accion)
                    .entidad(entidad)
                    .entidadId(entidadId)
                    .descripcion(descripcion)
                    .ip(request != null ? request.getRemoteAddr() : null)
                    .fecha(LocalDateTime.now())
                    .build();
            auditoriaRepository.save(auditoria);
        } catch (Exception ex) {
            log.error("No se pudo registrar la auditoria: accion={}, entidad={}, entidadId={}", accion, entidad, entidadId, ex);
        }
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> listar(String entidad, Long entidadId) {
        Specification<Auditoria> spec = Specification.unrestricted();
        if (entidad != null && !entidad.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("entidad"), entidad));
        }
        if (entidadId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("entidadId"), entidadId));
        }
        return auditoriaRepository
                .findAll(spec, PageRequest.of(0, LIMITE_RESULTADOS, Sort.by(Sort.Direction.DESC, "fecha")))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AuditoriaResponse toResponse(Auditoria a) {
        return AuditoriaResponse.builder()
                .id(a.getId())
                .usuarioEmail(a.getUsuario() != null ? a.getUsuario().getEmail() : null)
                .accion(a.getAccion())
                .entidad(a.getEntidad())
                .entidadId(a.getEntidadId())
                .fecha(a.getFecha())
                .ip(a.getIp())
                .descripcion(a.getDescripcion())
                .build();
    }
}
