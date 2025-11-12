<<<<<<< HEAD:gestionUsuario/src/main/java/ar/edu/utn/frba/dds/metaMapa/service/impl/ContribuyenteService.java
package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IContribuyenteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
=======
package ar.edu.utn.frba.dds.metaMapa.service.viejos;
/*
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IContribuyenteService;
>>>>>>> Entrega_05:frontend/src/main/java/ar/edu/utn/frba/dds/metaMapa/service/viejos/ContribuyenteService.java
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
public class ContribuyenteService implements IContribuyenteService {
    private static final Logger logger = LoggerFactory.getLogger(ContribuyenteService.class);
    private final WebClient webClientDinamica;
    private final String baseUrlDinamica;

    public ContribuyenteService(
            @Value("${APIDinamica.api.base-url}") String baseUrlDinamica
    ) {
        this.baseUrlDinamica = baseUrlDinamica;
        this.webClientDinamica = WebClient.builder().baseUrl(baseUrlDinamica).build();
        logger.info("ContribuyenteService inicializado con URL: {}", baseUrlDinamica);
    }

    @Override
    public Mono<ContribuyenteDTO> obtenerContribuyente(Long idContribuyente) {
        String url = baseUrlDinamica + "/contribuyentes/id/" + idContribuyente;
        logger.info("Obteniendo contribuyente por ID: {} desde {}", idContribuyente, url);
        
        return webClientDinamica.get()
                .uri("/contribuyentes/id/{id}", idContribuyente)
                .retrieve()
                .bodyToMono(ContribuyenteDTO.class)
                .doOnSuccess(dto -> logger.info("Contribuyente obtenido exitosamente: ID={}", dto.getIdContribuyente()))
                .onErrorResume(e -> {
                    if (e instanceof WebClientResponseException) {
                        WebClientResponseException wcre = (WebClientResponseException) e;
                        logger.error("Error HTTP {} al obtener contribuyente ID={}: {} - Respuesta: {}", 
                            wcre.getStatusCode(), idContribuyente, wcre.getMessage(), wcre.getResponseBodyAsString());
                    } else {
                        logger.error("Error al obtener contribuyente ID={}: {}", idContribuyente, e.getMessage(), e);
                    }
                    return Mono.empty();
                });
    }

    @Override
    public Mono<ContribuyenteDTO> obtenerContribuyentePorEmail(String email) {
        String url = baseUrlDinamica + "/contribuyentes/email/" + email;
        logger.info("Obteniendo contribuyente por email: {} desde {}", email, url);
        
        return webClientDinamica.get()
                .uri("/contribuyentes/email/{email}", email)
                .retrieve()
                .bodyToMono(ContribuyenteDTO.class)
                .doOnSuccess(dto -> {
                    if (dto != null) {
                        logger.info("Contribuyente encontrado: ID={}, Email={}", dto.getIdContribuyente(), dto.getEmail());
                    }
                })
                .onErrorResume(e -> {
                    if (e instanceof WebClientResponseException) {
                        WebClientResponseException wcre = (WebClientResponseException) e;
                        logger.warn("Error HTTP {} al buscar contribuyente con email={}: {} - Respuesta: {}", 
                            wcre.getStatusCode(), email, wcre.getMessage(), wcre.getResponseBodyAsString());
                    } else {
                        logger.warn("Error al buscar contribuyente con email={}: {}", email, e.getMessage());
                        logger.debug("Detalles del error:", e);
                    }
                    return Mono.empty();
                });
    }

    @Override
    public Mono<ContribuyenteDTO> crearUsuario(ContribuyenteDTO contribuyente) {
        String url = baseUrlDinamica + "/contribuyentes";
        logger.info("=== CREANDO CONTRIBUYENTE EN DINÁMICAS ===");
        logger.info("URL: {}", url);
        logger.info("Email: {}", contribuyente.getEmail());
        logger.info("Nombre: {}", contribuyente.getNombre());
        logger.info("Apellido: {}", contribuyente.getApellido());
        logger.info("Rol: {}", contribuyente.getRol());
        logger.info("DTO completo: {}", contribuyente);
        
        // Verificar si el usuario ya existe antes de intentar crearlo
        return obtenerContribuyentePorEmail(contribuyente.getEmail())
                .flatMap(usuarioExistente -> {
                    logger.warn("El usuario con email {} ya existe (ID: {})", 
                        contribuyente.getEmail(), usuarioExistente.getIdContribuyente());
                    return Mono.<ContribuyenteDTO>error(new ar.edu.utn.frba.dds.metaMapa.exception.UsuarioYaExisteException(
                        "El usuario con el email " + contribuyente.getEmail() + " ya existe"));
                })
                .switchIfEmpty(Mono.defer(() ->
                    // Si no existe, intentar crearlo
                    webClientDinamica.post()
                            .uri("/contribuyentes")
                            .bodyValue(contribuyente)
                            .retrieve()
                            .bodyToMono(ContribuyenteDTO.class)
                            .doOnSuccess(dto -> {
                                if (dto != null) {
                                    logger.info("=== CONTRIBUYENTE CREADO EXITOSAMENTE ===");
                                    logger.info("ID asignado: {}", dto.getIdContribuyente());
                                    logger.info("Email: {}", dto.getEmail());
                                } else {
                                    logger.warn("Respuesta null al crear contribuyente");
                                }
                            })
                            .onErrorResume(e -> {
                                logger.error("=== ERROR AL CREAR CONTRIBUYENTE ===");
                                if (e instanceof WebClientResponseException) {
                                    WebClientResponseException wcre = (WebClientResponseException) e;
                                    logger.error("Código HTTP: {}", wcre.getStatusCode());
                                    logger.error("Mensaje: {}", wcre.getMessage());
                                    logger.error("Respuesta del servidor: {}", wcre.getResponseBodyAsString());
                                    
                                    // Detectar si es un error de usuario duplicado por el error de BD
                                    String respuesta = wcre.getResponseBodyAsString().toLowerCase();
                                    if (wcre.getStatusCode().value() == 500 && 
                                        (respuesta.contains("did not return a unique result") ||
                                         respuesta.contains("incorrectresultsizedataaccessexception") ||
                                         respuesta.contains("nonuniqueresultexception") ||
                                         respuesta.contains("ya existe") || 
                                         respuesta.contains("duplicate") || 
                                         respuesta.contains("already exists"))) {
                                        return Mono.error(new ar.edu.utn.frba.dds.metaMapa.exception.UsuarioYaExisteException(
                                            "El usuario con el email " + contribuyente.getEmail() + " ya existe", e));
                                    }
                                } else {
                                    logger.error("Tipo de error: {}", e.getClass().getName());
                                    logger.error("Mensaje: {}", e.getMessage());
                                }
                                // NO retornar Mono.empty() - propagar el error
                                return Mono.error(new RuntimeException("Error al crear contribuyente en dinámicas: " + e.getMessage(), e));
                            })
                ));
    }
}

 */