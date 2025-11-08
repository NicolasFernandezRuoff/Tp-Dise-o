package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IMunicipioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class MunicipioService implements IMunicipioService {
    private final WebApiCallerService webApiCallerService;
    private final String municipiosUrl;

    public MunicipioService(WebApiCallerService webApiCallerService,
                            @Value("${municipio.url}") String municipiosUrl) {
        this.webApiCallerService = webApiCallerService;
        this.municipiosUrl = municipiosUrl;
    }

    public Flux<MunicipioDTO> getMunicipios(String agregacionUrl) {
        String urlCompleta = agregacionUrl.concat(municipiosUrl);
        return Mono.fromCallable(() -> webApiCallerService.getList(urlCompleta, MunicipioDTO.class))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }
}
