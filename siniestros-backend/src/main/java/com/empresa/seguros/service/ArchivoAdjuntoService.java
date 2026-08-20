package com.empresa.seguros.service;

import com.empresa.seguros.dto.archivo.ArchivoAdjuntoResponse;
import com.empresa.seguros.exception.ResourceNotFoundException;
import com.empresa.seguros.model.ArchivoAdjunto;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import com.empresa.seguros.repository.ArchivoAdjuntoRepository;
import lombok.RequiredArgsConstructor;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Guarda los archivos en el sistema de archivos local del servidor
 * (/almacenamiento/polizas/... o /almacenamiento/formularios/...) y extrae
 * un texto plano basico con Apache Tika como punto de partida de
 * `datos_extraidos_json` (seccion 6 de la documentacion). La confirmacion final
 * de esos datos la hace Empleado/Admin desde la pantalla de "revisar y validar".
 */
@Service
@RequiredArgsConstructor
public class ArchivoAdjuntoService {

    private final ArchivoAdjuntoRepository archivoAdjuntoRepository;

    @Value("${app.storage.base-path}")
    private String basePath;

    @Value("${app.storage.polizas-subdir}")
    private String polizasSubdir;

    @Value("${app.storage.formularios-subdir}")
    private String formulariosSubdir;

    private final Tika tika = new Tika();

    @Transactional
    public ArchivoAdjuntoResponse subir(MultipartFile file, TipoEntidadArchivo tipoEntidad, Long entidadId, Usuario subidoPor) {
        try {
            String subdir = tipoEntidad == TipoEntidadArchivo.POLIZA ? polizasSubdir : formulariosSubdir;
            Path dir = Path.of(basePath, subdir, String.valueOf(entidadId));
            Files.createDirectories(dir);

            String nombreOriginal = file.getOriginalFilename() != null ? file.getOriginalFilename() : "archivo";
            String extension = nombreOriginal.contains(".") ? nombreOriginal.substring(nombreOriginal.lastIndexOf('.')) : "";
            String nombreArchivo = UUID.randomUUID() + extension;
            Path destino = dir.resolve(nombreArchivo);

            try (InputStream is = file.getInputStream()) {
                Files.copy(is, destino, StandardCopyOption.REPLACE_EXISTING);
            }

            String datosExtraidos = extraerTextoBasico(destino);

            ArchivoAdjunto.ArchivoAdjuntoBuilder builder = ArchivoAdjunto.builder()
                    .nombreOriginal(nombreOriginal)
                    .rutaAlmacenamiento(destino.toString().replace("\\", "/"))
                    .tipoEntidad(tipoEntidad)
                    .entidadId(entidadId)
                    .fechaSubida(LocalDateTime.now())
                    .subidoPor(subidoPor)
                    .datosExtraidosJson(datosExtraidos)
                    .validado(false);

            ArchivoAdjunto guardado = archivoAdjuntoRepository.save(builder.build());
            return toResponse(guardado);
        } catch (IOException ex) {
            throw new RuntimeException("Error al guardar el archivo: " + ex.getMessage(), ex);
        }
    }

    private String extraerTextoBasico(Path archivo) {
        try {
            String texto = tika.parseToString(archivo);
            String recortado = texto == null ? "" : texto.strip();
            if (recortado.length() > 2000) {
                recortado = recortado.substring(0, 2000);
            }
            return "{\"textoExtraido\":" + escapeJson(recortado) + "}";
        } catch (Exception ex) {
            // No bloquea la subida si Tika no puede leer el archivo (ej. formato no soportado)
            return "{\"textoExtraido\":null,\"error\":" + escapeJson(ex.getMessage()) + "}";
        }
    }

    private String escapeJson(String value) {
        if (value == null) return "null";
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ") + "\"";
    }

    @Transactional(readOnly = true)
    public List<ArchivoAdjuntoResponse> listarPorEntidad(TipoEntidadArchivo tipoEntidad, Long entidadId) {
        return archivoAdjuntoRepository.findByTipoEntidadAndEntidadId(tipoEntidad, entidadId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ArchivoAdjuntoResponse validar(Long id, boolean validado, String datosCorregidos, Usuario validadoPor) {
        ArchivoAdjunto archivo = archivoAdjuntoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Archivo no encontrado: " + id));
        archivo.setValidado(validado);
        archivo.setValidadoPor(validadoPor);
        if (datosCorregidos != null && !datosCorregidos.isBlank()) {
            archivo.setDatosExtraidosJson(datosCorregidos);
        }
        return toResponse(archivoAdjuntoRepository.save(archivo));
    }

    private ArchivoAdjuntoResponse toResponse(ArchivoAdjunto archivo) {
        String rutaRelativa = archivo.getRutaAlmacenamiento();
        String url = "/almacenamiento/" + rutaRelativa.substring(rutaRelativa.replace("\\", "/").indexOf(
                archivo.getTipoEntidad() == TipoEntidadArchivo.POLIZA ? polizasSubdir : formulariosSubdir));

        return ArchivoAdjuntoResponse.builder()
                .id(archivo.getId())
                .nombreOriginal(archivo.getNombreOriginal())
                .url(url)
                .tipoEntidad(archivo.getTipoEntidad())
                .entidadId(archivo.getEntidadId())
                .fechaSubida(archivo.getFechaSubida())
                .subidoPorEmail(archivo.getSubidoPor() != null ? archivo.getSubidoPor().getEmail() : null)
                .datosExtraidosJson(archivo.getDatosExtraidosJson())
                .validado(archivo.isValidado())
                .validadoPorEmail(archivo.getValidadoPor() != null ? archivo.getValidadoPor().getEmail() : null)
                .build();
    }
}
