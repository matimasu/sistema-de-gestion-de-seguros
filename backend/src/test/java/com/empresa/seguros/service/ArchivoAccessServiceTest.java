package com.empresa.seguros.service;

import com.empresa.seguros.exception.ForbiddenOperationException;
import com.empresa.seguros.model.Administrador;
import com.empresa.seguros.model.ArchivoAdjunto;
import com.empresa.seguros.model.ClientePersona;
import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.model.enums.Rol;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Cubre los casos criticos de "Acceso" del informe (seccion 57): un cliente no puede ver/descargar
 * archivos de otro cliente, si puede ver los propios, y Empleado/Admin pueden ver cualquiera.
 */
@ExtendWith(MockitoExtension.class)
class ArchivoAccessServiceTest {

    @Mock
    private PolizaService polizaService;

    @Mock
    private FormularioService formularioService;

    private ArchivoAccessService archivoAccessService;

    @BeforeEach
    void setUp() {
        archivoAccessService = new ArchivoAccessService(polizaService, formularioService);
    }

    private Usuario clienteConId(long id) {
        ClientePersona cliente = new ClientePersona();
        cliente.setId(id);
        cliente.setRol(Rol.CLIENTE);
        return cliente;
    }

    private Usuario empleado() {
        Empleado empleado = new Empleado();
        empleado.setId(99L);
        empleado.setRol(Rol.EMPLEADO);
        return empleado;
    }

    private Usuario administrador() {
        Administrador admin = new Administrador();
        admin.setId(1L);
        admin.setRol(Rol.ADMINISTRADOR);
        return admin;
    }

    private ArchivoAdjunto archivoDe(TipoEntidadArchivo tipo, long entidadId) {
        return ArchivoAdjunto.builder().id(1L).tipoEntidad(tipo).entidadId(entidadId).build();
    }

    @Test
    void clienteNoPuedeVerArchivoDePolizaAjena() {
        ArchivoAdjunto archivo = archivoDe(TipoEntidadArchivo.POLIZA, 50L);
        Usuario clienteB = clienteConId(2L);
        when(polizaService.obtener(eq(50L), eq(clienteB)))
                .thenThrow(new ForbiddenOperationException("No podes acceder a polizas de otro cliente"));

        assertThat(archivoAccessService.puedeVerArchivo(clienteB, archivo)).isFalse();
        assertThat(archivoAccessService.puedeDescargarArchivo(clienteB, archivo)).isFalse();
    }

    @Test
    void clientePuedeVerArchivoDeSuPropiaPoliza() {
        ArchivoAdjunto archivo = archivoDe(TipoEntidadArchivo.POLIZA, 50L);
        Usuario clienteDueno = clienteConId(50L);
        when(polizaService.obtener(eq(50L), eq(clienteDueno))).thenReturn(null);

        assertThat(archivoAccessService.puedeVerArchivo(clienteDueno, archivo)).isTrue();
    }

    @Test
    void clienteNoPuedeVerArchivoDeFormularioAjeno() {
        ArchivoAdjunto archivo = archivoDe(TipoEntidadArchivo.FORMULARIO, 70L);
        Usuario clienteB = clienteConId(2L);
        when(formularioService.obtener(eq(70L), eq(clienteB)))
                .thenThrow(new ForbiddenOperationException("No podes acceder a un formulario de otro cliente"));

        assertThat(archivoAccessService.puedeVerArchivo(clienteB, archivo)).isFalse();
    }

    @Test
    void clientePuedeVerArchivoDeSuPropioFormulario() {
        ArchivoAdjunto archivo = archivoDe(TipoEntidadArchivo.FORMULARIO, 70L);
        Usuario clienteDueno = clienteConId(70L);
        when(formularioService.obtener(eq(70L), eq(clienteDueno))).thenReturn(null);

        assertThat(archivoAccessService.puedeVerArchivo(clienteDueno, archivo)).isTrue();
    }

    @Test
    void empleadoYAdminPuedenVerCualquierArchivo() {
        ArchivoAdjunto archivoPoliza = archivoDe(TipoEntidadArchivo.POLIZA, 50L);
        when(polizaService.obtener(eq(50L), any())).thenReturn(null);

        assertThat(archivoAccessService.puedeVerArchivo(empleado(), archivoPoliza)).isTrue();
        assertThat(archivoAccessService.puedeVerArchivo(administrador(), archivoPoliza)).isTrue();
    }

    @Test
    void soloAdminYEmpleadoPuedenValidar() {
        ArchivoAdjunto archivo = archivoDe(TipoEntidadArchivo.POLIZA, 50L);

        assertThat(archivoAccessService.puedeValidarArchivo(administrador(), archivo)).isTrue();
        assertThat(archivoAccessService.puedeValidarArchivo(empleado(), archivo)).isTrue();
        assertThat(archivoAccessService.puedeValidarArchivo(clienteConId(1L), archivo)).isFalse();
    }
}
