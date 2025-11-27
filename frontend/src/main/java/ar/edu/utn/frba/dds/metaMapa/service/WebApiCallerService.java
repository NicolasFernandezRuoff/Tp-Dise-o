package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.dto.dtosCaller.AuthResponseDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.dtosCaller.RefreshTokenDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.ResolvableType;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

/**
 * Servicio genérico para hacer llamadas HTTP con manejo automático de tokens
 */
@Service
public class WebApiCallerService {

    private final WebClient webClientAuth;
    private final WebClient webClientGateway;

    public WebApiCallerService(@Value("${auth.service.url}") String authServiceUrl,
                               @Value("${gateway.service.url}") String gatewayServiceUrl) {
        this.webClientAuth = WebClient.builder().baseUrl(authServiceUrl).build();
        this.webClientGateway = WebClient.builder().baseUrl(gatewayServiceUrl).build();
    }

    /**
     * Ejecuta una llamada al API con manejo automático de refresh token
     * @param apiCall función que ejecuta la llamada al API
     * @return resultado de la llamada al API
     */
    public <T> T executeWithTokenRetry(ApiCall<T> apiCall) {
        String accessToken = getAccessTokenFromSession();
        String refreshToken = getRefreshTokenFromSession();

        if (accessToken == null) {
            System.out.println("[WebApiCallerService] Advertencia: No hay token en sesión. Se intentará llamada anónima si el método lo permite.");
            throw new RuntimeException("No hay token de acceso disponible");
        }

        try {
            // Primer intento con el token actual
            return apiCall.execute(accessToken);
        } catch (WebClientResponseException e) {
            // IMPORTANTE: Solo intentar refresh en 401 (token expirado), NO en 403 (sin permisos)
            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED && refreshToken != null) {
                try {
                    // Token expirado, intentar refresh
                    AuthResponseDTO newTokens = refreshToken(refreshToken);

                    // Segundo intento con el nuevo token
                    return apiCall.execute(newTokens.getToken());
                } catch (Exception refreshError) {
                    throw new RuntimeException("Error al refrescar token y reintentar: " + refreshError.getMessage(), refreshError);
                }
            }
            // 403 Forbidden = Usuario autenticado pero sin permisos (no intentar refresh)
            if(e.getStatusCode() == HttpStatus.FORBIDDEN){
                throw new RuntimeException("No tienes permisos para acceder a este recurso");
            }
            if(e.getStatusCode() == HttpStatus.NOT_FOUND){
                throw new RuntimeException("Recurso no encontrado (404): " + e.getMessage());
            }
            throw new RuntimeException("Error en llamada al API: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error de conexión con el servicio: " + e.getMessage(), e);
        }
    }

    /**
     * Ejecuta una llamada HTTP GET
     */
    public <T> T get(String url, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClientGateway
                        .get()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    public <T> T get(String url, ParameterizedTypeReference<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClientGateway
                        .get()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        // WebClient soporta nativamente ParameterizedTypeReference aquí
                        .bodyToMono(responseType)
                        .block()
        );
    }

    /**
     * Ejecuta una llamada HTTP GET SIN autenticación (para endpoints públicos)
     */
    public <T> T getPublic(String url, Class<T> responseType) {
        System.out.println("[WebApiCallerService.getPublic] URL recibida: " + url);
        System.out.println("[WebApiCallerService.getPublic] Llamando sin autenticación...");

        try {
            return webClientGateway
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(responseType)
                    .block();
        } catch (Exception e) {
            System.err.println("[WebApiCallerService.getPublic] Error sin autenticación: " + e.getMessage());
            throw new RuntimeException("Error en llamada sin autenticación: " + e.getMessage(), e);
        }
    }

    /**
     * Ejecuta una llamada HTTP GET que retorna una lista
     */
    public <T> java.util.List<T> getList(String url, Class<T> responseType) {
        return executeWithTokenRetry(accessToken -> {
            System.out.println("[WebApiCallerService.getList] URL recibida: " + url);
            System.out.println("[WebApiCallerService.getList] Construyendo petición GET...");

            return webClientGateway
                    .get()
                    .uri(url)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToFlux(responseType)
                    .collectList()
                    .doOnSuccess(result -> System.out.println("[WebApiCallerService.getList] Respuesta exitosa, elementos: " + (result != null ? result.size() : 0)))
                    .doOnError(error -> System.err.println("[WebApiCallerService.getList] Error en petición: " + error.getMessage()))
                    .block();
        });
    }

    /**
     * Ejecuta una llamada HTTP GET que retorna una lista SIN autenticación (para endpoints públicos)
     */
    public <T> java.util.List<T> getListPublic(String url, Class<T> responseType) {
        System.out.println("[WebApiCallerService.getListPublic] URL recibida: " + url);
        System.out.println("[WebApiCallerService.getListPublic] Llamando sin autenticación...");
        try {
            return webClientGateway
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToFlux(responseType)
                    .collectList()
                    .doOnSuccess(result -> System.out.println("[WebApiCallerService.getList] Respuesta exitosa, elementos: " + (result != null ? result.size() : 0)))
                    .doOnError(error -> System.err.println("[WebApiCallerService.getList] Error en petición: " + error.getMessage()))
                    .block();
        } catch (Exception e) {
            System.err.println("[WebApiCallerService.getListPublic] Error sin autenticación: " + e.getMessage());
            throw new RuntimeException("Error en llamada sin autenticación: " + e.getMessage(), e);
        }
    }

    public <T> List<T> getListMono(String url, Class<T> responseType) {
        ParameterizedTypeReference<List<T>> typeRef = ParameterizedTypeReference.forType(
                ResolvableType.forClassWithGenerics(List.class, responseType).getType()
        );

        return executeWithTokenRetry(accessToken ->
                webClientGateway
                        .get()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .bodyToMono(typeRef)
                        .block()
        );
    }
    /**
     * Ejecuta una llamada HTTP GET con un token específico (sin usar sesión)
     */
    public <T> T getWithAuth(String url, String accessToken, Class<T> responseType) {
        try {
            return webClientGateway
                    .get()
                    .uri(url)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(responseType)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Error en llamada al API: " + e.getMessage(), e);
        }
    }

    /**
     * Ejecuta una llamada HTTP POST
     */
    public <T> T post(String url, Object body, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClientGateway
                        .post()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(body != null ? body : "")
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    public <T> T postPublic(String url, Object body, Class<T> responseType) {
        return webClientGateway
                        .post()
                        .uri(url)
                        .bodyValue(body != null ? body : "")
                        .retrieve()
                        .bodyToMono(responseType)
                        .block();
    }

    public <T> T postMultiPartReactive(String url, MultiValueMap<String, Object> parts, Class<T> responseType) {
        String token = getAccessTokenFromSession();

        // 1. CAMINO ANÓNIMO: Si no hay token, intentamos envío público directo
        if (token == null) {
            return postMultiPartPublic(url, parts, responseType);
        }

        // 2. CAMINO AUTENTICADO: Si hay token, usamos la lógica de siempre con retry
        return executeWithTokenRetry(accessToken ->
                webClientGateway
                        .post()
                        .uri(url)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .header("Authorization", "Bearer " + accessToken)
                        .body(BodyInserters.fromMultipartData(parts))
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    /**
     * NUEVO: Helper para hacer POST Multipart sin token (Público)
     */
    private <T> T postMultiPartPublic(String url, MultiValueMap<String, Object> parts, Class<T> responseType) {
        System.out.println("[WebApiCallerService] Enviando POST Multipart ANÓNIMO a: " + url);
        try {
            return webClientGateway
                    .post()
                    .uri(url)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    // SIN HEADER DE AUTHORIZATION
                    .body(BodyInserters.fromMultipartData(parts))
                    .retrieve()
                    .bodyToMono(responseType)
                    .block();
        } catch (Exception e) {
            System.err.println("[WebApiCallerService] Error en envío anónimo: " + e.getMessage());
            // Si el Gateway responde 401/403 aquí, es que la ruta no era realmente pública
            throw new RuntimeException("Error en llamada pública al API: " + e.getMessage(), e);
        }
    }

    public <T> T putMultiPart(String url, MultiValueMap<String, Object> parts, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClientGateway
                        .put()
                        .uri(url)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .header("Authorization", "Bearer " + accessToken)
                        .body(BodyInserters.fromMultipartData(parts))
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    /**
     * Ejecuta una llamada HTTP POST que retorna una lista
     */
    public <T> java.util.List<T> postList(String url, Object body, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClientGateway
                        .post()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(body != null ? body : "")
                        .retrieve()
                        .bodyToFlux(responseType)
                        .collectList()
                        .block()
        );
    }

    public <T> java.util.List<T> postListPublic(String url, Object body, Class<T> responseType) {
        return webClientGateway
                        .post()
                        .uri(url)
                        .bodyValue(body != null ? body : "")
                        .retrieve()
                        .bodyToFlux(responseType)
                        .collectList()
                        .block();
    }

    /**
     * Ejecuta una llamada HTTP PUT
     */
    public <T> T put(String url, Object body, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClientGateway
                        .put()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(body != null ? body : "")
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    /**
     * Ejecuta una llamada HTTP PATCH
     */
    public <T> T patch(String url, Object body, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClientGateway
                        .patch()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(body != null ? body : "")
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    /**
     * Ejecuta una llamada HTTP DELETE
     *
     * @return
     */
    public Void delete(String url) {
        return executeWithTokenRetry(accessToken -> {
            return webClientGateway
                    .delete()
                    .uri(url)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        });

    }

    /**
     * Refresca el access token usando el refresh token
     */
    private AuthResponseDTO refreshToken(String refreshToken) {
        try {
            RefreshTokenDTO refreshRequest = RefreshTokenDTO.builder()
                    .refreshToken(refreshToken)
                    .build();

            AuthResponseDTO response = webClientAuth
                    .post()
                    .uri("/refresh")
                    .bodyValue(refreshRequest)
                    .retrieve()
                    .bodyToMono(AuthResponseDTO.class)
                    .block();

            // Actualizar tokens en sesión
            updateTokensInSession(response.getToken(), response.getRefreshToken());
            return response;
        } catch (Exception e) {
            throw new RuntimeException("Error al refrescar token: " + e.getMessage(), e);
        }
    }

    /**
     * Obtiene el access token de la sesión
     */
    private String getAccessTokenFromSession() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        return (String) request.getSession().getAttribute("accessToken");
    }

    // NUEVO: Exponer verificación pública de token sin revelar implementación interna
    public boolean hasAccessToken() {
        try {
            return getAccessTokenFromSession() != null;
        } catch (IllegalStateException e) {
            // Si no hay contexto de request (llamada fuera del ciclo HTTP) considerar que no hay token
            return false;
        }
    }

    /**
     * Obtiene el refresh token de la sesión
     */
    private String getRefreshTokenFromSession() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        return (String) request.getSession().getAttribute("refreshToken");
    }

    /**
     * Actualiza los tokens en la sesión
     */
    private void updateTokensInSession(String accessToken, String refreshToken) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        request.getSession().setAttribute("accessToken", accessToken);
        request.getSession().setAttribute("refreshToken", refreshToken);
    }

    /**
     * Interfaz funcional para ejecutar llamadas al API con token
     */
    @FunctionalInterface
    public interface ApiCall<T> {
        T execute(String accessToken) throws Exception;
    }
}