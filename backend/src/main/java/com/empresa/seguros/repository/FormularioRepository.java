package com.empresa.seguros.repository;

import com.empresa.seguros.model.Formulario;
import com.empresa.seguros.model.enums.EstadoLectura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface FormularioRepository extends JpaRepository<Formulario, Long>, JpaSpecificationExecutor<Formulario> {
    List<Formulario> findByEstadoLecturaOrderByFechaEnvioAsc(EstadoLectura estadoLectura);
    List<Formulario> findByClienteId(Long clienteId);
}
