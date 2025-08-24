package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.ColeccionNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.IAlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.ConsensoAbsoluto;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.MayoriaSimple;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.MultiplesMenciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.SinConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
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
    
    public ColeccionService(IColeccionRepository coleccionRepository) {
        this.coleccionRepository = coleccionRepository;
    }
    
    @Override
    public Mono<ColeccionOutputDTO> createColeccion(ColeccionInputDTO coleccionInput) {
        logger.info("Creando nueva colección: {}", coleccionInput.getTitulo());
        
        // Crear criterio de pertenencia (por ahora acepta todos los hechos)
        CriterioDePertenencia criterio = hecho -> true;
        
        // Obtener algoritmo de consenso
        IAlgoritmoConsenso algoritmoConsenso = coleccionInput.getAlgoritmoConsensoEnum();
        
        // Crear la colección
        Coleccion coleccion = new Coleccion(coleccionInput.getTitulo(), criterio, algoritmoConsenso);
        
        // Agregar descripción si existe
        if (coleccionInput.getDescripcion() != null && !coleccionInput.getDescripcion().trim().isEmpty()) {
            coleccion.setDescripcion(coleccionInput.getDescripcion());
        }
        
        // Agregar fuentes si existen
        if (coleccionInput.getFuentes() != null) {
            coleccionInput.getFuentes().forEach(fDTO -> {
                Fuente fuente = new Fuente(fDTO.getPath(), fDTO.getTipoFuente());
                fuente.setId(fDTO.getId()); // Asignamos el ID del DTO
                coleccion.agregarFuente(fuente);
            });
        }
        
        return coleccionRepository.save(coleccion)
                .map(ColeccionOutputDTO::fromColeccion)
                .doOnSuccess(dto -> logger.info("Colección creada exitosamente: {}", dto.getId()));
    }
    
    @Override
    public Mono<ColeccionOutputDTO> getColeccion(String id) {
        logger.debug("Buscando colección con ID: {}", id);
        
        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .map(ColeccionOutputDTO::fromColeccion)
                .doOnSuccess(dto -> logger.debug("Colección encontrada: {}", dto.getTitulo()));
    }
    
    @Override
    public Flux<ColeccionOutputDTO> getAllColecciones() {
        logger.debug("Obteniendo todas las colecciones");
        
        return coleccionRepository.findAll()
                .map(ColeccionOutputDTO::fromColeccion)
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
    public Mono<ColeccionOutputDTO> agregarFuente(String id, Fuente fuente) {
        logger.info("Agregando fuente {} a colección: {}", fuente, id);
        
        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> {
                    coleccion.agregarFuente(fuente);
                    return coleccionRepository.update(coleccion);
                })
                .map(ColeccionOutputDTO::fromColeccion)
                .doOnSuccess(dto -> logger.info("Fuente agregada exitosamente a colección: {}", dto.getId()));
    }
    
    @Override
    public Mono<ColeccionOutputDTO> quitarFuente(String id, Fuente fuente) {
        logger.info("Quitando fuente {} de colección: {}", fuente, id);
        
        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> {
                    coleccion.deleteFuente(fuente);
                    return coleccionRepository.update(coleccion);
                })
                .map(ColeccionOutputDTO::fromColeccion)
                .doOnSuccess(dto -> logger.info("Fuente quitada exitosamente de colección: {}", dto.getId()));
    }
    
    @Override
    public Mono<ColeccionOutputDTO> modificarAlgoritmoConsenso(String id, AlgoritmoConsensoInputDTO algoritmoInput) {
        logger.info("Modificando algoritmo de consenso para colección: {}", id);
        
        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> {
                    // Convertir enum a objeto de algoritmo
                    IAlgoritmoConsenso nuevoAlgoritmo = getAlgoritmoFromEnum(algoritmoInput.getAlgoritmoConsenso());
                    
                    // Actualizar el algoritmo
                    coleccion.setAlgoritmoConsenso(nuevoAlgoritmo);
                    
                    return coleccionRepository.update(coleccion);
                })
                .map(ColeccionOutputDTO::fromColeccion)
                .doOnSuccess(dto -> logger.info("Algoritmo de consenso modificado exitosamente para colección: {}", dto.getId()))
                .doOnError(error -> logger.error("Error modificando algoritmo de consenso para colección {}: {}", 
                        id, error.getMessage()));
    }
    
    private IAlgoritmoConsenso getAlgoritmoFromEnum(AlgoritmoConsenso algoritmoConsenso) {
        return switch (algoritmoConsenso) {
            case MULTIPLES_MENCIONES -> new MultiplesMenciones();
            case MAYORIA_SIMPLE -> new MayoriaSimple();
            case CONSENSO_ABSOLUTO -> new ConsensoAbsoluto();
            case SIN_CONSENSO -> new SinConsenso();
        };
    }

    public Mono<List<HechoDTO>> getAllHechosByCollection(String id){
        //return this.coleccionRepository.getAllHechosByCollection(id);
        return Mono.empty();
    }
} 