package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CategoriaNotFound;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class HechoService implements IHechoService {
    private final IHechoRepository hechoRepository;
    private final IFuenteRepository fuenteRepository;
    private final INormalizacionService normalizacionService;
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
        logger.info("[Agregacion.HechoService] Guardando Hechos : {}", cantHechos);
        return Flux.fromIterable(hechoDTOs)
                .flatMap(hechoDTO -> {
                    OrigenHecho origen = hechoDTO.getOrigen();
                    Long idExterno = hechoDTO.getIdFuente();
                    return this.normalizacionService.normalizarCategoria(hechoDTO.getCategoria())
                            .switchIfEmpty(Mono.error(new CategoriaNotFound(hechoDTO.getCategoria())))
                            .flatMap(c -> this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(origen, idExterno)
                                    .switchIfEmpty(Mono.error(new FuenteNotFoundException(idExterno, origen)))
                                    .flatMap(f -> this.normalizacionService.normalizarUbiYFecha(hechoDTO, f, c))
                            );
                })
                .collectList()
                .flatMapMany(listaNormalizados ->
                        this.hechoRepository.saveAll(listaNormalizados)
                                .collectList()
                                .doOnNext(listaGuardados ->
                                        logger.info("[Agregacion.HechoService] Hechos guardados exitosamente: {}", listaGuardados.size())
                                )
                                .flatMapMany(Flux::fromIterable)
                )
                .map(HechoMapper::toDTO);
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
