package com.empresa.seguros.repository;

import com.empresa.seguros.model.ClienteEmpresa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteEmpresaRepository extends JpaRepository<ClienteEmpresa, Long> {
    boolean existsByCuit(String cuit);
}
