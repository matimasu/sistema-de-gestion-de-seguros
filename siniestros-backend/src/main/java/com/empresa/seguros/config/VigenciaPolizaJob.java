package com.empresa.seguros.config;

import com.empresa.seguros.service.PolizaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Job interno diario (ver diagrama de arquitectura) que recalcula el flag
 * `vigente` de cada Poliza comparando fechaFin con la fecha actual.
 * Corre todos los dias a las 00:05.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class VigenciaPolizaJob {

    private final PolizaService polizaService;

    @Scheduled(cron = "0 5 0 * * *")
    public void recalcularVigencias() {
        log.info("Ejecutando job diario de recalculo de vigencia de polizas...");
        polizaService.recalcularVigencias();
        log.info("Job de vigencia de polizas finalizado.");
    }
}
