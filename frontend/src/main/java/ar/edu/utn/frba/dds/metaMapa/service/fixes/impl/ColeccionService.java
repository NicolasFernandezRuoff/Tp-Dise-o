package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IAlgoritmoConsensoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class ColeccionService implements IColeccionService {
    private final IAlgoritmoConsensoService algoritmoDeConsensoService;
    private final WebApiCallerService webApiCallerService;
    private final String agregadorUrl;
    private final String coleccionUrl;
    private final String navegacionUrl;

    public ColeccionService(IAlgoritmoConsensoService algoritmoDeConsensoService,
                            WebApiCallerService webApiCallerService,
                            @Value("${agregador.service.url}") String agregadorUrl,
                            @Value("${coleccion.url}") String coleccionUrl,
                            @Value("${navegacion.url}") String navegacionUrl) {
        this.algoritmoDeConsensoService = algoritmoDeConsensoService;
        this.webApiCallerService = webApiCallerService;
        this.agregadorUrl = agregadorUrl;
        this.coleccionUrl = coleccionUrl;
        this.navegacionUrl = navegacionUrl;
    }

    @Override
    public Flux<ColeccionDTO> buscarTodas(FiltroColeccionDTO filtros) {
        String finalUrl = agregadorUrl + coleccionUrl;
        return Mono.fromCallable(() -> this.webApiCallerService.getList(finalUrl, ColeccionDTO.class))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<ColeccionDTO> crearColeccion(ColeccionDTO nuevaColeccion) {
        String finalUrl = agregadorUrl + coleccionUrl;
        return Mono.fromCallable(() -> this.webApiCallerService.post(finalUrl, nuevaColeccion, ColeccionDTO.class))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<HechoInputDTO> obtenerHechosDe(Long idColeccion, ModoNavegacion modo) {
        String finalUrl = navegacionUrl + coleccionUrl + "/" + idColeccion + "/hechos/";
        String modoUrl = switch (modo) {
            case CONSENSUADOS -> "consensuados";
            default -> "irrestrictos";
        };

        return Mono.fromCallable(() -> webApiCallerService.getList(finalUrl + modoUrl, HechoInputDTO.class))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }
    
    @Override
    public Flux<AlgoritmoConsensoDTO> obtenerAlgoritmosConsenso() {
        return algoritmoDeConsensoService.getAlgoritmosConsenso();
    }
}
