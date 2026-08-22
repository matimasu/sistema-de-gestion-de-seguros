package com.empresa.seguros.repository;

import com.empresa.seguros.model.HistorialFormulario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialFormularioRepository extends JpaRepository<HistorialFormulario, Long> {
    List<HistorialFormulario> findByFormularioIdOrderByFechaAsc(Long formularioId);
}
