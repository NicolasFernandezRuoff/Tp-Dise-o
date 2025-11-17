package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.BasicAdapterInterface;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

public class HttpAgregadorHechosAdapter implements IAdapterHechos, BasicAdapterInterface {

    private static HttpAgregadorHechosAdapter instance;
    private final WebClient webClient;

    private HttpAgregadorHechosAdapter() {
        String baseUrl = this.loadBaseUrl(PROPERTY);
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public static synchronized HttpAgregadorHechosAdapter getInstance() {
        if (instance == null) {
            instance = new HttpAgregadorHechosAdapter();
        }
        return instance;
    }


    @Override
    public List<Hecho> getHechos() {
        String PATH_HECHOS = "/hechos";
        String baseUrl = this.loadBaseUrl(PROPERTY);
        System.out.println(" [HttpAgregadorHechosAdapter] Intentando conectar a: " + baseUrl + PATH_HECHOS);
        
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
            throw new RuntimeException("No se pudo conectar con el servicio del agregador en " + baseUrl + PATH_HECHOS + ". Verifique que el servicio esté corriendo.", e);
        }
    }
}
