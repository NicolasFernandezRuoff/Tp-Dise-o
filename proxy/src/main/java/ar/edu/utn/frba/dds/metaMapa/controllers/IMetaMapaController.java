package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


public interface IMetaMapaController {
    Flux<HechoDTO> obtenerHechosMetaMapa(String updatedAt);
    Flux<HechoDTO> obtenerHechosPorIdMetaMapa(Long idFuente, String categoria, String fechaReporteDesde, String fechaReporteHasta, String fechaAcontecimientoDesde, String fechaAcontecimientoHasta, String ubicacion);
    Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(Long idFuente, Long idColeccion);
    Mono<Long> agregarPath(String baseUrl);
    Flux<ColeccionesOutputDTO> obtenerColeccionesPorIdMetaMapa(Long idFuente);
    Mono<Void> generarSolicitudDeEliminacion(Long idFuente, SolicitudDeEliminacionDTO solicitud);
    String test();
}