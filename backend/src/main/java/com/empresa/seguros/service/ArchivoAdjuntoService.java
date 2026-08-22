package com.empresa.seguros.service;

import com.empresa.seguros.dto.archivo.ArchivoAdjuntoResponse;
import com.empresa.seguros.exception.ArchivoInvalidoException;
import com.empresa.seguros.exception.ResourceNotFoundException;
import com.empresa.seguros.model.ArchivoAdjunto;
import com.empresa.seguros.model.Formulario;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import com.empresa.seguros.repository.ArchivoAdjuntoRepository;
import com.empresa.seguros.repository.FormularioRepository;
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
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Guarda los archivos adjuntos (polizas y formularios) en el sistema de archivos local del
 * servidor (/almacenamiento/polizas/... o /almacenamiento/formularios/...). No se realiza ningun
 * analisis/extraccion automatica de contenido: el archivo se guarda tal cual y queda pendiente de
 * que un Empleado/Admin lo marque como revisado desde la pantalla de "validar" (ver
 * ArchivoAdjuntoController).
 */
@Service
@RequiredArgsConstructor
public class ArchivoAdjuntoService {

    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of(".pdf", ".jpg", ".jpeg", ".png");
    private static final Set<String> MIME_PERMITIDOS = Set.of("application/pdf", "image/jpeg", "image/png");

    private final ArchivoAdjuntoRepository archivoAdjuntoRepository;
    private final FormularioRepository formularioRepository;
    private final HistorialFormularioService historialFormularioService;

    @Value("${app.storage.base-path}")
    private String basePath;

    @Value("${app.storage.polizas-subdir}")
    private String polizasSubdir;

    @Value("${app.storage.formularios-subdir}")
    private String formulariosSubdir;

    @Value("${app.storage.max-archivos-por-entidad:10}")
    private int maxArchivosPorEntidad;

    private final Tika tika = new Tika();

    @Transactional
    public ArchivoAdjuntoResponse subir(MultipartFile file, TipoEntidadArchivo tipoEntidad, Long entidadId, Usuario subidoPor) {
        validarTipoArchivo(file);
        long existentes = archivoAdjuntoRepository.countByTipoEntidadAndEntidadId(tipoEntidad, entidadId);
        if (existentes >= maxArchivosPorEntidad) {
            throw new ArchivoInvalidoException("Se alcanzo el maximo de " + maxArchivosPorEntidad + " archivos permitidos para este registro");
        }

        try {
            byte[] contenido = file.getBytes();
            String checksum = calcularChecksum(contenido);
            if (archivoAdjuntoRepository.existsByTipoEntidadAndEntidadIdAndChecksum(tipoEntidad, entidadId, checksum)) {
                throw new ArchivoInvalidoException("Ya hay un archivo identico adjunto a este registro");
            }

            String subdir = tipoEntidad == TipoEntidadArchivo.POLIZA ? polizasSubdir : formulariosSubdir;
            Path dir = Path.of(basePath, subdir, String.valueOf(entidadId));
            Files.createDirectories(dir);

            String nombreOriginal = file.getOriginalFilename() != null ? file.getOriginalFilename() : "archivo";
            String extension = extraerExtension(nombreOriginal);
            String nombreArchivo = UUID.randomUUID() + extension;
            Path destino = dir.resolve(nombreArchivo);
            Files.write(destino, contenido);

            ArchivoAdjunto.ArchivoAdjuntoBuilder builder = ArchivoAdjunto.builder()
                    .nombreOriginal(nombreOriginal)
                    .rutaAlmacenamiento(destino.toString().replace("\\", "/"))
                    .checksum(checksum)
                    .tipoEntidad(tipoEntidad)
                    .entidadId(entidadId)
                    .fechaSubida(LocalDateTime.now())
                    .subidoPor(subidoPor)
                    .validado(false);

            ArchivoAdjunto guardado = archivoAdjuntoRepository.save(builder.build());

            if (tipoEntidad == TipoEntidadArchivo.FORMULARIO) {
                Formulario formulario = formularioRepository.findById(entidadId).orElse(null);
                if (formulario != null) {
                    historialFormularioService.registrar(formulario, subidoPor, subidoPor.getEmail() + " adjunto " + nombreOriginal);
                }
            }

            return toResponse(guardado);
        } catch (IOException ex) {
            throw new RuntimeException("Error al guardar el archivo: " + ex.getMessage(), ex);
        }
    }

    private String calcularChecksum(byte[] contenido) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(contenido);
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new RuntimeException("SHA-256 no disponible", ex);
        }
    }

    private void validarTipoArchivo(MultipartFile file) {
        String nombreOriginal = file.getOriginalFilename() != null ? file.getOriginalFilename() : "";
        String extension = extraerExtension(nombreOriginal);
        if (!EXTENSIONES_PERMITIDAS.contains(extension)) {
            throw new ArchivoInvalidoException("Tipo de archivo no permitido. Solo se aceptan PDF, JPG y PNG");
        }

        String mime;
        try (InputStream is = file.getInputStream()) {
            mime = tika.detect(is, nombreOriginal);
        } catch (IOException ex) {
            throw new ArchivoInvalidoException("No se pudo leer el archivo subido");
        }
        if (!MIME_PERMITIDOS.contains(mime)) {
            throw new ArchivoInvalidoException("El contenido del archivo no coincide con un PDF, JPG o PNG valido");
        }
    }

    private String extraerExtension(String nombreOriginal) {
        return nombreOriginal.contains(".")
                ? nombreOriginal.substring(nombreOriginal.lastIndexOf('.')).toLowerCase()
                : "";
    }

    @Transactional(readOnly = true)
    public List<ArchivoAdjuntoResponse> listarPorEntidad(TipoEntidadArchivo tipoEntidad, Long entidadId) {
        return archivoAdjuntoRepository.findByTipoEntidadAndEntidadId(tipoEntidad, entidadId)
                .stream().map(this::toResponse).toList();
    }

    /**
     * Trae los archivos de varias entidades del mismo tipo en una sola consulta, agrupados por
     * entidadId. Usado para evitar el N+1 de "Mis polizas" (seccion 13 del informe): antes se
     * pedian los archivos poliza por poliza desde el frontend.
     */
    @Transactional(readOnly = true)
    public Map<Long, List<ArchivoAdjuntoResponse>> listarPorEntidades(TipoEntidadArchivo tipoEntidad, List<Long> entidadIds) {
        if (entidadIds.isEmpty()) {
            return Map.of();
        }
        return archivoAdjuntoRepository.findByTipoEntidadAndEntidadIdIn(tipoEntidad, entidadIds).stream()
                .map(this::toResponse)
                .collect(Collectors.groupingBy(ArchivoAdjuntoResponse::getEntidadId));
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

    @Transactional
    public void eliminar(Long id) {
        ArchivoAdjunto archivo = archivoAdjuntoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Archivo no encontrado: " + id));
        try {
            Files.deleteIfExists(Path.of(archivo.getRutaAlmacenamiento()));
        } catch (IOException ex) {
            throw new RuntimeException("Error al eliminar el archivo del disco: " + ex.getMessage(), ex);
        }
        archivoAdjuntoRepository.delete(archivo);
    }

    public ArchivoAdjunto buscar(Long id) {
        return archivoAdjuntoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Archivo no encontrado: " + id));
    }

    private ArchivoAdjuntoResponse toResponse(ArchivoAdjunto archivo) {
        return ArchivoAdjuntoResponse.builder()
                .id(archivo.getId())
                .nombreOriginal(archivo.getNombreOriginal())
                .url("/api/archivos/" + archivo.getId() + "/descargar")
                .checksum(archivo.getChecksum())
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
