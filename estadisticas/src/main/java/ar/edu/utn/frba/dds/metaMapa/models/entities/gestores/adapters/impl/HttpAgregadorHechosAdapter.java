package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
public class HttpAgregadorHechosAdapter implements IAdapterHechos {
@Component
public class HttpAgregadorHechosAdapter implements IAdapterHechos {

    private final WebClient webClient;
    private final String baseUrl;
    private final String baseUrl;

    public HttpAgregadorHechosAdapter(@Value("${APIAgregacion.api.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
    public HttpAgregadorHechosAdapter(@Value("${APIAgregacion.api.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
        System.out.println(" [HttpAgregadorHechosAdapter] Inicializado con baseUrl: " + baseUrl);
    }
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
            
            System.out.println(" [HttpAgregadorHechosAdapter] ===== JSON CRUDO RECIBIDO =====");
            System.out.println(jsonRaw != null && jsonRaw.length() > 500 ? jsonRaw.substring(0, 500) + "..." : jsonRaw);
            System.out.println(" [HttpAgregadorHechosAdapter] ===== FIN JSON CRUDO =====");
            
            // Ahora intentar deserializar
            List<Hecho> hechos = webClient.get()
                    .uri(PATH_HECHOS)
                    .retrieve()
                    .bodyToFlux(HechoInputDTO.class)
                    .doOnNext(dto -> {
                        System.out.println(" [HttpAgregadorHechosAdapter] DTO recibido - ID: " + dto.getId());
                        if (dto.getFuenteDTO() != null) {
                            System.out.println("   - FuenteDTO ID: " + dto.getFuenteDTO().getId());
                        }
                        if (dto.getCategoria() != null) {
                            System.out.println("   - Categoría: " + dto.getCategoria().getNombre());
                        }
                        if (dto.getProvincia() != null) {
                            System.out.println("   - Provincia: " + dto.getProvincia().getNombre());
                        }
                    })
                    .doOnError(error -> {
                        System.err.println(" [HttpAgregadorHechosAdapter] ========================================");
                        System.err.println(" [HttpAgregadorHechosAdapter] ERROR durante deserialización:");
                        System.err.println(" [HttpAgregadorHechosAdapter] ========================================");
                        System.err.println("   Mensaje: " + error.getMessage());
                        System.err.println("   Tipo: " + error.getClass().getName());
                        if (error.getCause() != null) {
                            System.err.println("   Causa raíz: " + error.getCause().getMessage());
                            System.err.println("   Tipo de causa: " + error.getCause().getClass().getName());
                        }
                        System.err.println(" [HttpAgregadorHechosAdapter] ========================================");
                        System.err.println(" [HttpAgregadorHechosAdapter] Stack trace completo:");
                        error.printStackTrace();
                        System.err.println(" [HttpAgregadorHechosAdapter] ========================================");
                    })
                    .map(HechoInputDTO::fromEntity)
                    .collectList()
                    .block();
            
            System.out.println(" [HttpAgregadorHechosAdapter] Conexión exitosa. Hechos obtenidos: " + (hechos != null ? hechos.size() : 0));
            return hechos;
        } catch (Exception e) {
            System.err.println(" [HttpAgregadorHechosAdapter] Error al obtener hechos: " + e.getMessage());
            System.err.println(" [HttpAgregadorHechosAdapter] Tipo de error: " + e.getClass().getName());
            if (e.getCause() != null) {
                System.err.println(" [HttpAgregadorHechosAdapter] Causa: " + e.getCause().getMessage());
                System.err.println(" [HttpAgregadorHechosAdapter] Tipo de causa: " + e.getCause().getClass().getName());
            }
            e.printStackTrace();
            throw new RuntimeException("No se pudo conectar con el servicio del agregador en " + fullUrl + ". Verifique que el servicio esté corriendo.", e);
        }
    }
}
