package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.ILocalidadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class LocalidadService implements ILocalidadService {
    private final WebApiCallerService webApiCallerService;
    private final String localidadesUrl;

    public LocalidadService(WebApiCallerService webApiCallerService,
                            @Value("${localidad.url}") String localidadesUrl) {
        this.webApiCallerService = webApiCallerService;
        this.localidadesUrl = localidadesUrl;
    }

    public Flux<LocalidadDTO> getLocalidades(String agregacionUrl) {
        String urlCompleta = agregacionUrl.concat(localidadesUrl);
        return Mono.fromCallable(() -> webApiCallerService.getList(urlCompleta, LocalidadDTO.class))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }
}
