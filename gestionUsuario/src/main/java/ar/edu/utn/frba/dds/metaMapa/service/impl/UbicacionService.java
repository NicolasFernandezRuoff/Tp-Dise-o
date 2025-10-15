package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IUbicacionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class UbicacionService implements IUbicacionService {

    private final WebClient webClientAgregador;

    public UbicacionService(
            @Value("${APIAgregacion.api.base-url}") String baseUrlAgregador) {
        this.webClientAgregador = WebClient.builder().baseUrl(baseUrlAgregador).build();
    }

    @Override
    public Flux<ProvinciaDTO> obtenerTodasLasProvincias() {
        return webClientAgregador.get()
                .uri("/provincias")
                .retrieve()
                .bodyToFlux(ProvinciaDTO.class)
                .onErrorResume(e -> {
                    System.err.println("Error al obtener provincias: " + e.getMessage());
                    return Flux.empty(); // Devuelve un flujo vacío en caso de error
                });
    }

    @Override
    public Flux<MunicipioDTO> obtenerTodosLosMunicipios() {
        return webClientAgregador.get()
                .uri("/municipios") // corregido el typo
                .retrieve()
                .bodyToFlux(MunicipioDTO.class)
                .onErrorResume(e -> {
                    System.err.println("Error al obtener municipios: " + e.getMessage());
                    return Flux.empty();
                });
    }

    @Override
    public Flux<LocalidadDTO> obtenerTodasLasLocalidades() {
        return webClientAgregador.get()
                .uri("/localidades")
                .retrieve()
                .bodyToFlux(LocalidadDTO.class)
                .onErrorResume(e -> {
                    System.err.println("Error al obtener localidades: " + e.getMessage());
                    return Flux.empty();
                });
    }

}
