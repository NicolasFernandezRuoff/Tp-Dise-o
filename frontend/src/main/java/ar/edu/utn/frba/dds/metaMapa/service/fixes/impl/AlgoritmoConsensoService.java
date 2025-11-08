package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IAlgoritmoConsensoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class AlgoritmoConsensoService implements IAlgoritmoConsensoService {
    private final WebApiCallerService webApiCallerService;
    private final String agregadorUrl;
    private final String algoritmoConsensoUrl;

    public AlgoritmoConsensoService(@Value("${agregador.service.url}") String agregadorUrl,
                                    @Value("${algoritmo-consenso.url}") String algoritmoConsensoUrl,
                                    WebApiCallerService webApiCallerService) {
        this.webApiCallerService = webApiCallerService;
        this.agregadorUrl = agregadorUrl;
        this.algoritmoConsensoUrl = algoritmoConsensoUrl;
    }

    @Override
    public Flux<AlgoritmoConsensoDTO> getAlgoritmosConsenso() {
        String finalUrl = agregadorUrl + algoritmoConsensoUrl;
        return Mono.fromCallable(() -> webApiCallerService.getList(finalUrl, AlgoritmoConsensoDTO.class))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }
}
