package com.empresa.seguros.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Alta de Empleado — solo puede crearla el Administrador. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmpleadoRequest {

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    private String telefono;

    private String legajo;
}
