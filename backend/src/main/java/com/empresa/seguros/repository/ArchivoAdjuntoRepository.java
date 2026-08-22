package com.empresa.seguros.repository;

import com.empresa.seguros.model.ArchivoAdjunto;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArchivoAdjuntoRepository extends JpaRepository<ArchivoAdjunto, Long> {
    List<ArchivoAdjunto> findByTipoEntidadAndEntidadId(TipoEntidadArchivo tipoEntidad, Long entidadId);

    /** Trae los archivos de varias entidades en una sola consulta (evita N+1, seccion 13 del informe). */
    List<ArchivoAdjunto> findByTipoEntidadAndEntidadIdIn(TipoEntidadArchivo tipoEntidad, List<Long> entidadIds);

    long countByTipoEntidadAndEntidadId(TipoEntidadArchivo tipoEntidad, Long entidadId);

    /** Deteccion de duplicados via checksum (seccion 17 del informe). */
    boolean existsByTipoEntidadAndEntidadIdAndChecksum(TipoEntidadArchivo tipoEntidad, Long entidadId, String checksum);
}
