package com.empresa.seguros.dto.formulario;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** `empleadoId` nulo desasigna el responsable actual. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AsignarResponsableRequest {
    private Long empleadoId;
}
