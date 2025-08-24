package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.ColeccionNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAgregacionService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.FuenteMapper;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AgregacionService implements IAgregacionService {
    private static final Logger logger = LoggerFactory.getLogger(AgregacionService.class);
    private final IAgregacionRepository agregacionRepository;

    public AgregacionService(IAgregacionRepository agregacionRepository) {
        this.agregacionRepository = agregacionRepository;
    }

    @Override
    public Mono<List<HechoDTO>> getHechosByColeccion(String coleccionId) {
        logger.debug("Obteniendo todos los hechos de la colección: {}", coleccionId);
        return getHechosByColeccionConFiltro(coleccionId, null);
    }

    @Override
    public Mono<List<HechoDTO>> getHechosConsensuados(String coleccionId) {
        logger.debug("Obteniendo hechos consensuados de la colección: {}", coleccionId);
        return getHechosByColeccionConFiltro(coleccionId, true);
    }

    @Override
    public Mono<List<HechoDTO>> getHechosNoConsensuados(String coleccionId) {
        logger.debug("Obteniendo hechos no consensuados de la colección: {}", coleccionId);
        return getHechosByColeccionConFiltro(coleccionId, false);
    }

    @Override
    public Mono<List<HechoDTO>> getHechosByColeccionConFiltro(String coleccionId, Boolean consensuado) {
        logger.debug("Obteniendo hechos de colección {} con filtro consensuado: {}", coleccionId, consensuado);

        return this.agregacionRepository.findColeccionById(coleccionId)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(coleccionId)))
                .flatMap(coleccion -> {
                    List<Fuente> fuentes= coleccion.getFuentes();
                    return agregacionRepository.
                            findHechosPerCollection(coleccionId)
                            .map(hechos -> hechos.stream()
                                    .filter(coleccion::hechoCumpleCriterio)
                                    .filter(hecho -> consensuado == null || hecho.isConsensuado() == consensuado)
                                    .map(HechoMapper::toDTO)
                                    .collect(Collectors.toList())
                            );
                })
                .doOnSuccess(hechos -> logger.debug("Encontrados {} hechos para colección {}",
                        hechos.size(), coleccionId))
                .doOnError(error -> logger.error("Error obteniendo hechos de colección {}: {}",
                        coleccionId, error.getMessage()));
    }
}