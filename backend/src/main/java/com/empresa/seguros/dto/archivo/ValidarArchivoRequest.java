package com.empresa.seguros.dto.archivo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Confirmacion final de Empleado/Admin sobre los datos extraidos automaticamente de un archivo. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ValidarArchivoRequest {
    private boolean validado;
    /** Si el empleado corrige el JSON extraido, opcionalmente puede reenviarlo ya corregido. */
    private String datosExtraidosJsonCorregido;
}
