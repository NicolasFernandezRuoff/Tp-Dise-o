package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.dtosCaller.AuthResponseDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IUsuarioService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@Service
public class UsuarioService implements IUsuarioService {
    private final WebApiCallerService webApiCallerService;
    private final WebClient webClient;
    private final String authUrl;
    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);


    public UsuarioService(WebApiCallerService webApiCallerService,
                          @Value("${auth.service.url}") String authUrl) {
        this.webApiCallerService = webApiCallerService;
        this.webClient = WebClient.builder().build();
        this.authUrl = authUrl;
    }

    @Override
    public UserRegisterDTO registrarUsuario(UserRegisterDTO user) {
        String registerUrl = "/register";
        System.out.println(user.getEmail());
        try {
            return this.webClient.post()
                    .uri(authUrl + registerUrl)
                    .bodyValue(user)
                    .retrieve()
                    .bodyToMono(UserRegisterDTO.class)
                    .block();
        } catch (WebClientResponseException e) {
            log.error("Error al registrar usuario: {}", e.getResponseBodyAsString());
            String message;
            try {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode json = mapper.readTree(e.getResponseBodyAsString());
                message = json.get("message").asText();

            } catch (Exception parseException) {
                throw new RuntimeException(e.getResponseBodyAsString());
            }
            throw new RuntimeException(message);
        } catch (Exception e) {
            log.error("Error de conexión al registrar: {}", e.getMessage());
            throw new RuntimeException("Error de conexión con el servicio de autenticación.");
        }
    }

    @Override
    public AuthResponseDTO loginUsuario(String email, String password) {
        try {
            return webClient
                    .post()
                    .uri(authUrl + "/login")
                    .bodyValue(Map.of(
                            "email", email,
                            "password", password
                    ))
                    .retrieve()
                    .bodyToMono(AuthResponseDTO.class)
                    .block();
        } catch (WebClientResponseException e) {
            log.error(e.getMessage());
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                // Login fallido - credenciales incorrectas
                return null;
            }
            // Otros errores HTTP
            throw new RuntimeException("Error en el servicio de autenticación: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error de conexión con el servicio de autenticación: " + e.getMessage(), e);
        }
    }

    @Override
    public AuthResponseDTO generarTokenParaSSO(String email) {
        try {
            return webClient
                    .post()
                    .uri(authUrl + "/sso/login")
                    .bodyValue(Map.of("email", email))
                    .retrieve()
                    .bodyToMono(AuthResponseDTO.class)
                    .block();
        } catch (WebClientResponseException e) {
            log.error("Error al generar token SSO: {}", e.getMessage());
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new RuntimeException("Usuario no encontrado para SSO: " + email);
            }
            throw new RuntimeException("Error en el servicio de autenticación SSO: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error de conexión con el servicio de autenticación SSO: " + e.getMessage(), e);
        }
    }

    @Override
    public Rol getRolBy(String accessToken) {
        try {
            return webApiCallerService.getWithAuth(
                    authUrl + "/user/rol",
                    accessToken,
                    Rol.class
            );
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException("Error al obtener roles y permisos: " + e.getMessage(), e);
        }
    }

    @Override
    public Long obtetenerIdUsuario(String email) {
        try {
            UserRegisterDTO user = webApiCallerService.getWithAuth(
                    authUrl + "/users/email",
                    email,
                    UserRegisterDTO.class
            );
                return user.getId();
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar usuarios: " + e.getMessage(), e);
        }
    }
}
