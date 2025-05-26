package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudEliminacion;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IMetaMapaService {

    Mono<List<HechoOutputDTO>> obtenerHechosOtroMetaMapa(Integer idFuente, String categoria,
                                                         String fechaReporteDesde, String fechaReporteHasta,
                                                         String fechaAcontecimientoDesde, String fechaAcontecimientoHasta,
                                                         String ubicacion );



    Mono<List<ColeccionesOutputDTO>> obtenerColeccionesOtorMetaMapa(Integer idFuente);

    Mono<List<HechoOutputDTO>> obtenerHechosPorIdDeColeccion(Integer idFuente, Integer idColecion);

    Mono<Void> generarSolicitudDeEliminacion(Integer idFuente, SolicitudEliminacion solicitudEliminacion);

    Mono<Integer> agregarPath(String baseUrl);
}