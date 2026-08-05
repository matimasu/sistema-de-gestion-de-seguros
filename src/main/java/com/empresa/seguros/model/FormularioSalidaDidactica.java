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
import java.time.LocalTime;

@Entity
@Table(name = "formulario_salida_didactica")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormularioSalidaDidactica extends Formulario {

    @Column(name = "fecha")
    private LocalDate fecha;

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "hora_fin")
    private LocalTime horaFin;

    @Column(name = "nombre_lugar", length = 255)
    private String nombreLugar;

    @Column(name = "direccion_lugar", length = 255)
    private String direccionLugar;

    @Column(name = "cantidad_alumnos")
    private int cantidadAlumnos;

    @Column(name = "cantidad_docentes")
    private int cantidadDocentes;

    @Lob
    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones; // motivo y detalle de la salida/actividad

    @Column(name = "responsable_nombre_cargo", length = 150)
    private String responsableNombreCargo;
}
