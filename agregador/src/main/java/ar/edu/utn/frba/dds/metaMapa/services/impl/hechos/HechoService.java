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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;
import smile.data.Tuple;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class HechoService implements IHechoService {

    // OPTIMIZACIÓN: Separamos las estrategias de concurrencia
    private static final int CONCURRENCY_NORMALIZACION = 12;
    private static final int CONCURRENCY_DB_WRITE = 4;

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
        // BUENA PRÁCTICA: Fail-fast si no hay nada que hacer
        if (hechoDTOs == null || hechoDTOs.isEmpty()) {
            return Flux.empty();
        }

        logger.info("[Agregacion.HechoService] Procesando batch de {} hechos...", hechoDTOs.size());

        // 1. PRE-FETCH CATEGORÍAS (OPTIMIZADO CON CACHÉ)
        Set<String> categoriasUnicas = hechoDTOs.stream()
                .map(HechoInputDTO::getCategoria)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Mono<Map<String, Categoria>> categoriasMapMono = Flux.fromIterable(categoriasUnicas)
                .flatMap(categoriaNombre -> {
                    // OPTIMIZACIÓN: Primero miramos en memoria (Caffeine)
                    Categoria cached = categoriaCache.getIfPresent(categoriaNombre);
                    if (cached != null) {
                        return Mono.just(Tuples.of(categoriaNombre, cached));
                    }
                    // Si no está, vamos al servicio (DB/Elastic) y guardamos en caché
                    return normalizacionService.normalizarCategoria(categoriaNombre)
                            .doOnNext(c -> categoriaCache.put(categoriaNombre, c))
                            .map(c -> Tuples.of(categoriaNombre, c));
                }, CONCURRENCY_NORMALIZACION) // Paralelismo en búsqueda de categorías
                .collectMap(Tuple2::getT1, Tuple2::getT2)
                .cache();

        // 2. PRE-FETCH FUENTES (Idem tu código)
        Set<Tuple2<OrigenHecho, Long>> fuentesUnicas = hechoDTOs.stream()
                .map(dto -> {
                    if (dto.getOrigen() == null || dto.getIdFuente() == null) {
                        //logger.warn("Hecho inválido (origen o idFuente null): {}", dto);
                        return null; // lo filtramos después
                    }
                    return Tuples.of(dto.getOrigen(), dto.getIdFuente());
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Mono<Map<Tuple2<OrigenHecho, Long>, Fuente>> fuentesMapMono = Flux.fromIterable(fuentesUnicas)
                .flatMap(tuple ->
                                fuenteRepository.findByTipoOrigenAndIdFuenteExterna(tuple.getT1(), tuple.getT2())
                                        .map(fuente -> Tuples.of(tuple, fuente)),
                        CONCURRENCY_DB_WRITE // Usamos concurrencia baja para no saturar lecturas de fuentes
                )
                .collectMap(Tuple2::getT1, Tuple2::getT2)
                .cache();

        // 3. PROCESAMIENTO PRINCIPAL
        return Mono.zip(categoriasMapMono, fuentesMapMono)
                .flatMapMany(tuple -> {
                    Map<String, Categoria> categoriasMap = tuple.getT1();
                    Map<Tuple2<OrigenHecho, Long>, Fuente> fuentesMap = tuple.getT2();

                    return Flux.fromIterable(hechoDTOs)
                            .flatMap(hechoDTO -> {
                                // Lookups en memoria (Rapidísimos)
                                Categoria categoria = categoriasMap.get(hechoDTO.getCategoria());
                                Fuente fuente = fuentesMap.get(Tuples.of(hechoDTO.getOrigen(), hechoDTO.getIdFuente()));

                                // Validación de integridad
                                if (categoria == null || fuente == null) {
                                    logger.warn("[Agregación.HechoService] Datos inconsistentes para hecho externo ID: {}", hechoDTO.getIdHechoExterno());
                                    return Mono.empty();
                                }

                                // AQUI OCURRE LA MAGIA: Normalización (GeoRef) + Lógica de Negocio
                                return normalizacionService.normalizarUbiYFecha(hechoDTO, fuente, categoria)
                                        .flatMap(hechoNormalizado ->
                                                // Buscamos si ya existe (Lectura DB)
                                                // Usamos findFirstBy... (que arreglaste antes)
                                                hechoRepository.findByFuenteAndIdPorFuente(fuente, hechoDTO.getIdHechoExterno())
                                                        .map(existente -> {
                                                            actualizarEntidad(existente, hechoNormalizado);
                                                            return existente;
                                                        })
                                                        .defaultIfEmpty(hechoNormalizado)
                                        );
                            }, CONCURRENCY_NORMALIZACION); // 16 hilos para absorver latencia de GeoRef
                })
                // 4. ESCRITURA EFICIENTE
                .buffer(500) // Juntamos hasta 500 para escribir de golpe
                .flatMap(batch ->
                                hechoRepository.saveAll(batch)
                                        .collectList() // Esperamos que termine la escritura
                                        .doOnNext(l -> logger.debug("Persistidos {} hechos.", l.size()))
                                        .flatMapMany(Flux::fromIterable),
                        CONCURRENCY_DB_WRITE // 4 hilos escribiendo en paralelo máximo
                )
                .map(HechoMapper::toDTO);
    }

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
    public Mono<Page<HechoOutputDTO>> findAllByContribuyenteId(Long idContribuyente, Pageable pageable) {
        Specification<Hecho> spec = HechoSpecsHelper.hasContribuyenteId(idContribuyente)
                .and(HechoSpecsHelper.isNotEliminado());

        return this.hechoRepository.findAllPaged(spec, pageable)
                .map(pageDeEntidades -> pageDeEntidades.map(HechoMapper::toDTO))
                .doOnNext(a -> System.out.println("Cantidad de hechos en Mis Hechos: " + a.stream().count()));
    }
}
