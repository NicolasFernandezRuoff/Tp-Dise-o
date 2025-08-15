package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface IMetaMapaService {

    Flux<HechoDTO> obtenerHechosPorIdMetaMapa(Long idFuente, String categoria,
                                             String fechaReporteDesde, String fechaReporteHasta,
                                             String fechaAcontecimientoDesde, String fechaAcontecimientoHasta,
                                             String ubicacion);
    Flux<ColeccionesOutputDTO> obtenerColeccionesPorIdMetaMapa(Long idFuente);
    Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(Long idFuente, Long idColecion);
    Mono<Void> generarSolicitudDeEliminacion(Long idFuente, SolicitudDeEliminacionDTO solicitudEliminacion);
    Mono<Long> agregarPath(String baseUrl);
    Flux<HechoDTO> obtenerTodosHechosOtroMetaMapa(LocalDateTime fecha);
}