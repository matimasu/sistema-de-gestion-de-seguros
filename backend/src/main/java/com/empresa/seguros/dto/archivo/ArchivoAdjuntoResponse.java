package com.empresa.seguros.dto.archivo;

import com.empresa.seguros.model.enums.TipoEntidadArchivo;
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
public class ArchivoAdjuntoResponse {
    private Long id;
    private String nombreOriginal;
    private String url;
    private String checksum;
    private TipoEntidadArchivo tipoEntidad;
    private Long entidadId;
    private LocalDateTime fechaSubida;
    private String subidoPorEmail;
    private String datosExtraidosJson;
    private boolean validado;
    private String validadoPorEmail;
}
