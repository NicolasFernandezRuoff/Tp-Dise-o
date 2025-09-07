package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteConflictError;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.*;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.ColeccionNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IFuenteService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.ColeccionMapper;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.FuenteMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ColeccionService implements IColeccionService {
    
    private static final Logger logger = LoggerFactory.getLogger(ColeccionService.class);
    
    private final IColeccionRepository coleccionRepository;
    private final IFuenteRepository fuenteRepository;

    public ColeccionService(IColeccionRepository coleccionRepository,
                            IFuenteRepository fuenteRepository) {
        this.coleccionRepository = coleccionRepository;
        this.fuenteRepository = fuenteRepository;
    }

    @Override
    public Mono<ColeccionOutputDTO> createColeccion(ColeccionInputDTO coleccionInput) {
        logger.info("Creando nueva colección: {}", coleccionInput.getTitulo());

        Coleccion coleccion = ColeccionMapper.toDomainSinFuentes(coleccionInput);

        return Flux.fromIterable(coleccionInput.getFuentes())
                .flatMap(f -> this.verificarAgregacionDeFuente(coleccion, f))
                .then(this.coleccionRepository.save(coleccion))
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("Colección creada exitosamente: {}", dto.getId()));
    }

    @Override
    public Mono<ColeccionOutputDTO> getColeccion(Long id) {
        logger.debug("Buscando colección con ID: {}", id);
        
        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.debug("Colección encontrada: {}", dto.getTitulo()));
    }
    
    @Override
    public Flux<ColeccionOutputDTO> getAllColecciones() {
        logger.debug("Obteniendo todas las colecciones");
        
        return coleccionRepository.findAll()
                .map(ColeccionMapper::toDTO)
                .doOnComplete(() -> logger.debug("Todas las colecciones obtenidas"));
    }
    
    @Override
    public Mono<ColeccionOutputDTO> updateColeccion(Long id, ColeccionInputDTO coleccionInput) {
        //TODO: Implementar
        return null;
    }
    
    @Override
    public Mono<Void> deleteColeccion(Long id) {
        logger.info("Eliminando colección con ID: {}", id);
        
        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> coleccionRepository.delete(id))
                .doOnSuccess(v -> logger.info("Colección eliminada exitosamente: {}", id));
    }

    @Override
    public Mono<ColeccionOutputDTO> agregarFuente(Long idColeccion, FuenteInputDTO fuenteDTO) {
        logger.info("Agregando fuente {} a colección: {}", fuenteDTO, idColeccion);

        return this.coleccionRepository.findById(idColeccion)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(idColeccion)))
                .flatMap(coleccion -> this.verificarAgregacionDeFuente(coleccion, fuenteDTO))
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("Fuente agregada exitosamente a colección: {}", dto.getId()));
    }

    @Override
    public Mono<ColeccionOutputDTO> quitarFuente(Long idColeccion, FuenteInputDTO fuenteDTO) {
        logger.info("Quitando fuente {} de colección: {}", fuenteDTO, idColeccion);

        return this.coleccionRepository.findById(idColeccion)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(idColeccion)))
                .flatMap(coleccion ->
                        this.verificarFuente(fuenteDTO)
                                .flatMap(fuente -> {
                                    coleccion.deleteFuente(fuente);
                                    return coleccionRepository.save(coleccion);
                                })
                )
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("Fuente quitada exitosamente de colección: {}", dto.getId()));
    }

    private Mono<Fuente> verificarFuente(FuenteInputDTO fuenteDTO) {
        return this.fuenteRepository
                .findByTipoOrigenAndIdFuenteExterna(fuenteDTO.getIdExterno(), fuenteDTO.getTipoFuente())
                .switchIfEmpty(Mono.error(new FuenteNotFoundException(fuenteDTO.getIdExterno(), fuenteDTO.getTipoFuente())));
    }

    private Mono<Coleccion> verificarAgregacionDeFuente(Coleccion coleccion, FuenteInputDTO fuenteDTO) {
        return this.verificarFuente(fuenteDTO)
                .flatMap(fuente -> {
                    if(coleccion.getFuentes() != null) {
                        if (coleccion.getFuentes().stream()
                                .anyMatch(f ->
                                        f.getId().equals(fuenteDTO.getIdExterno())
                                                && f.getTipoFuente().equals(fuenteDTO.getTipoFuente()))) {
                            return Mono.error(new FuenteConflictError(
                                    fuenteDTO.getIdExterno(), fuenteDTO.getTipoFuente()));
                        }
                    }
                    coleccion.agregarFuente(fuente);
                    return coleccionRepository.save(coleccion);
                });
    }
    
    @Override
    public Mono<ColeccionOutputDTO> modificarAlgoritmoConsenso(Long id, AlgoritmoConsensoInputDTO algoritmoInput) {
        logger.info("Modificando algoritmo de consenso para colección: {}", id);
        
        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> {
                    IAlgoritmoConsenso nuevoAlgoritmo = AlgoritmoConsensoFactory.getAlgoritmoFromEnum(algoritmoInput.getAlgoritmoConsenso());
                    
                    coleccion.setAlgoritmoConsenso(nuevoAlgoritmo);
                    
                    return coleccionRepository.save(coleccion);
                })
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("Algoritmo de consenso modificado exitosamente para colección: {}", dto.getId()))
                .doOnError(error -> logger.error("Error modificando algoritmo de consenso para colección {}: {}", 
                        id, error.getMessage()));
    }
} 