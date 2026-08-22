package com.empresa.seguros.dto.formulario;

import com.empresa.seguros.model.enums.EstadoOperativo;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** `resultado` debe ser RESUELTO o RECHAZADO. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CerrarFormularioRequest {
    @NotNull
    private EstadoOperativo resultado;
    private String motivo;
}
