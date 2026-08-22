package com.empresa.seguros.model;

import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "archivo_adjunto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArchivoAdjunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_original", length = 255)
    private String nombreOriginal;

    @Column(name = "ruta_almacenamiento", length = 500)
    private String rutaAlmacenamiento;

    /** SHA-256 del contenido del archivo, en hexadecimal (sección 17 del informe). */
    @Column(name = "checksum", length = 64)
    private String checksum;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_entidad", length = 20)
    private TipoEntidadArchivo tipoEntidad;

    @Column(name = "entidad_id")
    private Long entidadId;

    @Column(name = "fecha_subida", nullable = false)
    private LocalDateTime fechaSubida;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subido_por_id")
    @JsonIgnore
    private Usuario subidoPor;

    @Lob
    @Column(name = "datos_extraidos_json", columnDefinition = "TEXT")
    private String datosExtraidosJson;

    @Builder.Default
    @Column(nullable = false)
    private boolean validado = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validado_por_id")
    @JsonIgnore
    private Usuario validadoPor;

    @PrePersist
    protected void onCreate() {
        if (fechaSubida == null) {
            fechaSubida = LocalDateTime.now();
        }
    }
}
