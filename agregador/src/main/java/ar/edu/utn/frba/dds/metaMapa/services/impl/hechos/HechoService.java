package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CategoriaNotFound;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;


@Service
public class HechoService implements IHechoService {
    private final IHechoRepository hechoRepository;
    private final IFuenteRepository fuenteRepository;
    private final INormalizacionService normalizacionService;

    public HechoService(IHechoRepository hechoRepository,
                        IFuenteRepository fuenteRepository,
                        INormalizacionService normalizacionService) {
        this.hechoRepository = hechoRepository;
        this.normalizacionService = normalizacionService;
        this.fuenteRepository = fuenteRepository;
    }

    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoOutputDTO> saveHecho(HechoInputDTO hechoDTO) {
        System.out.println("=== [AGREGADOR] Recibiendo hecho para guardar ===");
        System.out.println("  - Título: " + hechoDTO.getTitulo());
        System.out.println("  - Categoría: " + hechoDTO.getCategoria());
        System.out.println("  - Origen: " + hechoDTO.getOrigen());
        System.out.println("  - idFuente: " + hechoDTO.getIdFuente());

        OrigenHecho origen = hechoDTO.getOrigen();
        Long idExterno = hechoDTO.getIdFuente();
        
        System.out.println("🔍 Buscando fuente con: origen=" + origen + ", idExterno=" + idExterno);
        
        return this.normalizacionService.normalizarCategoria(hechoDTO.getCategoria())
                .doOnNext(c -> System.out.println("✅ Categoría normalizada: " + c.getDescripcion()))
                .switchIfEmpty(Mono.error(new CategoriaNotFound(hechoDTO.getCategoria())))
                .flatMap(c -> this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(origen, idExterno)
                        .doOnNext(f -> System.out.println("✅ Fuente encontrada: ID=" + f.getId() + ", tipoFuente=" + f.getTipoFuente() + ", idExterno=" + f.getIdFuenteExterna()))
                        .switchIfEmpty(Mono.defer(() -> {
                            System.err.println("❌ Fuente NO encontrada con origen=" + origen + ", idExterno=" + idExterno);
                            return Mono.error(new FuenteNotFoundException(idExterno, origen));
                        }))
                        .flatMap(f ->
                                this.normalizacionService.normalizarUbiYFecha(hechoDTO, f, c)
                                        .doOnNext(h -> System.out.println("✅ Hecho normalizado: " + h.getTitulo()))
                                        .switchIfEmpty(Mono.error(new HechoNotFoundException(hechoDTO.getIdHechoExterno())))
                                        .flatMap(this.hechoRepository::saveHecho)
                        ))
                .map(HechoMapper::toDTO)
                .doOnSuccess(dto -> System.out.println("🎉 Hecho guardado exitosamente en agregador con ID: " + dto.getId()))
                .doOnError(error -> System.err.println("❌ Error guardando hecho en agregador: " + error.getMessage()));
    }

    @Override
    public Flux<HechoOutputDTO> saveAll(List<HechoInputDTO> hechoDTOs) {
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
                .flatMapMany(this.hechoRepository::saveAll) // saveAll de JPA
                .map(HechoMapper::toDTO);
    }


    @Override
    public Mono<List<HechoOutputDTO>> findAll() {
        return this.hechoRepository.findAll()
                .map(lista -> lista.stream()
                                .map(HechoMapper::toDTO)
                                .toList()
                        );
    }

}
