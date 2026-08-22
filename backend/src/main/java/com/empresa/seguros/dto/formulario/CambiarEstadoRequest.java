package com.empresa.seguros.dto.formulario;

import com.empresa.seguros.model.enums.EstadoOperativo;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CambiarEstadoRequest {
    @NotNull
    private EstadoOperativo estadoOperativo;
    private String nota;
}
