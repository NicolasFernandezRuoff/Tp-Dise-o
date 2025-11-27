package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos;
import io.sentry.Sentry;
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
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        // AUMENTAR LÍMITE: De 256KB a 16MB (o lo que necesites)
                        .maxInMemorySize(16 * 1024 * 1024))
                .build();
        System.out.println(" [HttpAgregadorHechosAdapter] Inicializado con baseUrl: " + baseUrl);
    }

    @Override
    public List<Hecho> getHechos() {
        String PATH_HECHOS = "/hechos";
        String fullUrl = baseUrl + PATH_HECHOS;
        System.out.println(" [HttpAgregadorHechosAdapter] Intentando conectar a: " + fullUrl);
        
        try {
            // Primero obtener el JSON crudo para ver qué estamos recibiendo
            String jsonRaw = webClient.get()
                    .uri(PATH_HECHOS)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // Ahora intentar deserializar
            List<Hecho> hechos = webClient.get()
                    .uri(PATH_HECHOS)
                    .retrieve()
                    .bodyToFlux(HechoInputDTO.class)
                    .doOnError(error -> {
                        Sentry.captureException(error);
                        System.err.println("   Mensaje: " + error.getMessage());
                        System.err.println("   Tipo: " + error.getClass().getName());
                        if (error.getCause() != null) {
                            System.err.println("   Causa raíz: " + error.getCause().getMessage());
                            System.err.println("   Tipo de causa: " + error.getCause().getClass().getName());
                        }
                        error.printStackTrace();
                    })
                    .map(HechoInputDTO::fromEntity)
                    .collectList()
                    .block();
            
            System.out.println(" [HttpAgregadorHechosAdapter] Conexión exitosa. Hechos obtenidos: " + (hechos != null ? hechos.size() : 0));
            return hechos;
        } catch (Exception e) {
            System.err.println(" [HttpAgregadorHechosAdapter] Error al obtener hechos: " + e.getMessage());
            System.err.println(" [HttpAgregadorHechosAdapter] Tipo de error: " + e.getClass().getName());
            Sentry.captureException(e);
            if (e.getCause() != null) {
                System.err.println(" [HttpAgregadorHechosAdapter] Causa: " + e.getCause().getMessage());
                System.err.println(" [HttpAgregadorHechosAdapter] Tipo de causa: " + e.getCause().getClass().getName());
            }
            e.printStackTrace();
            throw new RuntimeException("No se pudo conectar con el servicio del agregador en " + fullUrl + ". Verifique que el servicio esté corriendo.", e);
        }
    }
}
