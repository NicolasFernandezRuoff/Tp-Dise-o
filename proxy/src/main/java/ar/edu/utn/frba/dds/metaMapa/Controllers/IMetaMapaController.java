package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudEliminacion;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


public interface IMetaMapaController {
    Flux<HechoDTO> obtenerTodosLosHechosMetaMapa(String updatedAt);
    Flux<HechoDTO> obtenerHechosOtroMetaMapa(
            Long idFuente,
            String categoria,
            String fechaReporteDesde,
            String fechaReporteHasta,
            String fechaAcontecimientoDesde,
            String fechaAcontecimientoHasta,
            String ubicacion
    );
    Mono<Long> guardarPath(String baseUrl);
    Flux<ColeccionesOutputDTO> obtenerColeccionesOtroMetaMapa(Long idFuente);
    Flux<HechoDTO> obtenerHechoOtroMetaMapa(Long idFuente, Long idColeccion);
    Mono<Void> obtenerHechoOtroMetaMapa(Long idFuente, SolicitudEliminacion solicitud);
    String test();
}