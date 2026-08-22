package com.empresa.seguros.dto.formulario;

import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.EstadoOperativo;
import com.empresa.seguros.model.enums.TipoFormulario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** DTO unico de salida para el detalle de cualquiera de los 5 tipos de formulario. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormularioResponse {

    private Long id;
    private TipoFormulario tipoFormulario;
    private Long clienteId;
    private String clienteNombre;
    private Long polizaId;
    private String numeroPoliza;

    private LocalDate fechaSiniestro;
    private LocalTime horaSiniestro;
    private LocalDateTime fechaEnvio;
    private String provincia;
    private String localidad;
    private String direccion;
    private String detalleHecho;

    private EstadoLectura estadoLectura;
    private Long leidoPorId;
    private String leidoPorNombre;
    private LocalDateTime fechaLectura;

    private EstadoOperativo estadoOperativo;
    private Long responsableId;
    private String responsableNombre;
    private LocalDateTime fechaUltimoCambioEstado;
    private String motivoCierre;

    // ---- Automotores ----
    private String patente;
    private String nombreTitularPoliza;
    private String documentoTitularPoliza;
    private String tipoDocumento;
    private String tipoLugar;
    private String tipoSiniestro;
    private String causaSiniestro;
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
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String nombreLugar;
    private Integer cantidadAlumnos;
    private Integer cantidadDocentes;
    private String observaciones;
    private String responsableNombreCargo;
}
