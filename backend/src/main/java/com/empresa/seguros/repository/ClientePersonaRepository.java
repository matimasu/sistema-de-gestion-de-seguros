package com.empresa.seguros.repository;

import com.empresa.seguros.model.ClientePersona;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientePersonaRepository extends JpaRepository<ClientePersona, Long> {
    boolean existsByDni(String dni);
}
