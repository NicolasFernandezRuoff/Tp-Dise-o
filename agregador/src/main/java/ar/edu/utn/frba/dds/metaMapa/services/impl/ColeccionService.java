package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.*;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.ColeccionNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechosProvider;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IFuenteService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IHechosProvider;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.ColeccionMapper;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.FuenteMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class ColeccionService implements IColeccionService {
    
    private static final Logger logger = LoggerFactory.getLogger(ColeccionService.class);
    
    private final IColeccionRepository coleccionRepository;
    private final IFuenteService fuenteService;
    private final IHechosProvider hechosProvider;
    
    public ColeccionService(IColeccionRepository coleccionRepository,
                            IFuenteService fuenteService,
                            IHechosProvider hechosProvider) {
        this.coleccionRepository = coleccionRepository;
        this.fuenteService = fuenteService;
        this.hechosProvider = hechosProvider;
    }

    @Override
    public Mono<ColeccionOutputDTO> createColeccion(ColeccionInputDTO coleccionInput) {
        logger.info("Creando nueva colección: {}", coleccionInput.getTitulo());
        Coleccion coleccion = ColeccionMapper.toDomain(coleccionInput);

        if (coleccionInput.getDescripcion() != null && !coleccionInput.getDescripcion().trim().isEmpty()) {
            coleccion.setDescripcion(coleccionInput.getDescripcion());
        }

        if (coleccionInput.getFuentes() != null) {
            coleccionInput.getFuentes().forEach(fDTO -> {
                Fuente fuente = new Fuente(fDTO.getPath(), fDTO.getTipoFuente());
                fuente.setId(fDTO.getId()); // Asignamos el ID del DTO
                coleccion.agregarFuente(fuente);
            });
        }

        return coleccionRepository.save(coleccion)
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("Colección creada exitosamente: {}", dto.getId()));
    }
    
    @Override
    public Mono<ColeccionOutputDTO> getColeccion(String id) {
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
    public Mono<ColeccionOutputDTO> updateColeccion(String id, ColeccionInputDTO coleccionInput) {
        //TODO: Implementar
        return null;
    }
    
    @Override
    public Mono<Void> deleteColeccion(String id) {
        logger.info("Eliminando colección con ID: {}", id);
        
        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> coleccionRepository.delete(id))
                .doOnSuccess(v -> logger.info("Colección eliminada exitosamente: {}", id));
    }

    @Override
    public Mono<ColeccionOutputDTO> agregarFuente(String idColeccion, FuenteDTO fuenteDTO) {
        logger.info("Agregando fuente {} a colección: {}", fuenteDTO, idColeccion);

        return this.coleccionRepository.findById(idColeccion)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(idColeccion)))
                .flatMap(coleccion ->
                        this.fuenteService.findByFuenteHashCode(
                                        new FuenteHashCode(fuenteDTO.getTipoFuente(), fuenteDTO.getId())
                                )
                                .switchIfEmpty(Mono.error(new FuenteNotFoundException(fuenteDTO.getId(), fuenteDTO.getTipoFuente())))
                                .map(FuenteMapper::toDomain)
                                .flatMap(fuente -> {
                                    coleccion.agregarFuente(fuente);
                                    return coleccionRepository.update(coleccion);
                                })
                )
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("Fuente agregada exitosamente a colección: {}", dto.getId()));
    }

    @Override
    public Mono<ColeccionOutputDTO> quitarFuente(String idColeccion, FuenteDTO fuenteDTO) {
        logger.info("Quitando fuente {} de colección: {}", fuenteDTO, idColeccion);

        return this.coleccionRepository.findById(idColeccion)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(idColeccion)))
                .flatMap(coleccion ->
                        this.fuenteService.findByFuenteHashCode(
                                        new FuenteHashCode(fuenteDTO.getTipoFuente(), fuenteDTO.getId())
                                )
                                .switchIfEmpty(Mono.error(new FuenteNotFoundException(fuenteDTO.getId(), fuenteDTO.getTipoFuente())))
                                .map(FuenteMapper::toDomain)
                                .flatMap(fuente -> {
                                    coleccion.deleteFuente(fuente);
                                    return coleccionRepository.update(coleccion);
                                })
                )
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("Fuente quitada exitosamente de colección: {}", dto.getId()));
    }
    
    @Override
    public Mono<ColeccionOutputDTO> modificarAlgoritmoConsenso(String id, AlgoritmoConsensoInputDTO algoritmoInput) {
        logger.info("Modificando algoritmo de consenso para colección: {}", id);
        
        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> {
                    // Convertir enum a objeto de algoritmo
                    IAlgoritmoConsenso nuevoAlgoritmo = AlgoritmoConsensoFactory.getAlgoritmoFromEnum(algoritmoInput.getAlgoritmoConsenso());
                    
                    // Actualizar el algoritmo
                    coleccion.setAlgoritmoConsenso(nuevoAlgoritmo);
                    
                    return coleccionRepository.update(coleccion);
                })
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("Algoritmo de consenso modificado exitosamente para colección: {}", dto.getId()))
                .doOnError(error -> logger.error("Error modificando algoritmo de consenso para colección {}: {}", 
                        id, error.getMessage()));
    }

    @Override
    public Mono<List<HechoDTO>> getAllHechosByID(String idColeccion) {
        return this.hechosProvider.findHechosPerCollection(idColeccion);
    }


} 