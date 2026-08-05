package com.empresa.seguros.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Formulario de siniestro de Automotores.
 * Nota de diseño: el bloque de "tercero" se modela como columnas planas (terc_*)
 * porque el formulario admite como maximo UN tercero por siniestro (checkbox unico,
 * sin opcion de "agregar otro"). Si a futuro se permite mas de un tercero, migrar
 * a una tabla `tercero` con FK a formulario_automotores_id.
 */
@Entity
@Table(name = "formulario_automotores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormularioAutomotores extends Formulario {

    @Column(length = 20)
    private String patente;

    @Column(name = "nombre_titular_poliza", length = 150)
    private String nombreTitularPoliza;

    @Column(name = "dni_titular_poliza", length = 20)
    private String dniTitularPoliza;

    @Column(name = "tipo_direccion", length = 50)
    private String tipoDireccion; // autopista, avenida, bocacalle, calle, ruta, otros

    @Column(name = "tipo_lugar", length = 50)
    private String tipoLugar; // playa estacionamiento / otro

    @Column(name = "tipo_siniestro", length = 50)
    private String tipoSiniestro; // choque, robo total/parcial, daño solo cristales, robo de ruedas, intento de robo

    @Column(name = "causa_siniestro", length = 50)
    private String causaSiniestro; // choque, granizo, inundacion, incendio parcial/total, vuelco, otras causas

    @Column(name = "destruccion_total_posible")
    private Boolean destruccionTotalPosible;

    @Column(name = "magnitud_dano", length = 30)
    private String magnitudDano; // leve, medio, grave, sin daños

    @Column(name = "vehiculo_circula")
    private Boolean vehiculoCircula;

    @Lob
    @Column(name = "detalle_danos", columnDefinition = "TEXT")
    private String detalleDanos;

    @Column(name = "partes_afectadas", length = 255)
    private String partesAfectadas; // cristales laterales, luneta, parabrisa, otros

    @Column(name = "estado_tiempo", length = 30)
    private String estadoTiempo; // granizo, lluvia, niebla, nieve, seco

    @Column(name = "tipo_senalizacion", length = 50)
    private String tipoSenalizacion; // otros, violada/no violada: barrera, cartel pare, semaforo

    @Column(name = "estado_senalizacion", length = 50)
    private String estadoSenalizacion;

    @Column(name = "tipo_calzada", length = 30)
    private String tipoCalzada; // asfalto, ripio/tierra, otros

    @Column(name = "estado_calzada", length = 30)
    private String estadoCalzada; // humedo, seco, otros

    @Column(name = "acta_policial")
    private Boolean actaPolicial;

    @Column(name = "numero_acta", length = 50)
    private String numeroActa;

    @Column(length = 100)
    private String comisaria;

    @Column(length = 100)
    private String secretaria;

    @Column(name = "cantidad_terceros")
    private Integer cantidadTerceros;

    @Column(name = "titular_conducia")
    private Boolean titularConducia;

    @Column(name = "titular_denuncia")
    private Boolean titularDenuncia;

    @Column(length = 150)
    private String contacto;

    @Column(name = "telefono_contacto", length = 40)
    private String telefonoContacto;

    // ---- Bloque opcional de datos del tercero (checkbox tieneDatosTercero) ----

    @Column(name = "tiene_datos_tercero", nullable = false)
    private boolean tieneDatosTercero = false;

    @Column(name = "terc_tipo", length = 50)
    private String tercTipo; // automovil, moto, peaton, ciclista, vivienda, pasajero transportado por asegurado/otro, colectivo, camion, otro bien

    @Column(name = "terc_apellido_nombre", length = 150)
    private String tercApellidoNombre;

    @Column(name = "terc_tipo_documento", length = 30)
    private String tercTipoDocumento;

    @Column(name = "terc_numero_documento", length = 30)
    private String tercNumeroDocumento;

    @Column(name = "terc_sexo", length = 15)
    private String tercSexo;

    @Column(name = "terc_telefono", length = 40)
    private String tercTelefono;

    @Column(name = "terc_correo", length = 150)
    private String tercCorreo;

    @Column(name = "terc_codigo_postal", length = 20)
    private String tercCodigoPostal;

    @Column(name = "terc_provincia", length = 100)
    private String tercProvincia;

    @Column(name = "terc_localidad", length = 100)
    private String tercLocalidad;

    @Column(name = "terc_vehiculo_marca", length = 100)
    private String tercVehiculoMarca;

    @Column(name = "terc_vehiculo_anio", length = 10)
    private String tercVehiculoAnio;

    @Column(name = "terc_vehiculo_patente", length = 20)
    private String tercVehiculoPatente;

    @Column(name = "terc_vehiculo_tipo", length = 50)
    private String tercVehiculoTipo;

    @Column(name = "terc_uso_vehiculo", length = 100)
    private String tercUsoVehiculo;

    @Column(name = "terc_nro_chasis_motor", length = 100)
    private String tercNroChasisMotor;

    @Column(name = "terc_compania_seguro", length = 150)
    private String tercCompaniaSeguro;

    @Lob
    @Column(name = "terc_descripcion_danos", columnDefinition = "TEXT")
    private String tercDescripcionDanos;
}
