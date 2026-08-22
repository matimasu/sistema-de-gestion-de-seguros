package com.empresa.seguros.repository;

import com.empresa.seguros.model.Poliza;
import com.empresa.seguros.model.enums.TipoPoliza;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PolizaRepository extends JpaRepository<Poliza, Long> {
    List<Poliza> findByClienteId(Long clienteId);
    List<Poliza> findByClienteIdAndTipoPoliza(Long clienteId, TipoPoliza tipoPoliza);
    boolean existsByNumeroPoliza(String numeroPoliza);
    List<Poliza> findByClienteIdAndPatente(Long clienteId, String patente);

    /** Polizas vigentes que vencen dentro de la ventana [desde, hasta] (dashboard de empleado). */
    long countByVigenteTrueAndFechaFinBetween(LocalDate desde, LocalDate hasta);

    /** Igual que arriba, pero trayendo el listado (estadisticas: polizas proximas a vencer). */
    List<Poliza> findByVigenteTrueAndFechaFinBetweenOrderByFechaFinAsc(LocalDate desde, LocalDate hasta);
}
