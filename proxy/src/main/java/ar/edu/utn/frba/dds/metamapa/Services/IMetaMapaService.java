package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudEliminacion;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface IMetaMapaService {

    Flux<HechoDTO> obtenerHechosOtroMetaMapa(Long idFuente, String categoria,
                                             String fechaReporteDesde, String fechaReporteHasta,
                                             String fechaAcontecimientoDesde, String fechaAcontecimientoHasta,
                                             String ubicacion);
    Flux<ColeccionesOutputDTO> obtenerColeccionesOtroMetaMapa(Long idFuente);
    Flux<HechoDTO> obtenerHechosPorIdDeColeccion(Long idFuente, Long idColecion);
    Mono<Void> generarSolicitudDeEliminacion(Long idFuente, SolicitudEliminacion solicitudEliminacion);
    Mono<Long> agregarPath(String baseUrl);
    Flux<HechoDTO> obtenerTodosHechosOtroMetaMapa(LocalDateTime fecha);
}