package ar.edu.utn.frba.dds.metaMapa.services.port.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterOutputDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Component
public class WebClientAuthSSOAdapter {

    private final WebClient webClient;
    private final String baseUrl;

    public WebClientAuthSSOAdapter(@Value("${APIAuthSSO.api.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    /**
     * Obtiene un usuario de auth-sso por su ID.
     * Asume que auth-sso tiene un endpoint GET /api/auth/users/{id}
     */
    public Mono<UserRegisterOutputDTO> obtenerUsuarioPorId(Long id) {
        System.out.println("=== [AGREGADOR->AUTH-SSO] Obteniendo usuario por ID ===");
        System.out.println("URL base: " + baseUrl);
        System.out.println("ID: " + id);
        
        return webClient.get()
                .uri("/api/auth/users/{id}", id)
                .retrieve()
                .bodyToMono(UserRegisterOutputDTO.class)
                .doOnSuccess(usuario -> System.out.println(" Usuario obtenido desde auth-sso: " + usuario.getEmail()))
                .doOnError(error -> {
                    if (error instanceof WebClientResponseException) {
                        WebClientResponseException ex = (WebClientResponseException) error;
                        System.err.println(" Error al obtener usuario desde auth-sso. Status: " + ex.getStatusCode() + ", Mensaje: " + ex.getMessage());
                    } else {
                        System.err.println(" Error al obtener usuario desde auth-sso: " + error.getMessage());
                    }
                });
    }

    /**
     * Obtiene un usuario de auth-sso por su email
     */
    public Mono<UserRegisterOutputDTO> obtenerUsuarioPorEmail(String email) {
        System.out.println("=== [AGREGADOR->AUTH-SSO] Obteniendo usuario por email ===");
        System.out.println("URL base: " + baseUrl);
        System.out.println("Email: " + email);
        
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/auth/users/email")
                        .queryParam("email", email)
                        .build())
                .retrieve()
                .bodyToMono(UserRegisterOutputDTO.class)
                .doOnSuccess(usuario -> System.out.println(" Usuario obtenido desde auth-sso: " + usuario.getEmail()))
                .doOnError(error -> {
                    if (error instanceof WebClientResponseException) {
                        WebClientResponseException ex = (WebClientResponseException) error;
                        System.err.println(" Error al obtener usuario desde auth-sso. Status: " + ex.getStatusCode() + ", Mensaje: " + ex.getMessage());
                    } else {
                        System.err.println(" Error al obtener usuario desde auth-sso: " + error.getMessage());
                    }
                });
    }
}

