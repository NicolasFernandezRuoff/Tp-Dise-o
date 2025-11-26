package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.*;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.ColeccionNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.categorias.CategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.ColeccionMapper;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.FuenteMapper;
import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Service
public class ColeccionService implements IColeccionService {
    private static final Logger logger = LoggerFactory.getLogger(ColeccionService.class);

    private final IColeccionRepository coleccionRepository;
    private final ICategoriaRepository categoriaRepository;
    private final IFuenteRepository fuenteRepository;


    public ColeccionService(IColeccionRepository coleccionRepository,
                            IFuenteRepository fuenteRepository,
                            ICategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
        this.coleccionRepository = coleccionRepository;
        this.fuenteRepository = fuenteRepository;
    }

    @Override
    @Transactional
    public Mono<ColeccionOutputDTO> createColeccion(ColeccionInputDTO coleccionInput) {
        logger.info("[Agregacion.ColeccionService] Creando nueva colección con Título: {}", coleccionInput.getTitulo());
        Coleccion coleccion = ColeccionMapper.toDomainSinFuentes(coleccionInput, categoriaRepository);

        return Flux.fromIterable(coleccionInput.getFuentes())
                .flatMap(this::verificarFuente)
                .filter(fuente -> !tieneFuente(coleccion, fuente))
                .collectList()
                .flatMap(fuentesValidas -> {
                    fuentesValidas.forEach(coleccion::agregarFuente);
                    return coleccionRepository.save(coleccion);
                })
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("[Agregacion.ColeccionService] Colección creada exitosamente: {}", dto.getId()))
                .doOnError(e -> logger.warn("[Agregacion.ColeccionService] Error al crear la colección"));
    }

    public Boolean tieneFuente(Coleccion coleccion, Fuente fuente) {
        return coleccion.getFuentes().stream()
                .anyMatch(fuenteExistente ->
                        fuenteExistente.getIdFuenteExterna().equals(fuente.getIdFuenteExterna()) &&
                                fuenteExistente.getTipoFuente().equals(fuente.getTipoFuente()));
    }

    @Override
    @Transactional
    public Mono<ColeccionOutputDTO> getColeccion(Long id) {
        return coleccionRepository.findById(id)
            .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
            .map(ColeccionMapper::toDTO);
    }

    @Override
    public Flux<ColeccionOutputDTO> getAllColecciones() {
        logger.debug("[Agregacion.ColeccionService] Obteniendo todas las colecciones");

        return coleccionRepository.findAll()
                .map(ColeccionMapper::toDTO)
                .doOnComplete(() -> logger.debug("[Agregacion.ColeccionService] Todas las colecciones obtenidas"));
    }

    @Override
    @Transactional
    public Mono<ColeccionOutputDTO> updateColeccion(ColeccionInputDTO coleccionInput) {
        return coleccionRepository.findByIdWithCriterios(coleccionInput.getId())
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(coleccionInput.getId())))
                .flatMap(coleccionEnBaseDeDatos -> {

                    // 1. Usamos el mapper solo para "parsear" el DTO a un objeto temporal con los datos nuevos
                    Coleccion datosNuevos = ColeccionMapper.toDomainSinFuentes(coleccionInput, categoriaRepository);

                    // 2. ACTUALIZAMOS LOS CAMPOS SIMPLES DE LA ENTIDAD GESTIONADA
                    coleccionEnBaseDeDatos.setTitulo(datosNuevos.getTitulo());
                    coleccionEnBaseDeDatos.setDescripcion(datosNuevos.getDescripcion());
                    coleccionEnBaseDeDatos.setAlgoritmoConsenso(datosNuevos.getAlgoritmoConsenso());

                    // 3. ACTUALIZAMOS LA LISTA "CRITERIOS" (La culpable del error)
                    // NO hagas setCriterios(nuevaLista). Modifica el contenido de la lista existente.
                    if (coleccionEnBaseDeDatos.getCriterios() == null) {
                        coleccionEnBaseDeDatos.setCriterios(new ArrayList<>());
                    }

                    // Limpiamos los viejos y agregamos los nuevos para que Hibernate detecte los cambios
                    coleccionEnBaseDeDatos.getCriterios().clear();
                    if (datosNuevos.getCriterios() != null) {
                        coleccionEnBaseDeDatos.getCriterios().addAll(datosNuevos.getCriterios());
                    }

                    // 4. Procesamos las fuentes asíncronamente
                    return Flux.fromIterable(coleccionInput.getFuentes())
                            .flatMap(this::verificarFuente)
                            .collectList()
                            .flatMap(fuentesValidas -> {

                                // 5. ACTUALIZAMOS LA LISTA "FUENTES"
                                // Misma técnica: clear() + addAll()
                                if (coleccionEnBaseDeDatos.getFuentes() == null) {
                                    coleccionEnBaseDeDatos.setFuentes(new ArrayList<>());
                                }

                                coleccionEnBaseDeDatos.getFuentes().clear();
                                coleccionEnBaseDeDatos.getFuentes().addAll(fuentesValidas);

                                // 6. Guardamos la entidad ORIGINAL modificada (@3c5d3179)
                                return coleccionRepository.save(coleccionEnBaseDeDatos);
                            });
                })
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("[Agregacion.ColeccionService] Colección actualizada exitosamente: {}", dto.getId()))
                .doOnError(e -> logger.warn("[Agregacion.ColeccionService] Error al actualizar la colección", e));
    }

    @Override
    public Mono<Void> deleteColeccion(Long id) {
        logger.info("Eliminando colección con ID: {}", id);

        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> coleccionRepository.delete(id))
                .doOnSuccess(v -> logger.info("[Agregacion.ColeccionService] Colección eliminada exitosamente: {}", id));
    }

    @Override
    public Mono<ColeccionOutputDTO> agregarFuente(Long idColeccion, FuenteInputDTO fuenteDTO) {
        logger.info("[Agregacion.ColeccionService] Agregando fuente {} a colección: {}", fuenteDTO, idColeccion);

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
            .doOnSuccess(dto -> logger.info("[Agregacion.ColeccionService] Fuente {} - {} agregada exitosamente a colección: {}", fuenteDTO.getIdExterno(), fuenteDTO.getTipoFuente(), dto.getId()));
    }

    @Override
    public Mono<ColeccionOutputDTO> quitarFuente(Long idColeccion, FuenteInputDTO fuenteDTO) {
        logger.info("[Agregacion.ColeccionService] Quitando fuente {} de colección: {}", fuenteDTO, idColeccion);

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
            .doOnSuccess(dto -> logger.info("[Agregacion.ColeccionService] Fuente quitada exitosamente de colección: {}", dto.getId()));
    }

    private Mono<Fuente> verificarFuente(FuenteInputDTO fuenteDTO) {
        return this.fuenteRepository
                .findByTipoOrigenAndIdFuenteExterna(fuenteDTO.getTipoFuente(), fuenteDTO.getIdExterno())
                .switchIfEmpty(Mono.error(new FuenteNotFoundException(fuenteDTO.getIdExterno(), fuenteDTO.getTipoFuente())));
    }


    @Override
    public Mono<ColeccionOutputDTO> modificarAlgoritmoConsenso(Long id, AlgoritmoConsensoInputDTO algoritmoInput) {
        logger.info("[Agregacion.ColeccionService] Modificando algoritmo de consenso para colección: {}", id);

        return coleccionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> {
                    IAlgoritmoConsenso nuevoAlgoritmo = AlgoritmoConsensoFactory.getAlgoritmoFromEnum(algoritmoInput.getAlgoritmoConsenso());

                    coleccion.setAlgoritmoConsensoType(nuevoAlgoritmo);
                    coleccion.setAlgoritmoConsenso(algoritmoInput.getAlgoritmoConsenso());
                    logger.info("[Agregacion.ColeccionService] Algoritmo de consenso seteado en la colección: {}", coleccion.getAlgoritmoConsenso().getClass().getSimpleName());

                    return coleccionRepository.save(coleccion);
                })
                .map(ColeccionMapper::toDTO)
                .doOnSuccess(dto -> logger.info("[Agregacion.ColeccionService] Algoritmo de consenso modificado exitosamente para colección: {}", dto.getId()))
                .doOnError(error -> logger.error("[Agregacion.ColeccionService] Error modificando algoritmo de consenso para colección {}: {}",
                        id, error.getMessage()));
    }

    @Override
    public Mono<Long> getCantidadHechosDe(Long id, List<String> categorias, List<String> titulos, List<String> provincias, List<String> municipios, List<String> localidades, String fechaInicio, String fechaFin) {
        return coleccionRepository.contarHechosDe(id, categorias, titulos,provincias, municipios, localidades, fechaInicio, fechaFin);
    }

    @Override
    public Mono<String> obtenerFoto(Long idColeccion){
        Pageable pag = PageRequest.of(0, 1);
        return this.coleccionRepository.buscarPrimeraFotoAsociadaAunHecho(idColeccion, pag);
    }
}