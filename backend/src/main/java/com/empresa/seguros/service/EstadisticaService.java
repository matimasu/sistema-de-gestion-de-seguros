package com.empresa.seguros.service;

import com.empresa.seguros.dto.estadistica.EstadisticasResponse;
import com.empresa.seguros.mapper.NombreHelper;
import com.empresa.seguros.model.Formulario;
import com.empresa.seguros.model.Poliza;
import com.empresa.seguros.model.enums.EstadoLectura;
import com.empresa.seguros.repository.FormularioRepository;
import com.empresa.seguros.repository.PolizaRepository;
import lombok.RequiredArgsConstructor;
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

    private final FormularioRepository formularioRepository;
    private final PolizaRepository polizaRepository;

    private static final DateTimeFormatter FECHA_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    @Transactional(readOnly = true)
    public EstadisticasResponse calcular(LocalDate desde, LocalDate hasta, Long clienteId, String tipoSiniestro) {
        List<Formulario> formularios = formularioRepository.findAll().stream()
                .filter(f -> desde == null || !f.getFechaEnvio().toLocalDate().isBefore(desde))
                .filter(f -> hasta == null || !f.getFechaEnvio().toLocalDate().isAfter(hasta))
                .filter(f -> clienteId == null || f.getCliente().getId().equals(clienteId))
                .filter(f -> tipoSiniestro == null || f.getTipoFormulario().name().equalsIgnoreCase(tipoSiniestro))
                .toList();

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
        List<EstadisticasResponse.PolizaPorVencerDTO> porVencer = polizaRepository.findAll().stream()
                .filter(p -> p.getFechaFin() != null && !p.getFechaFin().isBefore(hoy) && !p.getFechaFin().isAfter(limite))
                .sorted(Comparator.comparing(Poliza::getFechaFin))
                .map(p -> EstadisticasResponse.PolizaPorVencerDTO.builder()
                        .polizaId(p.getId())
                        .numeroPoliza(p.getNumeroPoliza())
                        .clienteNombre(NombreHelper.nombreCliente(p.getCliente()))
                        .fechaFin(p.getFechaFin().format(FECHA_FMT))
                        .build())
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
                .build();
    }
}
