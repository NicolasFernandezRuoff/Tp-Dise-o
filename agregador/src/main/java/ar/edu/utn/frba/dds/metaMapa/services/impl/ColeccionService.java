package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteConflictError;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria.CriterioAND;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria.CriterioNOT;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria.CriterioOR;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.ColeccionNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.criterios.JpaCriterioDePertenenciaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.ColeccionMapper;
import jakarta.transaction.Transactional;

import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class ColeccionService implements IColeccionService {

    private static final Logger logger = LoggerFactory.getLogger(ColeccionService.class);

    private final IColeccionRepository coleccionRepository;
    private final IFuenteRepository fuenteRepository;
    private final JpaCriterioDePertenenciaRepository criterioDePertenenciaRepository;

    public ColeccionService(IColeccionRepository coleccionRepository,
                            IFuenteRepository fuenteRepository,
                            JpaCriterioDePertenenciaRepository criterioDePertenenciaRepository) {
        this.coleccionRepository = coleccionRepository;
        this.fuenteRepository = fuenteRepository;
        this.criterioDePertenenciaRepository = criterioDePertenenciaRepository;
    }

    @Override
    @Transactional
    public Mono<ColeccionOutputDTO> createColeccion(ColeccionInputDTO coleccionInput) {
        logger.info("Creando nueva colección: {}", coleccionInput.getTitulo());

        Coleccion coleccion = ColeccionMapper.toDomainSinFuentes(coleccionInput);
        System.out.println(coleccionInput);
        System.out.println(coleccionInput.getFuentes());

        System.out.println(coleccion);
    
        this.persistirCriterioRecursivo(coleccion.getCriterioDePertenencia());

        return Flux.fromIterable(coleccionInput.getFuentes())
                .flatMap(this::verificarFuente)
                .filter(fuente -> !tieneFuente(coleccion, fuente))
                .collectList() 
                .flatMap(fuentesValidas -> {
                    fuentesValidas.forEach(coleccion::agregarFuente);
                    return coleccionRepository.save(coleccion);
                })
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("Colección creada exitosamente: {}", dto.getId()))
                .doOnError(e -> logger.error("Error al crear colección", e));
    }

    public Boolean tieneFuente(Coleccion coleccion, Fuente fuente) {
        return coleccion.getFuentes().stream()
                .anyMatch(fuenteExistente ->
                        fuenteExistente.getIdFuenteExterna().equals(fuente.getIdFuenteExterna()) &&
                                fuenteExistente.getTipoFuente().equals(fuente.getTipoFuente()));
    }

    private void persistirCriterioRecursivo(CriterioDePertenencia criterio) {
        if (criterio == null) return;

        if (criterio instanceof CriterioAND c) {
            persistirCriterioRecursivo(c.getCriterio1());
            persistirCriterioRecursivo(c.getCriterio2());
        } else if (criterio instanceof CriterioOR c) {
            persistirCriterioRecursivo(c.getCriterio1());
            persistirCriterioRecursivo(c.getCriterio2());
        } else if (criterio instanceof CriterioNOT c) {
            persistirCriterioRecursivo(c.getCriterio());
        }

        // Guardar solo si aún no tiene ID
        if (criterio.getCrite_id() == null) {
            criterioDePertenenciaRepository.save(criterio);
        }
    }

    private void inicializarCriterioRecursivo(CriterioDePertenencia criterio) {
        if (criterio == null) return;

        if (criterio instanceof CriterioAND c) {
            inicializarCriterioRecursivo(c.getCriterio1());
            inicializarCriterioRecursivo(c.getCriterio2());
        } else if (criterio instanceof CriterioOR c) {
            inicializarCriterioRecursivo(c.getCriterio1());
            inicializarCriterioRecursivo(c.getCriterio2());
        } else if (criterio instanceof CriterioNOT c) {
            inicializarCriterioRecursivo(c.getCriterio());
        }

        // Esto fuerza la carga del proxy
        Hibernate.initialize(criterio);
    }

    @Transactional
    public Mono<Coleccion> inicializarCriterios(Coleccion coleccion) {
        inicializarCriterioRecursivo(coleccion.getCriterioDePertenencia());
        return Mono.just(coleccion);
    }

    @Override
    @Transactional
    public Mono<ColeccionOutputDTO> getColeccion(Long id) {
        return coleccionRepository.findById(id)
            .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
            .doOnNext(coleccion -> inicializarCriterioRecursivo(coleccion.getCriterioDePertenencia()))
            .map(ColeccionMapper::toDTO);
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

        return coleccionRepository.findById(idColeccion)
            .switchIfEmpty(Mono.error(new ColeccionNotFoundException(idColeccion)))
            .flatMap(coleccion ->
                verificarFuente(fuenteDTO)
                    .map(fuente -> {
                        if (!tieneFuente(coleccion, fuente)) {
                            coleccion.agregarFuente(fuente);
                        }
                        return coleccion;
                    })
            )
            .flatMap(coleccionRepository::save)
            .map(ColeccionMapper::toDTO)
            .doOnSuccess(dto -> logger.info("Fuente agregada exitosamente a colección: {}", dto.getId()));
    }

    @Override
    public Mono<ColeccionOutputDTO> quitarFuente(Long idColeccion, FuenteInputDTO fuenteDTO) {
        logger.info("Quitando fuente {} de colección: {}", fuenteDTO, idColeccion);

        return coleccionRepository.findById(idColeccion)
            .switchIfEmpty(Mono.error(new ColeccionNotFoundException(idColeccion)))
            .flatMap(coleccion ->
                verificarFuente(fuenteDTO)
                    .map(fuente -> {
                        coleccion.deleteFuente(fuente);
                        return coleccion;
                    })
            )
            .flatMap(coleccionRepository::save)
            .map(ColeccionMapper::toDTO)
            .doOnSuccess(dto -> logger.info("Fuente quitada exitosamente de colección: {}", dto.getId()));
    }

    private Mono<Fuente> verificarFuente(FuenteInputDTO fuenteDTO) {
        return this.fuenteRepository
                .findByTipoOrigenAndIdFuenteExterna(fuenteDTO.getTipoFuente(), fuenteDTO.getIdExterno())
                .switchIfEmpty(Mono.error(new FuenteNotFoundException(fuenteDTO.getIdExterno(), fuenteDTO.getTipoFuente())));
    }


    @Override
    public Mono<ColeccionOutputDTO> modificarAlgoritmoConsenso(Long id, AlgoritmoConsensoInputDTO algoritmoInput) {
        logger.info("Modificando algoritmo de consenso para colección: {}", id);

        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> {
                    IAlgoritmoConsenso nuevoAlgoritmo = AlgoritmoConsensoFactory.getAlgoritmoFromEnum(algoritmoInput.getAlgoritmoConsenso());

                    coleccion.setAlgoritmoConsenso(nuevoAlgoritmo);
                    logger.info("Algoritmo de consenso seteado en la colección: " + coleccion.getAlgoritmoConsenso().getClass().getSimpleName());
                    coleccion.setNombreAlgoritmoConsenso(algoritmoInput.getAlgoritmoConsenso().name());
                    logger.info("Seteamos el algoritmo de consenso: " + coleccion.getNombreAlgoritmoConsenso());

                    return coleccionRepository.save(coleccion);
                })
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("Algoritmo de consenso modificado exitosamente para colección: {}", dto.getId()))
                .doOnError(error -> logger.error("Error modificando algoritmo de consenso para colección {}: {}",
                        id, error.getMessage()));
    }
}