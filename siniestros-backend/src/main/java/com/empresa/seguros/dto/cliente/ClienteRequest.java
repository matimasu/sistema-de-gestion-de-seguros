package com.empresa.seguros.dto.cliente;

import com.empresa.seguros.model.enums.TipoCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Alta de Cliente (la crea Empleado o Admin). Segun tipoCliente se usan
 * los campos de Persona (dni/nombre/apellido/fechaNacimiento) o de Empresa
 * (razonSocial/cuit/esColegio).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClienteRequest {

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    private String telefono;

    @NotNull
    private TipoCliente tipoCliente;

    // --- Persona ---
    private String dni;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;

    // --- Empresa ---
    private String razonSocial;
    private String cuit;
    private Boolean esColegio;
}
