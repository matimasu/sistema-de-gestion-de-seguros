package com.empresa.seguros.model;

import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.EstadoOperativo;
import com.empresa.seguros.model.enums.TipoFormulario;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Formulario (abstracto): campos comunes a las 5 denuncias de siniestro.
 * Estrategia de herencia JOINED: cada subtipo (Automotores, Incendio, Cristales,
 * ResponsabilidadCivil, SalidaDidactica) tiene su propia tabla con id PK_FK -> formulario.id
 */
@Entity
@Table(name = "formulario")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public abstract class Formulario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_formulario", nullable = false, length = 30)
    private TipoFormulario tipoFormulario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    @JsonIgnore
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poliza_id")
    private Poliza poliza;

    @Column(name = "fecha_siniestro")
    private LocalDate fechaSiniestro;

    @Column(name = "hora_siniestro")
    private LocalTime horaSiniestro;

    @Column(name = "fecha_envio", nullable = false)
    private LocalDateTime fechaEnvio;

    @Column(length = 100)
    private String provincia;

    @Column(length = 100)
    private String localidad;

    @Column(length = 255)
    private String direccion;

    @Lob
    @Column(name = "detalle_hecho", columnDefinition = "TEXT")
    private String detalleHecho;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_lectura", nullable = false, length = 20)
    private EstadoLectura estadoLectura = EstadoLectura.NO_LEIDO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leido_por_id")
    private Usuario leidoPor;

    @Column(name = "fecha_lectura")
    private LocalDateTime fechaLectura;

    /** Estado de workflow del siniestro, independiente de si fue leido o no (seccion 5 del informe). */
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_operativo", nullable = false, length = 30)
    private EstadoOperativo estadoOperativo = EstadoOperativo.NUEVO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private Usuario responsable;

    @Column(name = "fecha_ultimo_cambio_estado")
    private LocalDateTime fechaUltimoCambioEstado;

    @Lob
    @Column(name = "motivo_cierre", columnDefinition = "TEXT")
    private String motivoCierre;

    @PrePersist
    protected void onCreate() {
        if (fechaEnvio == null) {
            fechaEnvio = LocalDateTime.now();
        }
        if (estadoLectura == null) {
            estadoLectura = EstadoLectura.NO_LEIDO;
        }
        if (estadoOperativo == null) {
            estadoOperativo = EstadoOperativo.NUEVO;
        }
        if (fechaUltimoCambioEstado == null) {
            fechaUltimoCambioEstado = LocalDateTime.now();
        }
    }

    // ---- Comportamiento de negocio (bandeja tipo Gmail) ----

    public void marcarLeido(Usuario usuario) {
        this.estadoLectura = EstadoLectura.LEIDO;
        this.leidoPor = usuario;
        this.fechaLectura = LocalDateTime.now();
    }

    public void marcarNoLeido() {
        this.estadoLectura = EstadoLectura.NO_LEIDO;
        this.leidoPor = null;
        this.fechaLectura = null;
    }

    public void marcarRevision() {
        this.estadoLectura = EstadoLectura.EN_REVISION;
    }
}
