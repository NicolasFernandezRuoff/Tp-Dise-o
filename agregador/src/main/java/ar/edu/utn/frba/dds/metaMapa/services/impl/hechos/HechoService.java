package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CategoriaNotFound;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICategoriaRepository;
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
    private final ICategoriaRepository categoriaRepository;
    private final INormalizacionService normalizacionService;

    public HechoService(IHechoRepository hechoRepository,
                        IFuenteRepository fuenteRepository,
                        ICategoriaRepository categoriaRepository,
                        INormalizacionService normalizacionService) {
        this.hechoRepository = hechoRepository;
        this.normalizacionService = normalizacionService;
        this.categoriaRepository = categoriaRepository;
        this.fuenteRepository = fuenteRepository;
    }

    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoOutputDTO> saveHecho(HechoInputDTO hechoDTO) {
        OrigenHecho origen = hechoDTO.getOrigen();
        Long idExterno = hechoDTO.getIdFuente();
        return this.categoriaRepository.findByDescripcion(hechoDTO.getCategoria())
                .switchIfEmpty(Mono.error(new CategoriaNotFound(hechoDTO.getCategoria())))
                .flatMap(c -> this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(origen, idExterno)
                        .switchIfEmpty(Mono.error(new FuenteNotFoundException(idExterno, origen)))
                        .flatMap(f ->
                                this.normalizacionService.normalizar(hechoDTO, f, c)
                                        .flatMap(this.hechoRepository::saveHecho)))
                .map(HechoMapper::toDTO);
    }
    
    @Override
    public Flux<HechoOutputDTO> saveAll(List<HechoInputDTO> hechoDTOs) {
        return Flux.fromIterable(hechoDTOs)
                .flatMap(hechoDTO -> {
                    OrigenHecho origen = hechoDTO.getOrigen();
                    Long idExterno = hechoDTO.getIdFuente();
                    // ToDo: Tanto acá como en Save único, pasa esto de q se busca la categoria y si no se encuentra tira error
                    return this.categoriaRepository.findByDescripcion(hechoDTO.getCategoria())
                            .switchIfEmpty(Mono.error(new CategoriaNotFound(hechoDTO.getCategoria())))
                            .flatMap(c -> this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(origen, idExterno)
                                    .switchIfEmpty(Mono.error(new FuenteNotFoundException(idExterno, origen)))
                                    .flatMap(f -> this.normalizacionService.normalizar(hechoDTO, f, c))
                            );
                })
                .collectList()
                .flatMapMany(this.hechoRepository::saveAll) // saveAll de JPA
                .map(HechoMapper::toDTO);
    }

    @Override
    public Mono<List<HechoOutputDTO>> findAll(){
        return this.hechoRepository.findAll()
                .map(lista -> lista.stream()
                                .map(HechoMapper::toDTO)
                                .toList()
                        );
    }

}
