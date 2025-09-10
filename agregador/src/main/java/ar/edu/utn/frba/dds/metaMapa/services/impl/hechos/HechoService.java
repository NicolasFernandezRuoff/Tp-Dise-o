package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CategoriaNotFound;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;import java.util.Map;


@Service
public class HechoService implements IHechoService {
    private final IHechoRepository hechoRepository;
    private final List<INormalizadorHecho> normalizadores;
    private final IFuenteRepository fuenteRepository;
    private final ICategoriaRepository categoriaRepository;
    private final INormalizacionService normalizacionService;

    public HechoService(IHechoRepository hechoRepository, List<INormalizadorHecho> normalizadores) {
    public HechoService(IHechoRepository hechoRepository,
                        IFuenteRepository fuenteRepository,
                        ICategoriaRepository categoriaRepository) {
    public HechoService(IHechoRepository hechoRepository, INormalizacionService normalizacionService) {
        this.hechoRepository = hechoRepository;
        this.normalizacionService = normalizacionService;
        this.normalizadores = normalizadores;
        this.categoriaRepository = categoriaRepository;
        this.fuenteRepository = fuenteRepository;
    }

    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoDTO> saveHecho(HechoDTO hechoDTO) {
        Hecho hechoNuevo = HechoMapper.toDomain(hechoDTO);
        
        // Aplicar normalización antes de guardar
        Hecho hechoNormalizado = normalizacionService.normalizar(hechoNuevo);
        
        return hechoRepository.saveHecho(hechoNormalizado)
    public Mono<HechoOutputDTO> saveHecho(HechoInputDTO hechoDTO) {
        OrigenHecho origen = hechoDTO.getOrigen();
        Long idExterno = hechoDTO.getIdFuente();
        return this.categoriaRepository.findByDescripcion(hechoDTO.getCategoria())
                .switchIfEmpty(Mono.error(new CategoriaNotFound(hechoDTO.getCategoria())))
                .flatMap(c -> this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(origen, idExterno)
                        .switchIfEmpty(Mono.error(new FuenteNotFoundException(idExterno, origen)))
                        .flatMap(f -> this.hechoRepository.saveHecho(
                                HechoMapper.toDomain(hechoDTO, f, c))))
                .map(HechoMapper::toDTO);
    }

    @Override
    public Flux<HechoOutputDTO> saveAll(List<HechoInputDTO> hechoDTOs) {
        return Flux.fromIterable(hechoDTOs)
                .flatMap(hechoDTO -> {
                    OrigenHecho origen = hechoDTO.getOrigen();
                    Long idExterno = hechoDTO.getIdFuente();

                    return this.categoriaRepository.findByDescripcion(hechoDTO.getCategoria())
                            .switchIfEmpty(Mono.error(new CategoriaNotFound(hechoDTO.getCategoria())))
                            .flatMap(c -> this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(origen, idExterno)
                                    .switchIfEmpty(Mono.error(new FuenteNotFoundException(idExterno, origen)))
                                    .map(f -> HechoMapper.toDomain(hechoDTO, f, c))
                            );
                })
                .collectList()
                .map(h -> h.normalizarHecho(h))
                .collectList()// aquí obtenemos List<Hecho>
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

    @Override
    public Flux<HechoDTO> findHechosByFuente(Long idFuente, OrigenHecho origen) {
        return this.hechoRepository.findHechosByFuente(idFuente, origen)
                .flatMapMany(Flux::fromIterable)
                .filter(h -> !h.isEliminado())
                .map(HechoMapper::toDTO);

    }

    @Override
    public Mono<Hecho> findHechoByHechoKey(HechoHashCode hechoKey) {
        return this.hechoRepository.findByHechoKey(hechoKey)
                .filter(hecho -> !hecho.isEliminado());
    }

    /**
     * Normaliza un hecho aplicando todos los normalizadores disponibles.
     */
    private Hecho normalizarHecho(Hecho hecho) {
        if (hecho == null) {
            return null;
        }

        Hecho hechoNormalizado = hecho;

        for (INormalizadorHecho normalizador : normalizadores) {
            try {
                hechoNormalizado = normalizador.normalizar(hechoNormalizado);
            } catch (Exception e) {
                // Log del error pero continuar con otros normalizadores
                System.err.println("Error al normalizar hecho con " +
                                 normalizador.getClass().getSimpleName() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }

        return hechoNormalizado;
    }

    /**
     * Guarda múltiples hechos aplicando normalización a cada uno.
     */
    public Flux<HechoDTO> saveHechos(List<HechoDTO> hechos) {
        if (hechos == null || hechos.isEmpty()) {
            return Flux.empty();
        }

        return Flux.fromIterable(hechos)
                .flatMap(this::saveHecho);

    @Override
    public Mono<Hecho> findById(Long id) {
        return this.hechoRepository.findById(id)
                .filter(hecho -> !hecho.isEliminado());
    }


}
