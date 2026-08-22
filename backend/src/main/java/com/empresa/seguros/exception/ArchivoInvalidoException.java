package com.empresa.seguros.exception;

/** El archivo subido no cumple con el tipo/formato permitido o excede algun limite (seccion 16 del informe). */
public class ArchivoInvalidoException extends RuntimeException {
    public ArchivoInvalidoException(String message) {
        super(message);
    }
}
