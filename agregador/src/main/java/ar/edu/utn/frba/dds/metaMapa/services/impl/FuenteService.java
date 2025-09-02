package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.aplicativo.AgregacionURIsConfig;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteAdapterFactory;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.DinamicaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.HechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IFuenteService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.FuenteMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuples;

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
    public Mono<FuenteDTO> findByFuenteHashCode(FuenteHashCode f) {
        return this.fuenteRepository.findByFuenteHashCode(f)
                .map(FuenteMapper::toDTO);
    }

    @Override
    public Mono<Void> sendDeletedHechoToDinamica(Long idHecho) {
        return this.hechoRepository.findById(idHecho)
                .switchIfEmpty(Mono.error(new HechoNotFoundException(idHecho)))
                .flatMap(h -> this.findByFuenteHashCode(new FuenteHashCode(h.getOrigen(), h.getIdFuente()))
                        .map(f -> Tuples.of(h, f)))
                .flatMap(tuple -> {
                    Hecho h = tuple.getT1();
                    Fuente fuente = FuenteMapper.toDomain(tuple.getT2());
                    this.setBaseUrl(fuente);
                    fuente.setAdapter(FuenteAdapterFactory.createAdapter(fuente));
                    if (fuente.getTipoFuente() == OrigenHecho.DINAMICA) {
                        DinamicaAdapter adapter = (DinamicaAdapter) fuente.getAdapter();
                        logger.info("Enviándole a Dinámica el Hecho eliminado...");
                        return adapter.sendDeletedHecho(h.getIdHechoPorFuente());
                    } else {
                        return Mono.empty(); // no hacemos nada, devolvemos Mono<Void>
                    }
                });
    }

    @Override
    public Mono<FuenteDTO> saveFuente(FuenteDTO f) {
        Fuente fuente = FuenteMapper.toDomain(f);
        this.setBaseUrl(fuente);
        fuente.setAdapter(FuenteAdapterFactory.createAdapter(fuente));
        logger.info("Guardando la Fuente: {} - {}", fuente.getId(), fuente.getTipoFuente());
        return this.fuenteRepository.save(fuente)
                .map(FuenteMapper::toDTO);
    }

    @Override
    public Mono<Void> deleteFuente(FuenteDTO f) {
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
    public Mono<Long> getLastIdEstatica() {
        return this.fuenteRepository.getLastIdEstatica();
    }

}
