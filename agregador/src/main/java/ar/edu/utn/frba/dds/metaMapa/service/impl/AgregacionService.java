package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.ColeccionNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoValidationException;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAgregacionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AgregacionService implements IAgregacionService {
    private static final Logger logger = LoggerFactory.getLogger(AgregacionService.class);

    private final IClient dinamicaClient;
    private final IClient estaticaClient;
    private final IClient proxyClient;

    private final IAgregacionRepository agregacionRepository;
    private final IColeccionRepository coleccionRepository;

    public AgregacionService( @Qualifier("dinamicaClient") IClient dinamicaClient,
                              @Qualifier("estaticaClient") IClient estaticaClient,
                              @Qualifier("proxyAPIClient") IClient proxyClient,
                             IAgregacionRepository agregacionRepository,
                             IColeccionRepository coleccionRepository) {
        this.dinamicaClient = dinamicaClient;
        this.estaticaClient = estaticaClient;
        this.proxyClient = proxyClient;
        this.agregacionRepository = agregacionRepository;
        this.coleccionRepository = coleccionRepository;
    }

    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoDTO> create(HechoDTO hechoDTO) {
        Hecho hechoNuevo = dtoToHecho(hechoDTO);
        return agregacionRepository.save(hechoNuevo)
                .map(this::hechoToDTO);
    }

    @Override // Pull-Based: el servidor (agregacion) le pregunta al cliente (fuentes) si tienen hechos modificados
    public Mono<Void> actualizarHechosModificados() {
        return Mono.whenDelayError(
                dinamicaClient.actualizarHechos(),
                estaticaClient.actualizarHechos(),
                proxyClient.actualizarHechos()
        ); // El whenDelayError espera cada actualizacion y, en caso de excepciones en alguna, no altera a las demás
    }

    public Hecho dtoToHecho(HechoDTO hechoDTO) {
        return Hecho.builder()
                .id(hechoDTO.getIdHecho())
                .idFuente(hechoDTO.getIdFuente())
                .descripcion(hechoDTO.getDescripcion())
                .titulo(hechoDTO.getTitulo())
                .categoria(hechoDTO.getCategoria())
                .etiquetas(hechoDTO.getEtiquetas())
                .multimedia(hechoDTO.getMultimedia())
                .ubicacion(hechoDTO.getUbicacion())
                .origen(hechoDTO.getOrigen())
                .fechaAcontecimiento(hechoDTO.getFechaAcontecimiento())
                .fechaAlta(hechoDTO.getFechaAlta())
                .consensuado(hechoDTO.isConsensuado())
                .build();
    }

    public HechoDTO hechoToDTO(Hecho hecho) {
        validarHecho(hecho);
        return HechoDTO.builder()
                .idHecho(hecho.getId())
                .idFuente(hecho.getIdFuente())
                .descripcion(hecho.getDescripcion())
                .titulo(hecho.getTitulo())
                .categoria(hecho.getCategoria())
                .etiquetas(hecho.getEtiquetas())
                .multimedia(hecho.getMultimedia())
                .ubicacion(hecho.getUbicacion())
                .origen(hecho.getOrigen())
                .fechaAcontecimiento(hecho.getFechaAcontecimiento())
                .fechaAlta(hecho.getFechaAlta())
                .eliminado(hecho.isEliminado())
                .consensuado(hecho.isConsensuado())
                .build();
    }

    @Override
    public Mono<List<HechoDTO>> findById(Long id) {
        return this.agregacionRepository.findColeccionById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> {
                    List<FuenteKey> fuenteKeys = coleccion.getFuentesKeys();
                    return agregacionRepository.findByFuenteKeys(fuenteKeys)
                            .map(hechos -> hechos.stream()
                                    .filter(coleccion::hechoCumpleCriterio)
                                    .map(this::hechoToDTO)
                                    .collect(Collectors.toList())
                            );
                });
    }

    private void validarHecho(Hecho hecho) {
        if (hecho.getId() == null ||
            hecho.getDescripcion() == null ||
            hecho.getOrigen() == null ||
            hecho.getFechaAcontecimiento() == null ||
            hecho.getFechaAlta() == null ||
            hecho.getUbicacion() == null ||
            hecho.getCategoria() == null ||
            hecho.getTitulo() == null ||
            hecho.getIdFuente() == null) {
            throw new HechoValidationException("¡Faltan parámetros para crear un Hecho!");
        }
    }

    @Override
    public Mono<List<HechoDTO>> findAll() {
        return this.agregacionRepository.findAll()
                .flatMapMany(Flux::fromIterable)
                .map(this::hechoToDTO)
                .collectList()
                .doOnError(e -> {
                    logger.error("Error al convertir hechos a DTOs", e);
                });
    }
    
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
        
        return coleccionRepository.findById(coleccionId)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(coleccionId)))
                .flatMap(coleccion -> {
                    List<FuenteKey> fuenteKeys = coleccion.getFuentesKeys();
                    return agregacionRepository.findByFuenteKeys(fuenteKeys)
                            .map(hechos -> hechos.stream()
                                    .filter(coleccion::hechoCumpleCriterio)
                                    .filter(hecho -> consensuado == null || hecho.isConsensuado() == consensuado)
                                    .map(this::hechoToDTO)
                                    .collect(Collectors.toList())
                            );
                })
                .doOnSuccess(hechos -> logger.debug("Encontrados {} hechos para colección {}", 
                        hechos.size(), coleccionId))
                .doOnError(error -> logger.error("Error obteniendo hechos de colección {}: {}", 
                        coleccionId, error.getMessage()));
    }
}