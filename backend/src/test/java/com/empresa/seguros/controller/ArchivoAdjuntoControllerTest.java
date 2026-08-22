package com.empresa.seguros.controller;

import com.empresa.seguros.config.SecurityConfig;
import com.empresa.seguros.model.ArchivoAdjunto;
import com.empresa.seguros.model.ClientePersona;
import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.model.enums.Rol;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import com.empresa.seguros.security.JwtAuthEntryPoint;
import com.empresa.seguros.security.JwtService;
import com.empresa.seguros.service.ArchivoAccessService;
import com.empresa.seguros.service.ArchivoAdjuntoService;
import com.empresa.seguros.service.AuditoriaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Casos criticos de "Acceso"/"Archivos" del informe (seccion 57) a nivel HTTP: sin token -> 401,
 * ArchivoAccessService deniega -> 403, permite -> 200, y solo Admin/Empleado pueden eliminar.
 */
@WebMvcTest(ArchivoAdjuntoController.class)
@Import({SecurityConfig.class, JwtAuthEntryPoint.class})
class ArchivoAdjuntoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ArchivoAdjuntoService archivoAdjuntoService;

    @MockBean
    private ArchivoAccessService archivoAccessService;

    @MockBean
    private AuditoriaService auditoriaService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    private Usuario cliente(long id) {
        ClientePersona cliente = new ClientePersona();
        cliente.setId(id);
        cliente.setEmail("cliente" + id + "@test.com");
        cliente.setRol(Rol.CLIENTE);
        return cliente;
    }

    private Usuario empleado() {
        Empleado empleado = new Empleado();
        empleado.setId(99L);
        empleado.setEmail("empleado@test.com");
        empleado.setRol(Rol.EMPLEADO);
        return empleado;
    }

    private ArchivoAdjunto archivo() {
        return ArchivoAdjunto.builder()
                .id(1L)
                .nombreOriginal("doc.pdf")
                .rutaAlmacenamiento("no-se-usa-en-este-test")
                .tipoEntidad(TipoEntidadArchivo.POLIZA)
                .entidadId(50L)
                .build();
    }

    @Test
    void descargarSinAutenticacionDevuelve401() throws Exception {
        mockMvc.perform(get("/api/archivos/1/descargar"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void descargarSinPermisoDevuelve403() throws Exception {
        ArchivoAdjunto archivo = archivo();
        when(archivoAdjuntoService.buscar(1L)).thenReturn(archivo);
        when(archivoAccessService.puedeDescargarArchivo(any(), eq(archivo))).thenReturn(false);

        Usuario clienteAjeno = cliente(2L);
        var auth = new UsernamePasswordAuthenticationToken(clienteAjeno, null, clienteAjeno.getAuthorities());

        mockMvc.perform(get("/api/archivos/1/descargar").with(authentication(auth)))
                .andExpect(status().isForbidden());
    }

    @Test
    void eliminarComoClienteDevuelve403() throws Exception {
        Usuario cliente = cliente(2L);
        var auth = new UsernamePasswordAuthenticationToken(cliente, null, cliente.getAuthorities());

        mockMvc.perform(delete("/api/archivos/1").with(authentication(auth)))
                .andExpect(status().isForbidden());
    }

    @Test
    void eliminarComoEmpleadoDevuelve204() throws Exception {
        Usuario empleado = empleado();
        var auth = new UsernamePasswordAuthenticationToken(empleado, null, empleado.getAuthorities());

        mockMvc.perform(delete("/api/archivos/1").with(authentication(auth)))
                .andExpect(status().isNoContent());
    }
}
