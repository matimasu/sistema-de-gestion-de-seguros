package com.empresa.seguros.repository;

import com.empresa.seguros.model.ArchivoAdjunto;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArchivoAdjuntoRepository extends JpaRepository<ArchivoAdjunto, Long> {
    List<ArchivoAdjunto> findByTipoEntidadAndEntidadId(TipoEntidadArchivo tipoEntidad, Long entidadId);
}
