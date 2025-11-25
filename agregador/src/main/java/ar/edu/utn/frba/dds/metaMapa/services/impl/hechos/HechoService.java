package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CategoriaNotFound;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.function.Tuples;
import smile.data.Tuple;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class HechoService implements IHechoService {
    private static final int CONCURRENCY = 64;
    private final IHechoRepository hechoRepository;
    private final IFuenteRepository fuenteRepository;
    private final INormalizacionService normalizacionService;
    private final Cache<String, Categoria> categoriaCache = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterWrite(Duration.ofMinutes(60))
            .build();

    private static final Logger logger = LoggerFactory.getLogger(HechoService.class);


    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoOutputDTO> saveHecho(HechoInputDTO hechoDTO) {
        logger.info("[Agregacion.HechoService] Guardando Hecho: {} - {}", hechoDTO.getIdHechoExterno(), hechoDTO.getOrigen());
        OrigenHecho origen = hechoDTO.getOrigen();
        Long idExterno = hechoDTO.getIdFuente();
        return this.normalizacionService.normalizarCategoria(hechoDTO.getCategoria())
                .doOnNext(c -> logger.info("[Agregacion.HechoService] Categoría normalizada: {}", c.getDescripcion()))
                .switchIfEmpty(Mono.error(new CategoriaNotFound(hechoDTO.getCategoria())))
                .flatMap(c -> this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(origen, idExterno)
                        .doOnNext(f -> logger.info("[Agregacion.HechoService] Fuente encontrada: {}", f.getId()))
                        .switchIfEmpty(Mono.error(new FuenteNotFoundException(idExterno, origen)))
                        .flatMap(f ->
                                this.normalizacionService.normalizarUbiYFecha(hechoDTO, f, c)
                                        .doOnNext(h -> logger.info("[Agregacion.HechoService] Hecho normalizado: {}", h.getTitulo()))
                                        .switchIfEmpty(Mono.error(new HechoNotFoundException(hechoDTO.getIdHechoExterno())))
                                        .flatMap(this.hechoRepository::saveHecho)
                        ))
                .map(HechoMapper::toDTO)
                .doOnSuccess(dto -> logger.info("[Agregacion.HechoService] Hecho guardado: {}", dto.getId()));
    }

    @Override
    public Flux<HechoOutputDTO> saveAll(List<HechoInputDTO> hechoDTOs) {
        return Flux.fromIterable(hechoDTOs)
                .parallel()
                .runOn(Schedulers.parallel())
                .flatMap(hechoDTO -> {

                    Mono<Categoria> categoriaMono;
                    Categoria cached = categoriaCache.getIfPresent(hechoDTO.getCategoria());

                    if (cached != null) {
                        categoriaMono = Mono.just(cached);
                    } else {
                        categoriaMono = normalizacionService.normalizarCategoria(hechoDTO.getCategoria())
                                .doOnNext(c -> categoriaCache.put(hechoDTO.getCategoria(), c));
                    }

                    return categoriaMono
                            .switchIfEmpty(Mono.error(new CategoriaNotFound(hechoDTO.getCategoria())))
                            .flatMap(categoria ->
                                    fuenteRepository.findByTipoOrigenAndIdFuenteExterna(
                                                    hechoDTO.getOrigen(), hechoDTO.getIdFuente()
                                            )
                                            .switchIfEmpty(Mono.error(new FuenteNotFoundException(
                                                    hechoDTO.getIdFuente(), hechoDTO.getOrigen()
                                            )))
                                            .flatMap(fuente ->
                                                    normalizacionService.normalizarUbiYFecha(hechoDTO, fuente, categoria)
                                                            .map(hechoNormalizado -> Tuples.of(fuente, hechoNormalizado))
                                            )
                            );
                })
                .sequential()
                .flatMap(tuple -> {
                    Fuente fuente = tuple.getT1();
                    Hecho hechoNormalizado = tuple.getT2();
                    return hechoRepository.findByFuenteAndIdPorFuente(fuente, hechoNormalizado.getIdPorFuente())
                            .map(existing -> {
                                actualizarEntidad(existing, hechoNormalizado);
                                return existing;
                            })
                            .defaultIfEmpty(hechoNormalizado);
                }, CONCURRENCY)
                .buffer(200)
                .flatMap(batch -> hechoRepository.saveAll(batch)
                        .collectList().flatMapMany(Flux::fromIterable), 4)
                .map(HechoMapper::toDTO);
    }


    // Métdo auxiliar para copiar propiedades sin perder el ID
    private void actualizarEntidad(Hecho target, Hecho source) {
        target.setTitulo(source.getTitulo());
        target.setDescripcion(source.getDescripcion());
        target.setFechaAcontecimiento(source.getFechaAcontecimiento());
        target.setCategoria(source.getCategoria());
        target.setUbicacion(source.getUbicacion());
        target.setMultimedia(source.getMultimedia());
        target.setUpdateAt(LocalDateTime.now());
    }

    @Override
    public Flux<HechoOutputDTO> findAll() {
         return this.hechoRepository.findAll()
                .map(HechoMapper::toDTO);
    }

    @Override
    public Flux<HechoOutputDTO> findAllByContribuyenteId(Long idContribuyente) {
        // Crear specification para filtrar por ID de contribuyente y no eliminados
        Specification<Hecho> spec =
            HechoSpecsHelper.hasContribuyenteId(idContribuyente)
                .and(HechoSpecsHelper.isNotEliminado());

        // Buscar hechos con el filtro
        return this.hechoRepository.findAll(spec)
                .doOnComplete(() -> System.out.println("  - Búsqueda de hechos por ID finalizada."))
                .map(HechoMapper::toDTO);
    }
}
