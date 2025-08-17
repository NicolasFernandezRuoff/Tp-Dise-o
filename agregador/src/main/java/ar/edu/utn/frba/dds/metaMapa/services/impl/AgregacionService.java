package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.ColeccionNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoValidationException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteAdapterFactory;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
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

    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoDTO> saveHecho(HechoDTO hechoDTO) {
        Hecho hechoNuevo = HechoMapper.toDomain(hechoDTO);
        return agregacionRepository.saveHecho(hechoNuevo)
                .map(HechoMapper::toDTO);
    }

    @Override
    public Mono<FuenteDTO> saveFuente(FuenteDTO fuenteDTO) {
        Fuente nuevaFuente = FuenteMapper.toDomain(fuenteDTO);
        return this.agregacionRepository.saveFuente(nuevaFuente)
                .map(FuenteMapper::toDTO);
    }

    @Override
    public Mono<Void> actualizarHechosModificados() {
        return agregacionRepository.findAllFuentes()
                .flatMapMany(Flux::fromIterable)
                .flatMap(fuente -> Flux.fromIterable(fuente.getHechos()))
                .flatMap(agregacionRepository::saveHecho)
                .then();
    }

//    @Override
//    public Mono<HechoDTO> findHechoById(Long id) {
//        HechoKey hechoKey = new HechoKey(id, new FuenteKey(hech));
//        return this.agregacionRepository.findHechoByID()
//    }

    @Override
    public Mono<List<HechoDTO>> findAll() {
        return this.agregacionRepository.findAllHechos()
                .flatMapMany(Flux::fromIterable)
                .map(HechoMapper::toDTO)
                .collectList()
                .doOnError(e -> {
                    logger.error("Error al convertir hechos a DTOs", e);
                });
    }

//    @Override
//    public Mono<List<HechoDTO>> findById(String id) {
//        return this.agregacionRepository.findColeccionById(id)
//                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id.toString())))
//                .flatMap(coleccion -> {
//                    List<Fuente> fuentes = coleccion.getFuentes();
//                    return agregacionRepository
//                            .findHechosPerCollection(id.toString())
//                            .map(hechos -> hechos.stream()
//                                    .filter(coleccion::hechoCumpleCriterio)
//                                    .map(this::hechoToDTO)
//                                    .collect(Collectors.toList())
//                            );
//                });
//    }

    // Métodos nuevos para API administrativa - Gestión de hechos por colección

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