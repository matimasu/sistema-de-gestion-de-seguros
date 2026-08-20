package com.empresa.seguros.dto.usuario;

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
public class UsuarioResponse {
    private Long id;
    private String email;
    private String telefono;
    private String rol;
    private boolean activo;
    private LocalDateTime fechaAlta;
    private String legajo;          // solo Empleado
    private String nombreCompleto;  // nombre a mostrar segun el tipo de usuario
}
