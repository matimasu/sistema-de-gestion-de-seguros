package com.empresa.seguros.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "formulario_resp_civil")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormularioResponsabilidadCivil extends Formulario {


    @Column(name = "causa_siniestro", length = 50)
    private String causaSiniestro; // danios_lesiones / danios_materiales

    // --- Solo si causaSiniestro = daños/lesiones ---
    @Column(name = "nombre_alumno", length = 150)
    private String nombreAlumno;

    @Column(name = "fecha_nacimiento_alumno")
    private LocalDate fechaNacimientoAlumno;

    @Column(name = "dni_alumno", length = 20)
    private String dniAlumno;

    @Column(name = "grado_anio", length = 50)
    private String gradoAnio;

    @Column(name = "fecha_accidente")
    private LocalDate fechaAccidente;

    @Column(name = "causa_accidente", length = 255)
    private String causaAccidente;

    @Column(name = "lugar_accidente", length = 255)
    private String lugarAccidente;

    @Lob
    @Column(name = "consecuencias_accidente", columnDefinition = "TEXT")
    private String consecuenciasAccidente;
}
