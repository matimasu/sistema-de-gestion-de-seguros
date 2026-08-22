package com.empresa.seguros.dto.formulario;

import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.EstadoOperativo;
import com.empresa.seguros.model.enums.TipoFormulario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Fila liviana para las 3 vistas tipo Gmail (bandeja / leidos / a revision). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormularioResumenResponse {
    private Long id;
    private TipoFormulario tipoFormulario;
    private Long clienteId;
    private String clienteNombre;
    private LocalDateTime fechaEnvio;
    private EstadoLectura estadoLectura;
    private String leidoPorNombre;
    private LocalDateTime fechaLectura;
    private String provincia;
    private String localidad;

    private EstadoOperativo estadoOperativo;
    private Long responsableId;
    private String responsableNombre;
}
