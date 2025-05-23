package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IColeccionesRespository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ColeccionesRepository implements IColeccionesRespository {
    private final Map<Integer, List<ColeccionesOutputDTO>> colecciones = new HashMap<>();
    //              IdFuente , Lista de colecciones
    private final Map<Integer, List<HechoOutputDTO>> hechosPorColeccion = new HashMap<>();
    //            idColeccion , Lista de hechos

    @Override
    public Mono<Void> guardarColecciones(Integer idFuente, List<ColeccionesOutputDTO> colecciones) {
        colecciones.put(idFuente, colecciones);
        return Mono.empty();
    }

    @Override
    public Mono<Void> guardarHechosPorColeccion(Integer idColeccion, List<HechoOutputDTO> hechos) {
        hechosPorColeccion.put(idColeccion, hechos);
        return Mono.empty();
    }
}
