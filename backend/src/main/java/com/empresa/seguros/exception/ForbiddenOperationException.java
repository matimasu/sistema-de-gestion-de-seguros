package com.empresa.seguros.exception;

/** El usuario autenticado no tiene permiso sobre el recurso solicitado (ej: cliente viendo poliza ajena). */
public class ForbiddenOperationException extends RuntimeException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}
