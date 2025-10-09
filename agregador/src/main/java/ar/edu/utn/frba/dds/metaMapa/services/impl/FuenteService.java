package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.aplicativo.AgregacionURIsConfig;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteConflictError;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.FuenteOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteAdapterFactory;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.DinamicaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IFuenteService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.FuenteMapper;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class FuenteService implements IFuenteService {
    private final IFuenteRepository fuenteRepository;
    private final IHechoRepository hechoRepository;
    private final AgregacionURIsConfig agregacionURIsConfig;
    private static final Logger logger = LoggerFactory.getLogger(FuenteService.class);

    public FuenteService(IFuenteRepository fuenteRepository,
                         IHechoRepository hechoRepository,
                         AgregacionURIsConfig agregacionURIsConfig) {
        this.fuenteRepository = fuenteRepository;
        this.hechoRepository = hechoRepository;
        this.agregacionURIsConfig = agregacionURIsConfig;
    }

    @Override
    public Mono<Void> sendDeletedHechoToDinamica(Long idHecho) {
        return this.hechoRepository.findById(idHecho)
                .switchIfEmpty(Mono.error(new HechoNotFoundException(idHecho)))
                .flatMap(h -> this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(
                                h.getFuente().getTipoFuente(), h.getFuente().getId())
                .flatMap(fuente -> {
                    this.setBaseUrl(fuente);
                    fuente.setAdapter(FuenteAdapterFactory.createAdapter(fuente));
                    if(fuente.getAdapter() instanceof DinamicaAdapter da) {
                        da.sendDeletedHecho(fuente.getBaseUrl(), fuente.getUrl(), fuente.getIdFuenteExterna());
                    }
                    return Mono.empty();
                }));
    }

    @Override
    public Mono<FuenteOutputDTO> saveFuente(FuenteInputDTO f) {
        Fuente fuente = FuenteMapper.toDomain(f);
        logger.info("Guardando la Fuente: {} - {}", fuente.getIdFuenteExterna(), fuente.getTipoFuente());

        return this.fuenteRepository
                .findByTipoOrigenAndIdFuenteExterna(f.getTipoFuente(), f.getIdExterno())
                .hasElement()
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new FuenteConflictError(f.getIdExterno(), f.getTipoFuente()));
                    } else {
                        setBaseUrl(fuente);
                        return this.fuenteRepository.save(fuente);
                    }
                })
                .map(FuenteMapper::toDTO);
    }

    @Override
    public Mono<Void> deleteFuente(Long id) {
        return null;
    }

    @Override
    public Mono<List<Fuente>> findAllFuentes() {
        return this.fuenteRepository.findAll()       // Mono<List<Fuente>>
                .flatMapMany(Flux::fromIterable)     // Flux<Fuente>
                .collectList();                      // Mono<List<FuenteDTO>>
    }

    private void setBaseUrl(Fuente f) {
         switch (f.getTipoFuente()) {
            case DINAMICA -> f.setBaseUrl(agregacionURIsConfig.getBaseUrlDinamica());
            case ESTATICA -> f.setBaseUrl(agregacionURIsConfig.getBaseUrlEstatica());
            case PROXY -> f.setBaseUrl(agregacionURIsConfig.getBaseUrlProxy());
            default -> throw new IllegalStateException("Unexpected value: " + f.getTipoFuente());
        };
    }

    @Override
    public Mono<List<HechoInputDTO>> findHechosByFuente(Long id) {

        return this.fuenteRepository.findById(id)
                //.switchIfEmpty(Mono.error(new FuenteNotFoundException(fuenteMono, id)))
                .flatMapMany(fuente -> Flux.fromIterable(fuente.getHechos()))
                .collectList();
    }

}
