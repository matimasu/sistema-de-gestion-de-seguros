package com.empresa.seguros.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "formulario_cristales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormularioCristales extends Formulario {

    

    @Column(name = "causa_siniestro", length = 100)
    private String causaSiniestro;

    @Column(name = "repuesto_por", length = 50)
    private String repuestoPor; // asegurado / proveedor
}
