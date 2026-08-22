package com.empresa.seguros.dto.formulario;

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
public class HistorialFormularioResponse {
    private Long id;
    private String descripcion;
    private LocalDateTime fecha;
    private String usuarioEmail;
}
