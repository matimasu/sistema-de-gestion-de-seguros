package com.empresa.seguros.repository;

import com.empresa.seguros.model.Poliza;
import com.empresa.seguros.model.enums.TipoPoliza;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PolizaRepository extends JpaRepository<Poliza, Long> {
    List<Poliza> findByClienteId(Long clienteId);
    List<Poliza> findByClienteIdAndTipoPoliza(Long clienteId, TipoPoliza tipoPoliza);
    boolean existsByNumeroPoliza(String numeroPoliza);
    List<Poliza> findByClienteIdAndPatente(Long clienteId, String patente);
}
