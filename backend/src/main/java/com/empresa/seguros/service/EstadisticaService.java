package com.empresa.seguros.service;

import com.empresa.seguros.dto.estadistica.EstadisticasResponse;
import com.empresa.seguros.mapper.NombreHelper;
import com.empresa.seguros.model.Formulario;
import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.model.enums.EstadoOperativo;
import com.empresa.seguros.model.enums.TipoFormulario;
import com.empresa.seguros.repository.FormularioRepository;
import com.empresa.seguros.repository.PolizaRepository;
import com.empresa.seguros.repository.spec.FormularioSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * `GET /api/estadisticas?desde=&hasta=&clienteId=&tipoSiniestro=` — un unico endpoint
 * agregable para que el front arme distintos graficos (seccion 8 de la documentacion).
 */
@Service
@RequiredArgsConstructor
public class EstadisticaService {

    private static final List<EstadoOperativo> ESTADOS_CERRADOS = List.of(EstadoOperativo.RESUELTO, EstadoOperativo.RECHAZADO);

    private final FormularioRepository formularioRepository;
    private final PolizaRepository polizaRepository;

    private static final DateTimeFormatter FECHA_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    /**
     * Los filtros (desde/hasta/cliente/tipo) se resuelven en la consulta SQL via Specification,
     * no trayendo toda la tabla a Java (seccion 10 del informe): antes este metodo hacia
     * `formularioRepository.findAll()` y filtraba todo en memoria.
     */
    @Transactional(readOnly = true)
    public EstadisticasResponse calcular(LocalDate desde, LocalDate hasta, Long clienteId, String tipoSiniestro) {
        TipoFormulario tipo = tipoSiniestro != null ? TipoFormulario.valueOf(tipoSiniestro.toUpperCase()) : null;
        Specification<Formulario> spec = Specification.<Formulario>unrestricted()
                .and(FormularioSpecifications.desde(desde != null ? desde.atStartOfDay() : null))
                .and(FormularioSpecifications.hasta(hasta != null ? hasta.atTime(23, 59, 59) : null))
                .and(FormularioSpecifications.clienteId(clienteId))
                .and(FormularioSpecifications.tipoFormulario(tipo));
        List<Formulario> formularios = formularioRepository.findAll(spec);

        long noLeidos = formularios.stream().filter(f -> f.getEstadoLectura() == EstadoLectura.NO_LEIDO).count();
        long leidos = formularios.stream().filter(f -> f.getEstadoLectura() == EstadoLectura.LEIDO).count();
        long enRevision = formularios.stream().filter(f -> f.getEstadoLectura() == EstadoLectura.EN_REVISION).count();

        Map<String, Long> porTipo = formularios.stream()
                .collect(Collectors.groupingBy(f -> f.getTipoFormulario().name(), Collectors.counting()));

        Map<String, Long> porFecha = formularios.stream()
                .collect(Collectors.groupingBy(f -> f.getFechaEnvio().toLocalDate().format(FECHA_FMT), Collectors.counting()));

        List<EstadisticasResponse.ClienteRankingDTO> ranking = formularios.stream()
                .collect(Collectors.groupingBy(f -> f.getCliente().getId(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(10)
                .map(e -> {
                    String nombre = formularios.stream()
                            .filter(f -> f.getCliente().getId().equals(e.getKey()))
                            .findFirst()
                            .map(f -> NombreHelper.nombreCliente(f.getCliente()))
                            .orElse("Cliente #" + e.getKey());
                    return EstadisticasResponse.ClienteRankingDTO.builder()
                            .clienteId(e.getKey())
                            .clienteNombre(nombre)
                            .cantidadFormularios(e.getValue())
                            .build();
                })
                .toList();

        List<EstadisticasResponse.TiempoLecturaEmpleadoDTO> tiempoLectura = formularios.stream()
                .filter(f -> f.getLeidoPor() != null && f.getFechaLectura() != null)
                .collect(Collectors.groupingBy(f -> f.getLeidoPor().getId()))
                .entrySet().stream()
                .map(e -> {
                    List<Formulario> delEmpleado = e.getValue();
                    double promedioMinutos = delEmpleado.stream()
                            .mapToLong(f -> Duration.between(f.getFechaEnvio(), f.getFechaLectura()).toMinutes())
                            .average().orElse(0);
                    return EstadisticasResponse.TiempoLecturaEmpleadoDTO.builder()
                            .empleadoId(e.getKey())
                            .empleadoEmail(delEmpleado.get(0).getLeidoPor().getEmail())
                            .promedioMinutos(Math.round(promedioMinutos * 100.0) / 100.0)
                            .cantidadLeidos(delEmpleado.size())
                            .build();
                })
                .sorted(Comparator.comparing(EstadisticasResponse.TiempoLecturaEmpleadoDTO::getPromedioMinutos))
                .toList();

        LocalDate hoy = LocalDate.now();
        LocalDate limite = hoy.plusDays(30);
        List<EstadisticasResponse.PolizaPorVencerDTO> porVencer = polizaRepository
                .findByVigenteTrueAndFechaFinBetweenOrderByFechaFinAsc(hoy, limite).stream()
                .map(p -> EstadisticasResponse.PolizaPorVencerDTO.builder()
                        .polizaId(p.getId())
                        .numeroPoliza(p.getNumeroPoliza())
                        .clienteNombre(NombreHelper.nombreCliente(p.getCliente()))
                        .fechaFin(p.getFechaFin().format(FECHA_FMT))
                        .build())
                .toList();

        long cerrados = formularios.stream().filter(f -> ESTADOS_CERRADOS.contains(f.getEstadoOperativo())).count();
        long abiertos = formularios.size() - cerrados;
        long resueltos = formularios.stream().filter(f -> f.getEstadoOperativo() == EstadoOperativo.RESUELTO).count();
        long docSolicitada = formularios.stream()
                .filter(f -> f.getEstadoOperativo() == EstadoOperativo.DOCUMENTACION_SOLICITADA).count();

        double tiempoResolucion = formularios.stream()
                .filter(f -> ESTADOS_CERRADOS.contains(f.getEstadoOperativo()) && f.getFechaUltimoCambioEstado() != null)
                .mapToLong(f -> Duration.between(f.getFechaEnvio(), f.getFechaUltimoCambioEstado()).toMinutes())
                .average().orElse(0);

        List<EstadisticasResponse.SiniestroPorEmpleadoDTO> porEmpleado = formularios.stream()
                .filter(f -> f.getResponsable() != null)
                .collect(Collectors.groupingBy(f -> f.getResponsable().getId()))
                .entrySet().stream()
                .map(e -> EstadisticasResponse.SiniestroPorEmpleadoDTO.builder()
                        .empleadoId(e.getKey())
                        .empleadoEmail(e.getValue().get(0).getResponsable().getEmail())
                        .cantidadAsignados(e.getValue().size())
                        .build())
                .sorted(Comparator.comparing(EstadisticasResponse.SiniestroPorEmpleadoDTO::getCantidadAsignados).reversed())
                .toList();

        return EstadisticasResponse.builder()
                .totalFormularios(formularios.size())
                .formulariosNoLeidos(noLeidos)
                .formulariosLeidos(leidos)
                .formulariosEnRevision(enRevision)
                .formulariosPorTipo(porTipo)
                .formulariosPorFecha(porFecha)
                .rankingClientes(ranking)
                .tiempoPromedioLecturaPorEmpleado(tiempoLectura)
                .polizasProximasAVencer(porVencer)
                .siniestrosAbiertos(abiertos)
                .siniestrosCerrados(cerrados)
                .porcentajeResuelto(formularios.isEmpty() ? 0 : Math.round(resueltos * 10000.0 / formularios.size()) / 100.0)
                .porcentajeDocumentacionSolicitada(formularios.isEmpty() ? 0 : Math.round(docSolicitada * 10000.0 / formularios.size()) / 100.0)
                .tiempoPromedioResolucionMinutos(Math.round(tiempoResolucion * 100.0) / 100.0)
                .siniestrosPorEmpleado(porEmpleado)
                .build();
    }
}
