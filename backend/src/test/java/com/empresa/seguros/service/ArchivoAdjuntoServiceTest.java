package com.empresa.seguros.service;

import com.empresa.seguros.dto.archivo.ArchivoAdjuntoResponse;
import com.empresa.seguros.exception.ArchivoInvalidoException;
import com.empresa.seguros.model.ArchivoAdjunto;
import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.model.Formulario;
import com.empresa.seguros.model.FormularioIncendio;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import com.empresa.seguros.repository.ArchivoAdjuntoRepository;
import com.empresa.seguros.repository.FormularioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Casos criticos de "Archivos" del informe (seccion 16 y 57): solo se aceptan PDF/JPG/PNG cuyo
 * contenido real coincide con el tipo declarado, y se respeta el maximo de archivos por entidad.
 */
@ExtendWith(MockitoExtension.class)
class ArchivoAdjuntoServiceTest {

    @TempDir
    Path tempDir;

    @Mock
    private ArchivoAdjuntoRepository archivoAdjuntoRepository;

    @Mock
    private FormularioRepository formularioRepository;

    @Mock
    private HistorialFormularioService historialFormularioService;

    private ArchivoAdjuntoService archivoAdjuntoService;

    @BeforeEach
    void setUp() {
        archivoAdjuntoService = new ArchivoAdjuntoService(archivoAdjuntoRepository, formularioRepository, historialFormularioService);
        ReflectionTestUtils.setField(archivoAdjuntoService, "basePath", tempDir.toString());
        ReflectionTestUtils.setField(archivoAdjuntoService, "polizasSubdir", "polizas");
        ReflectionTestUtils.setField(archivoAdjuntoService, "formulariosSubdir", "formularios");
        ReflectionTestUtils.setField(archivoAdjuntoService, "maxArchivosPorEntidad", 2);
    }

    private Empleado empleado() {
        Empleado empleado = new Empleado();
        empleado.setId(1L);
        return empleado;
    }

    @Test
    void rechazaExtensionNoPermitida() {
        MockMultipartFile file = new MockMultipartFile("file", "malware.exe", "application/octet-stream", "contenido".getBytes());

        assertThatThrownBy(() -> archivoAdjuntoService.subir(file, TipoEntidadArchivo.FORMULARIO, 1L, empleado()))
                .isInstanceOf(ArchivoInvalidoException.class)
                .hasMessageContaining("no permitido");
    }

    @Test
    void rechazaContenidoQueNoCoincideConLaExtensionDeclarada() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "falso.pdf", "application/pdf", "esto es texto plano, no un pdf real".getBytes());

        assertThatThrownBy(() -> archivoAdjuntoService.subir(file, TipoEntidadArchivo.FORMULARIO, 1L, empleado()))
                .isInstanceOf(ArchivoInvalidoException.class)
                .hasMessageContaining("no coincide");
    }

    @Test
    void aceptaUnPdfValido() {
        byte[] contenidoPdf = "%PDF-1.4\n1 0 obj<< >>endobj\ntrailer<< >>\n%%EOF".getBytes();
        MockMultipartFile file = new MockMultipartFile("file", "poliza.pdf", "application/pdf", contenidoPdf);
        when(archivoAdjuntoRepository.countByTipoEntidadAndEntidadId(TipoEntidadArchivo.FORMULARIO, 1L)).thenReturn(0L);
        when(archivoAdjuntoRepository.save(any(ArchivoAdjunto.class))).thenAnswer(inv -> {
            ArchivoAdjunto guardado = inv.getArgument(0);
            guardado.setId(10L);
            return guardado;
        });

        ArchivoAdjuntoResponse response = archivoAdjuntoService.subir(file, TipoEntidadArchivo.FORMULARIO, 1L, empleado());

        assertThat(response.getNombreOriginal()).isEqualTo("poliza.pdf");
        assertThat(response.getUrl()).isEqualTo("/api/archivos/10/descargar");
        assertThat(response.getDatosExtraidosJson()).isNull();
    }

    @Test
    void subirUnArchivoAUnFormularioRegistraUnaEntradaDeHistorial() {
        byte[] contenidoPdf = "%PDF-1.4\n%%EOF".getBytes();
        MockMultipartFile file = new MockMultipartFile("file", "dni.pdf", "application/pdf", contenidoPdf);
        Formulario formulario = new FormularioIncendio();
        formulario.setId(1L);

        Empleado subidoPor = empleado();
        when(archivoAdjuntoRepository.countByTipoEntidadAndEntidadId(TipoEntidadArchivo.FORMULARIO, 1L)).thenReturn(0L);
        when(archivoAdjuntoRepository.save(any(ArchivoAdjunto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(formularioRepository.findById(1L)).thenReturn(Optional.of(formulario));

        archivoAdjuntoService.subir(file, TipoEntidadArchivo.FORMULARIO, 1L, subidoPor);

        verify(historialFormularioService).registrar(eq(formulario), eq(subidoPor), anyString());
    }

    @Test
    void subirUnArchivoAUnaPolizaNoRegistraHistorialDeFormulario() {
        byte[] contenidoPdf = "%PDF-1.4\n%%EOF".getBytes();
        MockMultipartFile file = new MockMultipartFile("file", "poliza.pdf", "application/pdf", contenidoPdf);
        when(archivoAdjuntoRepository.countByTipoEntidadAndEntidadId(TipoEntidadArchivo.POLIZA, 1L)).thenReturn(0L);
        when(archivoAdjuntoRepository.save(any(ArchivoAdjunto.class))).thenAnswer(inv -> inv.getArgument(0));

        archivoAdjuntoService.subir(file, TipoEntidadArchivo.POLIZA, 1L, empleado());

        verify(historialFormularioService, never()).registrar(any(), any(), anyString());
    }

    @Test
    void rechazaCuandoSeAlcanzaElMaximoDeArchivosPorEntidad() {
        byte[] contenidoPdf = "%PDF-1.4\n%%EOF".getBytes();
        MockMultipartFile file = new MockMultipartFile("file", "poliza.pdf", "application/pdf", contenidoPdf);
        when(archivoAdjuntoRepository.countByTipoEntidadAndEntidadId(TipoEntidadArchivo.FORMULARIO, 1L)).thenReturn(2L);

        assertThatThrownBy(() -> archivoAdjuntoService.subir(file, TipoEntidadArchivo.FORMULARIO, 1L, empleado()))
                .isInstanceOf(ArchivoInvalidoException.class)
                .hasMessageContaining("maximo");
    }
}
