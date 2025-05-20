package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IMetaMapaService {

    Mono<List<HechoOutputDTO>> obtenerHechosOtroMetaMapa(String baseUrl, String categoria,
                                                         String fechaReporteDesde, String fechaReporteHasta,
                                                         String fechaAcontecimientoDesde, String fechaAcontecimientoHasta,
                                                         String ubicacion );


}