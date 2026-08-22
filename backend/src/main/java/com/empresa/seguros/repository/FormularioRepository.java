package com.empresa.seguros.repository;

import com.empresa.seguros.model.Formulario;
import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.EstadoOperativo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

public interface FormularioRepository extends JpaRepository<Formulario, Long>, JpaSpecificationExecutor<Formulario> {
    List<Formulario> findByClienteId(Long clienteId);

    long countByEstadoOperativo(EstadoOperativo estadoOperativo);

    long countByEstadoLectura(EstadoLectura estadoLectura);

    /** Siniestros abiertos (no RESUELTO/RECHAZADO) sin cambios de estado desde `limite` (dashboard de empleado). */
    long countByFechaUltimoCambioEstadoBeforeAndEstadoOperativoNotIn(LocalDateTime limite, List<EstadoOperativo> estadosExcluidos);
}
