package com.empresa.seguros.service;

import com.empresa.seguros.dto.archivo.ArchivoAdjuntoResponse;
import com.empresa.seguros.dto.poliza.PolizaRequest;
import com.empresa.seguros.dto.poliza.PolizaResponse;
import com.empresa.seguros.exception.BusinessRuleException;
import com.empresa.seguros.exception.ForbiddenOperationException;
import com.empresa.seguros.exception.ResourceNotFoundException;
import com.empresa.seguros.model.Cliente;
import com.empresa.seguros.model.Poliza;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.model.enums.Rol;
import com.empresa.seguros.model.enums.TipoEntidadArchivo;
import com.empresa.seguros.model.enums.TipoPoliza;
import com.empresa.seguros.repository.PolizaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PolizaService {

    private final PolizaRepository polizaRepository;
    private final ClienteService clienteService;
    private final ArchivoAdjuntoService archivoAdjuntoService;

    @Transactional
    public PolizaResponse crear(PolizaRequest request) {
        if (polizaRepository.existsByNumeroPoliza(request.getNumeroPoliza())) {
            throw new BusinessRuleException("Ya existe una poliza con ese numero");
        }
        Cliente cliente = clienteService.buscar(request.getClienteId());

        Poliza poliza = Poliza.builder()
                .numeroPoliza(request.getNumeroPoliza())
                .tipoPoliza(request.getTipoPoliza())
                .fechaInicio(request.getFechaInicio())
                .fechaFin(request.getFechaFin())
                .patente(request.getPatente())
                .titularNombre(request.getTitularNombre())
                .titularDni(request.getTitularDni())
                .cliente(cliente)
                .build();
        poliza.setVigente(poliza.estaVigente(LocalDate.now()));

        return toResponse(polizaRepository.save(poliza));
    }

    /**
     * Trae, en una sola consulta adicional (no una por poliza), los archivos de cada poliza del
     * cliente — evita el N+1 que tenia "Mis polizas" en el frontend (seccion 13 del informe).
     */
    @Transactional(readOnly = true)
    public List<PolizaResponse> listarPorCliente(Long clienteId, Usuario solicitante) {
        validarAccesoCliente(clienteId, solicitante);
        List<Poliza> polizas = polizaRepository.findByClienteId(clienteId);
        Map<Long, List<ArchivoAdjuntoResponse>> archivosPorPoliza = archivoAdjuntoService.listarPorEntidades(
                TipoEntidadArchivo.POLIZA, polizas.stream().map(Poliza::getId).toList());
        return polizas.stream()
                .map(p -> toResponse(p, archivosPorPoliza.getOrDefault(p.getId(), Collections.emptyList())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PolizaResponse> listarTodas() {
        return polizaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PolizaResponse obtener(Long id, Usuario solicitante) {
        Poliza poliza = buscar(id);
        validarAccesoCliente(poliza.getCliente().getId(), solicitante);
        return toResponse(poliza);
    }

    public Poliza buscar(Long id) {
        return polizaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poliza no encontrada: " + id));
    }

    /** Solo puede ver/descargar una poliza: el cliente titular, un Empleado o un Admin (seccion 6). */
    public void validarAccesoCliente(Long clienteIdDeLaPoliza, Usuario solicitante) {
        if (solicitante.getRol() == Rol.CLIENTE && !solicitante.getId().equals(clienteIdDeLaPoliza)) {
            throw new ForbiddenOperationException("No podes acceder a polizas de otro cliente");
        }
    }

    @Transactional
    public PolizaResponse actualizar(Long id, PolizaRequest request) {
        Poliza poliza = buscar(id);
        if (request.getFechaInicio() != null) poliza.setFechaInicio(request.getFechaInicio());
        if (request.getFechaFin() != null) poliza.setFechaFin(request.getFechaFin());
        if (request.getTipoPoliza() != null) poliza.setTipoPoliza(request.getTipoPoliza());
        poliza.setVigente(poliza.estaVigente(LocalDate.now()));
        return toResponse(polizaRepository.save(poliza));
    }

    @Transactional
    public PolizaResponse actualizarRutaArchivo(Long id, String ruta) {
        Poliza poliza = buscar(id);
        poliza.setRutaArchivoPdf(ruta);
        return toResponse(polizaRepository.save(poliza));
    }

    /** Recalcula el flag `vigente` de todas las polizas comparando fechaFin con hoy (job diario, ver seccion 3). */
    @Transactional
    public void recalcularVigencias() {
        LocalDate hoy = LocalDate.now();
        List<Poliza> polizas = polizaRepository.findAll();
        for (Poliza poliza : polizas) {
            boolean vigente = poliza.estaVigente(hoy);
            if (poliza.isVigente() != vigente) {
                poliza.setVigente(vigente);
            }
        }
        polizaRepository.saveAll(polizas);
    }

    /**
     * Entre las polizas vigentes de un cliente para un tipo dado, se toma como referencia
     * la de vencimiento (fechaFin) mas lejano. Ej: si hay dos polizas de RESPONSABILIDAD_CIVIL
     * vigentes, se usa la que vence mas tarde.
     */
    public Poliza buscarVigentePorTipo(Long clienteId, TipoPoliza tipoPoliza) {
        return polizaRepository.findByClienteIdAndTipoPoliza(clienteId, tipoPoliza).stream()
                .filter(p -> p.estaVigente(LocalDate.now()))
                .max(Comparator.comparing(Poliza::getFechaFin))
                .orElse(null);
    }

    /** Todas las patentes que aparecen en las polizas de Automotores del cliente (para el desplegable del form). */
    @Transactional(readOnly = true)
    public List<PolizaResponse> listarPolizasAutomotores(Long clienteId) {
        return polizaRepository.findByClienteIdAndTipoPoliza(clienteId, TipoPoliza.AUTOMOTORES)
                .stream().map(this::toResponse).toList();
    }

    /**
     * Poliza vigente de Automotores para una patente puntual. Si el cliente tiene mas de una
     * poliza vigente para ese mismo vehiculo (misma patente), se toma la de vencimiento mas
     * lejano — mismo criterio que buscarVigentePorTipo. Si tiene varias patentes distintas,
     * cada una se resuelve de forma independiente (no hay conflicto entre vehiculos distintos).
     */
    public Poliza buscarVigentePorPatente(Long clienteId, String patente) {
        return polizaRepository.findByClienteIdAndPatente(clienteId, patente).stream()
                .filter(p -> p.estaVigente(LocalDate.now()))
                .max(Comparator.comparing(Poliza::getFechaFin))
                .orElse(null);
    }

    public PolizaResponse toResponse(Poliza poliza) {
        return toResponse(poliza, null);
    }

    private PolizaResponse toResponse(Poliza poliza, List<ArchivoAdjuntoResponse> archivos) {
        return PolizaResponse.builder()
                .id(poliza.getId())
                .numeroPoliza(poliza.getNumeroPoliza())
                .tipoPoliza(poliza.getTipoPoliza())
                .fechaInicio(poliza.getFechaInicio())
                .fechaFin(poliza.getFechaFin())
                .vigente(poliza.estaVigente(LocalDate.now()))
                .rutaArchivoPdf(poliza.getRutaArchivoPdf())
                .patente(poliza.getPatente())
                .titularNombre(poliza.getTitularNombre())
                .titularDni(poliza.getTitularDni())
                .clienteId(poliza.getCliente().getId())
                .clienteNombre(clienteService.nombreCompleto(poliza.getCliente()))
                .archivos(archivos)
                .build();
    }
}
