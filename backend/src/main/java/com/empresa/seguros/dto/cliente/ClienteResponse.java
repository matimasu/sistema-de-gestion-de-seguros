package com.empresa.seguros.dto.cliente;

import com.empresa.seguros.model.enums.TipoCliente;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteResponse {
    private Long id;
    private String email;
    private String telefono;
    private boolean activo;
    private LocalDateTime fechaAlta;
    private TipoCliente tipoCliente;

    // Persona
    private String dni;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;

    // Empresa
    private String razonSocial;
    private String cuit;
    private Boolean esColegio;
}
