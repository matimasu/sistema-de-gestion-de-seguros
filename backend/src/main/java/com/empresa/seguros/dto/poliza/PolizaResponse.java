package com.empresa.seguros.dto.poliza;

import com.empresa.seguros.dto.archivo.ArchivoAdjuntoResponse;
import com.empresa.seguros.model.enums.TipoPoliza;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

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

    /** Solo se completa en `listarPorCliente` (seccion 13: evita el N+1 de "Mis polizas"). Null en el resto. */
    private List<ArchivoAdjuntoResponse> archivos;
}
