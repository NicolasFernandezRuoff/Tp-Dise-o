package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IProvinciaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class ProvinciaService implements IProvinciaService {
    private final WebApiCallerService webApiCallerService;
    private final String provinciasUrl;

    public ProvinciaService(WebApiCallerService webApiCallerService,
                            @Value("${provincia.url}") String provinciasUrl) {
        this.webApiCallerService = webApiCallerService;
        this.provinciasUrl = provinciasUrl;
    }

    public Flux<ProvinciaDTO> getProvincias(String agregacionUrl) {
        String urlCompleta = agregacionUrl.concat(provinciasUrl);
        return Mono.fromCallable(() -> webApiCallerService.getList(urlCompleta, ProvinciaDTO.class))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }
}
