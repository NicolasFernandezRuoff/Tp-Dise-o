package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.dtosCaller.AuthResponseDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.WebApiCallerService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IUsuarioService;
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
        // Configurar WebClient con baseUrl para evitar problemas de "Host is not specified"
        this.webClient = WebClient.builder()
                .baseUrl(authUrl)
                .build();
        this.authUrl = authUrl;
        log.info("UsuarioService inicializado con auth URL: {}", authUrl);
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
            return webApiCallerService.get(
                    authUrl + "/user/rol",
                    Rol.class
            );
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException("Error al obtener roles y permisos: " + e.getMessage(), e);
        }
    }

    @Override
    public Long obtenerIdUsuario(String email) {
        System.out.println("El email es: " + email);
        String  url = authUrl + "/users/email?email=" + email;
        try {
            UserRegisterDTO user = webApiCallerService.get(
                    url,
                    UserRegisterDTO.class
            );
                return user.getId();
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar usuarios: " + e.getMessage(), e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public UserRegisterDTO registrarUsuarioSSO(String email, String nombre, String apellido) {
        try {
            Map<String, Object> response = webClient
                    .post()
                    .uri(authUrl + "/sso/register")
                    .bodyValue(Map.of(
                            "email", email,
                            "nombre", nombre != null ? nombre : "Usuario",
                            "apellido", apellido != null ? apellido : "SSO"
                    ))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            if (response == null) {
                throw new RuntimeException("Respuesta null al registrar usuario SSO");
            }
            
            // Mapear a UserRegisterDTO
            UserRegisterDTO dto = new UserRegisterDTO();
            dto.setEmail((String) response.get("email"));
            dto.setNombre((String) response.get("nombre"));
            dto.setApellido((String) response.get("apellido"));
            dto.setPassword(null); // Usuarios SSO no tienen password
            if (response.get("id") != null) {
                dto.setId(Long.valueOf(response.get("id").toString()));
            }
            // Mapear el rol desde auth-sso
            if (response.get("rol") != null) {
                dto.setRol(response.get("rol").toString());
            }
            
            return dto;
        } catch (WebClientResponseException e) {
            log.error("Error al registrar usuario SSO: {}", e.getResponseBodyAsString());
            if (e.getStatusCode() == HttpStatus.CONFLICT) {
                throw new RuntimeException("El usuario con el email " + email + " ya existe");
            }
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
            log.error("Error de conexión al registrar usuario SSO: {}", e.getMessage());
            throw new RuntimeException("Error de conexión con el servicio de autenticación.", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public UserRegisterDTO obtenerUsuarioPorEmail(String email) {
        try {
            log.info("Obteniendo usuario por email desde auth-sso: {}", email);
            log.info("Auth URL base configurada: {}", authUrl);
            
            // Usar uriBuilder con la baseUrl ya configurada en el WebClient
            Map<String, Object> response = webClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/users/email")
                            .queryParam("email", email)
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            if (response == null) {
                return null;
            }
            
            // Mapear a UserRegisterDTO
            UserRegisterDTO dto = new UserRegisterDTO();
            dto.setEmail((String) response.get("email"));
            dto.setNombre((String) response.get("nombre"));
            dto.setApellido((String) response.get("apellido"));
            dto.setPassword((String) response.get("password"));
            if (response.get("id") != null) {
                dto.setId(Long.valueOf(response.get("id").toString()));
            }
            // Mapear el rol desde auth-sso
            if (response.get("rol") != null) {
                dto.setRol(response.get("rol").toString());
            }
            
            return dto;
        } catch (WebClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.debug("Usuario no encontrado con email: {}", email);
                return null;
            }
            log.error("Error al buscar usuario por email: {}", e.getMessage());
            throw new RuntimeException("Error al buscar usuario por email: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error de conexión al buscar usuario: {}", e.getMessage());
            throw new RuntimeException("Error de conexión con el servicio de autenticación.", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public UserRegisterDTO obtenerUsuarioPorId(Long id) {
        try {
            log.info("Obteniendo usuario por ID desde auth-sso: {}", id);

            Map<String, Object> response = webClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/users/{id}")
                            .build(id))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null) {
                return null;
            }

            UserRegisterDTO dto = new UserRegisterDTO();
            if (response.get("id") != null) {
                dto.setId(Long.valueOf(response.get("id").toString()));
            }
            dto.setEmail((String) response.get("email"));
            dto.setNombre((String) response.get("nombre"));
            dto.setApellido((String) response.get("apellido"));
            dto.setPassword((String) response.get("password"));

            if (response.get("rol") != null) {
                dto.setRol(response.get("rol").toString());
            }

            return dto;

        } catch (WebClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.debug("Usuario no encontrado con ID: {}", id);
                return null;
            }
            log.error("Error al buscar usuario por ID: {}", e.getMessage());
            throw new RuntimeException("Error al buscar usuario por ID: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error de conexión al buscar usuario por ID: {}", e.getMessage());
            throw new RuntimeException("Error de conexión con el servicio de autenticación.", e);
        }
    }

}
