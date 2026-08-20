package com.empresa.seguros.dto.poliza;

import com.empresa.seguros.model.enums.TipoPoliza;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolizaResponse {
    private Long id;
    private String numeroPoliza;
    private TipoPoliza tipoPoliza;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private boolean vigente;
    private String rutaArchivoPdf;
    private Long clienteId;
    private String clienteNombre;
    private String patente;
    private String titularNombre;
    private String titularDni;
}
