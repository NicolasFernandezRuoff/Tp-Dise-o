package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserLoginDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.dtosCaller.AuthResponseDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IUsuarioService;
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
    private final String gatewayUrl;
    private final String authUrl;
    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);


    public UsuarioService(WebApiCallerService webApiCallerService,
                          @Value("${auth.service.url}") String authUrl,
                          @Value("${gateway.service.url}") String gatewayUrl) {
        this.webApiCallerService = webApiCallerService;
        this.webClient = WebClient.builder().build();
        this.gatewayUrl = gatewayUrl;
        this.authUrl = authUrl;
    }

    @Override
    public UserRegisterDTO registrarUsuario(UserRegisterDTO user) {
        String registerUrl = this.authUrl + "/register";
        return this.webApiCallerService.post(registerUrl, user, UserRegisterDTO.class);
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
    public Rol getRolBy(String accessToken) {
        try {
            return webApiCallerService.getWithAuth(
                    authUrl + "/user/roles-permisos",
                    accessToken,
                    Rol.class
            );
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException("Error al obtener roles y permisos: " + e.getMessage(), e);
        }
    }
}
