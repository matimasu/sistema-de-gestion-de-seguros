package com.empresa.seguros.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "formulario_incendio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormularioIncendio extends Formulario {

    @Column(name = "causa_siniestro", length = 100)
    private String causaSiniestro; // contenido, daños de la naturaleza, edificio, falta de frío, granizo, impacto de vehículo, rayo, seguro técnico, vandalismo

}
