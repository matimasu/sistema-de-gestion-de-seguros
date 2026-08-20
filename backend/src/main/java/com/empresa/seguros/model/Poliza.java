package com.empresa.seguros.model;

import com.empresa.seguros.model.enums.TipoPoliza;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "poliza")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Poliza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "numero_poliza", nullable = false, unique = true, length = 50)
    private String numeroPoliza;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_poliza", nullable = false, length = 30)
    private TipoPoliza tipoPoliza;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Builder.Default
    @Column(nullable = false)
    private boolean vigente = true;

    @Column(name = "ruta_archivo_pdf", length = 500)
    private String rutaArchivoPdf;

    /**
     * Campos usados solo cuando tipoPoliza = AUTOMOTORES, para poder autocompletar
     * el formulario de siniestro en base a la patente elegida (seccion 4.1 de la doc).
     * No estaban en el ER original: se agregan aca porque el negocio los requiere
     * y no tiene sentido pedirselos de nuevo al cliente en el formulario.
     */
    @Column(length = 20)
    private String patente;

    @Column(name = "titular_nombre", length = 150)
    private String titularNombre;

    @Column(name = "titular_dni", length = 20)
    private String titularDni;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    @JsonIgnore
    private Cliente cliente;

    @Builder.Default
    @JsonIgnore
    @OneToMany(mappedBy = "poliza")
    private List<Formulario> formularios = new ArrayList<>();

    /** Vigencia real a una fecha dada (independiente del flag persistido). */
    public boolean estaVigente(LocalDate fecha) {
        if (fecha == null) fecha = LocalDate.now();
        return fechaFin != null && !fecha.isAfter(fechaFin)
                && (fechaInicio == null || !fecha.isBefore(fechaInicio));
    }
}
