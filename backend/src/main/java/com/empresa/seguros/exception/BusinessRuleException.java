package com.empresa.seguros.exception;

/** Violacion de una regla de negocio (ej: formulario no habilitado, poliza no vigente, email duplicado). */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
