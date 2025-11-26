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
import reactor.util.function.Tuples;
import smile.data.Tuple;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class HechoService implements IHechoService {
    private static final int CONCURRENCY = 1;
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
        int cantHechos = hechoDTOs.size();
        logger.info("[Agregacion.HechoService] Procesando {} hechos...", cantHechos);

        return Flux.fromIterable(hechoDTOs)
                .flatMap(hechoDTO -> {
                    OrigenHecho origen = hechoDTO.getOrigen();
                    Long idExterno = hechoDTO.getIdFuente();

                    // Normalizamos Categoria y Fuente
                    return Mono.zip(
                            this.normalizacionService.normalizarCategoria(hechoDTO.getCategoria())
                                    .switchIfEmpty(Mono.error(new CategoriaNotFound(hechoDTO.getCategoria()))),
                            this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(origen, idExterno)
                                    .switchIfEmpty(Mono.error(new FuenteNotFoundException(idExterno, origen)))
                    ).flatMap(tuple -> {
                        Categoria categoria = tuple.getT1();
                        Fuente fuente = tuple.getT2();

                        // Normalizamos Ubicación y Fecha
                        return this.normalizacionService.normalizarUbiYFecha(hechoDTO, fuente, categoria)
                                .flatMap(hechoNormalizadoTemp -> {
                                    // Buscamos si ya existe este hecho en la BD por su Fuente + ID original
                                    return hechoRepository.findByFuenteAndIdPorFuente(fuente, hechoDTO.getIdHechoExterno())
                                            .map(hechoExistente -> {
                                                // CASO ACTUALIZACION
                                                // Copiamos los datos nuevos sobre el objeto existente
                                                // PERO MANTENEMOS EL ID DE BASE DE DATOS (hechoExistente.getId())
                                                actualizarEntidad(hechoExistente, hechoNormalizadoTemp);
                                                return hechoExistente;
                                            })
                                            .defaultIfEmpty(hechoNormalizadoTemp); // CASO NUEVO: Usamos el objeto nuevo
                                });
                    });
                })
                .collectList()
                .flatMapMany(listaParaGuardar ->
                        // saveAll actualiza si tienen ID, o crea si ID es null
                        this.hechoRepository.saveAll(listaParaGuardar)
                                .collectList()
                                .doOnNext(lista -> logger.info("Guardados/Actualizados: {}", lista.size()))
                                .flatMapMany(Flux::fromIterable)
                )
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
    public Mono<Page<HechoOutputDTO>> findAllByContribuyenteId(Long idContribuyente, Pageable pageable) {
        Specification<Hecho> spec = HechoSpecsHelper.hasContribuyenteId(idContribuyente)
                .and(HechoSpecsHelper.isNotEliminado());

        return this.hechoRepository.findAllPaged(spec, pageable)
                .map(pageDeEntidades -> pageDeEntidades.map(HechoMapper::toDTO))
                .doOnNext(a -> System.out.println("Cantidad de hechos en Mis Hechos: " + a.stream().count()));
    }
}
