package com.empresa.seguros.dto.poliza;

import com.empresa.seguros.model.enums.TipoPoliza;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PolizaRequest {

    @NotNull
    private Long clienteId;

    @NotBlank
    private String numeroPoliza;

    @NotNull
    private TipoPoliza tipoPoliza;

    private LocalDate fechaInicio;

    @NotNull
    private LocalDate fechaFin;

    // Solo para AUTOMOTORES
    private String patente;
    private String titularNombre;
    private String titularDni;
}
