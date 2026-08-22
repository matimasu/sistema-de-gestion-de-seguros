package com.empresa.seguros.model.enums;

/** Estado operativo (workflow) de un siniestro, independiente del estado de lectura (seccion 5 del informe). */
public enum EstadoOperativo {
    NUEVO,
    EN_ANALISIS,
    DOCUMENTACION_SOLICITADA,
    ENVIADO_A_COMPANIA,
    RESUELTO,
    RECHAZADO
}
