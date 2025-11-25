package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.aplicativo.AgregacionURIsConfig;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.FuenteConflictError;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.FuenteOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteAdapterFactory;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl.DinamicaAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IFuenteService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.FuenteMapper;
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
        System.out.println("=== [FUENTE SERVICE] Enviando hecho eliminado a dinámica ===");
        System.out.println("ID Hecho: " + idHecho);
        logger.info("[Agregacion.FuenteService] Enviando Hecho con ID: {} para ser eliminado en Dinámica", idHecho);
        return this.hechoRepository.findById(idHecho)
                .switchIfEmpty(Mono.error(new HechoNotFoundException(idHecho)))
                .doOnNext(h -> System.out.println("Hecho encontrado: ID=" + h.getId() + ", Fuente ID=" + h.getFuente().getId()))
                .flatMap(h -> this.fuenteRepository.findByTipoOrigenAndIdFuenteExterna(
                                h.getFuente().getTipoFuente(), h.getFuente().getId())
                .flatMap(fuente -> {
                    System.out.println("Fuente encontrada: ID Externa=" + fuente.getIdFuenteExterna() + 
                                     ", Tipo=" + fuente.getTipoFuente() + 
                                     ", URL=" + fuente.getUrl());
                    this.setBaseUrl(fuente);
                    fuente.setAdapter(FuenteAdapterFactory.createAdapter(fuente));
                    if(fuente.getAdapter() instanceof DinamicaAdapter da) {
                        // Construir el resourcePath correcto: /{idFuente}
                        String resourcePath = "/" + fuente.getIdFuenteExterna();
                        System.out.println("Llamando a DinamicaAdapter con baseUrl=" + fuente.getBaseUrl() + 
                                         ", resourcePath=" + resourcePath + 
                                         ", idHecho=" + idHecho);
                        // Convertir la llamada bloqueante a reactiva usando Mono.fromCallable
                        return Mono.fromCallable(() -> da.sendDeletedHecho(fuente.getBaseUrl(), resourcePath, idHecho))
                                .then()
                                .doOnSuccess(v -> System.out.println("Notificación enviada exitosamente a dinámica"))
                                .doOnError(e -> System.err.println("Error al enviar notificación a dinámica: " + e.getMessage()));
                    }
                    return Mono.empty();
                }));
    }

    @Override
    public Mono<FuenteOutputDTO> saveFuente(FuenteInputDTO f) {
        Fuente fuente = FuenteMapper.toDomain(f);
        logger.info("[Agregacion.FuenteService] Guardando la Fuente: {} - {}", fuente.getIdFuenteExterna(), fuente.getTipoFuente());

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
                .doOnNext(fg -> logger.info("[Agregacion.FuenteService] Fuente guardada con ID: {}", fg.getId()))
                .map(FuenteMapper::toDTO);
    }

    @Override
    public Mono<Void> deleteFuente(Long id) {
        return null;
    }

    @Override
    public Mono<List<FuenteOutputDTO>> findAllFuentes() {
        return this.fuenteRepository.findAll()
                .flatMapMany(Flux::fromIterable)
                .map(FuenteMapper::toDTO)
                .collectList();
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
                .flatMapMany(fuente -> Flux.fromIterable(fuente.getHechos()))
                .collectList();
    }
}
