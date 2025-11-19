package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
public class HttpAgregadorHechosAdapter implements IAdapterHechos {

    private final WebClient webClient;
    private final String baseUrl;

    public HttpAgregadorHechosAdapter(@Value("${APIAgregacion.api.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
        System.out.println(" [HttpAgregadorHechosAdapter] Inicializado con baseUrl: " + baseUrl);
    }

    @Override
    public List<Hecho> getHechos() {
        String PATH_HECHOS = "/hechos";
        String fullUrl = baseUrl + PATH_HECHOS;
        System.out.println(" [HttpAgregadorHechosAdapter] Intentando conectar a: " + fullUrl);
        
        try {
            List<Hecho> hechos = webClient.get()
                    .uri(PATH_HECHOS)
                    .retrieve()
                    .bodyToFlux(HechoInputDTO.class)
                    .map(HechoInputDTO::fromEntity)
                    .collectList()
                    .block();
            
            System.out.println(" [HttpAgregadorHechosAdapter] Conexión exitosa. Hechos obtenidos: " + (hechos != null ? hechos.size() : 0));
            return hechos;
        } catch (Exception e) {
            System.out.println(" [HttpAgregadorHechosAdapter] Error al obtener hechos: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("No se pudo conectar con el servicio del agregador en " + fullUrl + ". Verifique que el servicio esté corriendo.", e);
        }
    }
}
