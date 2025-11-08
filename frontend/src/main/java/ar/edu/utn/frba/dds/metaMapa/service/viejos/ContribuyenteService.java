package ar.edu.utn.frba.dds.metaMapa.service.viejos;
/*
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IContribuyenteService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class ContribuyenteService implements IContribuyenteService {
    private final WebClient webClientDinamica;

    public ContribuyenteService(
            @Value("${APIDinamica.api.base-url}") String baseUrlDinamica
    ) {
        this.webClientDinamica = WebClient.builder().baseUrl(baseUrlDinamica).build();
    }

    @Override
    public Mono<ContribuyenteDTO> obtenerContribuyente(Long idContribuyente) {
        return webClientDinamica.get()
                .uri("/contribuyentes/id/{id}", idContribuyente)
                .retrieve()
                .bodyToMono(ContribuyenteDTO.class)
                .onErrorResume(e -> {
                    System.err.println("Error al obtener contribuyente: " + e.getMessage());
                    return Mono.empty(); // o Mono.just(ContribuyenteDTO.builder().id(idContribuyente).build());
                });
    }

    @Override
    public Mono<ContribuyenteDTO> obtenerContribuyentePorEmail(String email) {
        return webClientDinamica.get()
                .uri("/contribuyentes/email/{email}", email)
                .retrieve()
                .bodyToMono(ContribuyenteDTO.class)
                .onErrorResume(e -> {
                    System.err.println("Error al obtener contribuyente: " + e.getMessage());
                    return Mono.empty(); // o Mono.just(ContribuyenteDTO.builder().id(idContribuyente).build());
                });
    }

    @Override
    public Mono<ContribuyenteDTO> crearUsuario(ContribuyenteDTO contribuyente) {
        System.out.println("Creando contribuyente: " + contribuyente);
        return webClientDinamica.post()
                .uri("/contribuyentes")
                .bodyValue(contribuyente)
                .retrieve()
                .bodyToMono(ContribuyenteDTO.class)
                .onErrorResume(e -> {
                    System.err.println("Error al crear contribuyente: " + e.getMessage());
                    return Mono.empty(); // o Mono.just(ContribuyenteDTO.builder().id(idContribuyente).build());
                });
    }
}

 */