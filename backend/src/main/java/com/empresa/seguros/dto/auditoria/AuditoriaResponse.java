package com.empresa.seguros.dto.auditoria;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaResponse {
    private Long id;
    private String usuarioEmail;
    private String accion;
    private String entidad;
    private Long entidadId;
    private LocalDateTime fecha;
    private String ip;
    private String descripcion;
}
