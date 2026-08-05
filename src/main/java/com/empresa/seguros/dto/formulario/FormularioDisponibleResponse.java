package com.empresa.seguros.dto.formulario;

import com.empresa.seguros.model.enums.TipoFormulario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Indica al cliente que formularios puede completar segun sus polizas vigentes. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormularioDisponibleResponse {
    private TipoFormulario tipoFormulario;
    private boolean habilitado;
    private String motivo; // por que esta o no habilitado
}
