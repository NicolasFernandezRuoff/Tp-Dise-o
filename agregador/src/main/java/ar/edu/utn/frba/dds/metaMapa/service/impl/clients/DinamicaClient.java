package ar.edu.utn.frba.dds.metaMapa.service.impl.clients;

import ar.edu.utn.frba.dds.metaMapa.models.keys.HechoKey;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;

import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IDinamicaClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class DinamicaClient extends AbstractClient implements IDinamicaClient {
    public DinamicaClient(IAgregacionRepository agregacionRepository,
                           @Value("${dinamica.api.base-url}") String baseUrl) {
        super(agregacionRepository, baseUrl);
        setPATH_API("/api/dinamicas");
    }

    public Mono<Void> sendDeletedHecho(HechoKey hechoKey) {
        String PATH_ID_HECHO = pathIdHecho(hechoKey);
        String PATH_ID_FUENTE = pathIdFuente(hechoKey);
        return webClient.patch()
                .uri(uriBuilder -> uriBuilder
                        .path(pathDeleteHecho(PATH_ID_HECHO, PATH_ID_FUENTE))
                        .build())
                .retrieve()
                .bodyToMono(Void.class); // ToDo: agregar el manejo de la response, si es 4xx, hacer X cosa
    }

    public String pathIdHecho(HechoKey hechoKey) {
        return hechoKey.getIdHecho().toString();
    }

    private String pathDeleteHecho(String PATH_ID_HECHO, String PATH_ID_FUENTE) {
        return PATH_API + "/" + PATH_ID_FUENTE + "/hechos/" + PATH_ID_HECHO + "/eliminacion";
    }

    public String pathIdFuente(HechoKey hechoKey) {
        return hechoKey.getFuenteKey().getIdFuente().toString();
    }
}