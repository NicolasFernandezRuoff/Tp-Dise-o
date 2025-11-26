package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.GraphQlRequestBody;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class GraphQlClientService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    // Inyectamos WebApiCallerService para reutilizar la lógica de tokens/refresh
    private final WebApiCallerService tokenManager;

    public GraphQlClientService(@Value("${gateway.service.url}") String urlGateway,
                                WebApiCallerService tokenManager) {
        this.tokenManager = tokenManager;
        this.webClient = WebClient.builder()
                .baseUrl(urlGateway)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * Ejecuta una Query/Mutation AUTENTICADA (con retry de token automático)
     */
    public <T> T executeQuery(String queryBody, Map<String, Object> variables, String dataFieldName, ParameterizedTypeReference<T> responseType) {
        // Reutilizamos executeWithTokenRetry del otro servicio
        return tokenManager.executeWithTokenRetry(accessToken ->
                performGraphQlRequest(queryBody, variables, dataFieldName, responseType, accessToken)
        );
    }

    /**
     * Ejecuta una Query PÚBLICA (sin token)
     */
    public <T> T executePublicQuery(String queryBody, Map<String, Object> variables, String dataFieldName, ParameterizedTypeReference<T> responseType) {
        try {
            return performGraphQlRequest(queryBody, variables, dataFieldName, responseType, null);
        } catch (Exception e) {
            throw new RuntimeException("Error en consulta GraphQL pública: " + e.getMessage(), e);
        }
    }

    // Lógica común de la petición HTTP
    private <T> T performGraphQlRequest(String queryBody, Map<String, Object> variables, String dataFieldName, ParameterizedTypeReference<T> responseType, String token) {

        GraphQlRequestBody request = new GraphQlRequestBody(queryBody, variables);
        String uri = "/api/agregacion/graphql";

        var requestSpec = webClient.post().uri(uri);

        // Solo agregamos el header si hay token (para soportar llamadas públicas y privadas)
        if (token != null && !token.isEmpty()) {
            requestSpec.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }

        JsonNode response = requestSpec
                .bodyValue(request)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        // Manejo de errores específico de GraphQL
        if (response != null && response.has("errors")) {
            throw new RuntimeException("GraphQL Error: " + response.get("errors").toString());
        }

        if (response == null || !response.has("data")) {
            throw new RuntimeException("Respuesta GraphQL vacía o inválida");
        }

        JsonNode dataNode = response.get("data").get(dataFieldName);

        if (dataNode == null || dataNode.isNull()) {
            return null;
        }

        try {
            return objectMapper.treeToValue(dataNode, objectMapper.constructType(responseType.getType()));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error al parsear JSON GraphQL", e);
        }
    }
}