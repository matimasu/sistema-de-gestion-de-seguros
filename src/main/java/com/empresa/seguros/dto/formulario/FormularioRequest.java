package com.empresa.seguros.dto.formulario;

import com.empresa.seguros.model.enums.TipoFormulario;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO unico de entrada para los 5 tipos de formulario. El campo `tipoFormulario`
 * determina que subconjunto de campos usa el service (los demas se ignoran).
 * Nota: numeroPoliza / datos de poliza NO se piden aca: se resuelven automaticamente
 * en el back segun la patente (Automotores) o segun el clienteId + tipoPoliza correspondiente.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormularioRequest {

    @NotNull
    private TipoFormulario tipoFormulario;

    @NotNull
    private Long clienteId;

    /** Requerido solo para Automotores (para resolver la poliza automaticamente). Opcional para el resto. */
    private Long polizaId;

    // ---- Campos comunes ----
    private LocalDate fechaSiniestro;
    private LocalTime horaSiniestro;
    private String provincia;
    private String localidad;
    private String direccion;
    private String detalleHecho;

    // ---- Automotores ----
    private String patente;
    private String tipoDireccion;
    private String tipoLugar;
    private String tipoSiniestro;
    private String causaSiniestro; // reutilizado tambien por Incendio / Cristales / RC
    private Boolean destruccionTotalPosible;
    private String magnitudDano;
    private Boolean vehiculoCircula;
    private String detalleDanos;
    private String partesAfectadas;
    private String estadoTiempo;
    private String tipoSenalizacion;
    private String estadoSenalizacion;
    private String tipoCalzada;
    private String estadoCalzada;
    private Boolean actaPolicial;
    private String numeroActa;
    private String comisaria;
    private String secretaria;
    private Integer cantidadTerceros;
    private Boolean titularConducia;
    private Boolean titularDenuncia;
    private String contacto;
    private String telefonoContacto;
    private Boolean tieneDatosTercero;
    private String tercTipo;
    private String tercApellidoNombre;
    private String tercTipoDocumento;
    private String tercNumeroDocumento;
    private String tercSexo;
    private String tercTelefono;
    private String tercCorreo;
    private String tercCodigoPostal;
    private String tercProvincia;
    private String tercLocalidad;
    private String tercVehiculoMarca;
    private String tercVehiculoAnio;
    private String tercVehiculoPatente;
    private String tercVehiculoTipo;
    private String tercUsoVehiculo;
    private String tercNroChasisMotor;
    private String tercCompaniaSeguro;
    private String tercDescripcionDanos;

    // ---- Cristales ----
    private String repuestoPor;

    // ---- Responsabilidad Civil ----
    private String nombreAlumno;
    private LocalDate fechaNacimientoAlumno;
    private String dniAlumno;
    private String gradoAnio;
    private LocalDate fechaAccidente;
    private String causaAccidente;
    private String lugarAccidente;
    private String consecuenciasAccidente;

    // ---- Salida didactica ----
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String nombreLugar;
    private String direccionLugar;
    private Integer cantidadAlumnos;
    private Integer cantidadDocentes;
    private String observaciones;
    private String responsableNombreCargo;
}
