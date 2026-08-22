package com.empresa.seguros.service;

import com.empresa.seguros.exception.ForbiddenOperationException;
import com.empresa.seguros.model.ArchivoAdjunto;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.model.enums.Rol;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Centraliza quien puede ver, descargar o validar un archivo adjunto (secciones 3 y 4 del
 * informe de mejoras). Reutiliza las reglas de ownership ya validadas en PolizaService y
 * FormularioService en lugar de duplicar la comparacion de IDs cliente/usuario.
 */
@Service
@RequiredArgsConstructor
public class ArchivoAccessService {

    private final PolizaService polizaService;
    private final FormularioService formularioService;

    public boolean puedeVerArchivo(Usuario usuario, ArchivoAdjunto archivo) {
        try {
            switch (archivo.getTipoEntidad()) {
                case POLIZA -> polizaService.obtener(archivo.getEntidadId(), usuario);
                case FORMULARIO -> formularioService.obtener(archivo.getEntidadId(), usuario);
            }
            return true;
        } catch (ForbiddenOperationException ex) {
            return false;
        }
    }

    public boolean puedeDescargarArchivo(Usuario usuario, ArchivoAdjunto archivo) {
        return puedeVerArchivo(usuario, archivo);
    }

    public boolean puedeValidarArchivo(Usuario usuario, ArchivoAdjunto archivo) {
        return usuario.getRol() == Rol.ADMINISTRADOR || usuario.getRol() == Rol.EMPLEADO;
    }
}
