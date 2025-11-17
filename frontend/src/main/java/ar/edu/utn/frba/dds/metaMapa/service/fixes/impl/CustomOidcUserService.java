package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.dtosCaller.AuthResponseDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IUsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {

    private static final Logger logger = LoggerFactory.getLogger(CustomOidcUserService.class);
    private final IUsuarioService usuarioService;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        String provider = userRequest.getClientRegistration().getRegistrationId();
        logger.info("Iniciando autenticación OIDC con proveedor: {}", provider);
        
        OidcUser oidcUser;
        try {
            oidcUser = super.loadUser(userRequest);
            logger.info("Usuario OIDC obtenido exitosamente de {}", provider);
        } catch (Exception e) {
            logger.error("Error al obtener usuario OIDC de {}: {}", provider, e.getMessage());
            throw new OAuth2AuthenticationException("Error al obtener usuario OIDC de " + provider + ": " + e.getMessage());
        }

        try {
            return procesarUsuarioOidc(oidcUser, provider);
        } catch (Exception e) {
            logger.error("Error procesando usuario OIDC de {}: {}", provider, e.getMessage());
            throw new OAuth2AuthenticationException("Error al procesar usuario OIDC de " + provider + ": " + e.getMessage());
        }
    }

    private OidcUser procesarUsuarioOidc(OidcUser oidcUser, String provider) {
        Map<String, Object> attributes = oidcUser.getAttributes();
        
        // Extraer información del usuario desde los atributos OIDC
        String email = extraerEmail(attributes);
        String nombre = extraerNombre(attributes);
        String apellido = extraerApellido(attributes);

        logger.info("Procesando usuario OIDC de {}: {}", provider, email);

        // Buscar en auth-sso (donde está la DB de usuarios)
        UserRegisterDTO usuarioAuthSSO = null;
        try {
            usuarioAuthSSO = usuarioService.obtenerUsuarioPorEmail(email);
            if (usuarioAuthSSO != null) {
                logger.info("Usuario encontrado en auth-sso (OIDC): ID={}, Email={}", usuarioAuthSSO.getId(), usuarioAuthSSO.getEmail());
            }
        } catch (Exception e) {
            logger.warn("Error al buscar usuario en auth-sso: {}", e.getMessage());
        }

        // Si no existe en auth-sso, crearlo allí primero
        if (usuarioAuthSSO == null) {
            logger.info("Usuario no existe en auth-sso, creándolo desde {} (OIDC): {}", provider, email);
            try {
                UserRegisterDTO nuevoUsuario = crearUsuarioEnAuthSSO(email, nombre, apellido);
                usuarioAuthSSO = nuevoUsuario;
                logger.info("Usuario creado exitosamente en auth-sso (OIDC): ID={}, Email={}", usuarioAuthSSO.getId(), usuarioAuthSSO.getEmail());
            } catch (Exception e) {
                logger.error("Error al crear usuario en auth-sso desde {} (OIDC): {}", provider, e.getMessage());
                throw new RuntimeException("Error al crear usuario en auth-sso desde " + provider + " (OIDC): " + e.getMessage(), e);
            }
        }

        // Construir authorities para Spring Security basado en el usuario de auth-sso
        List<GrantedAuthority> authorities = construirAuthoritiesDesdeAuthSSO(usuarioAuthSSO);

        // Generar token JWT para la sesión (igual que en login tradicional)
        try {
            logger.info("Generando token JWT para usuario SSO: {}", email);
            AuthResponseDTO authResponse = usuarioService.generarTokenParaSSO(email);
            
            if (authResponse != null && authResponse.getToken() != null) {
                // Guardar tokens en la sesión
                ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
                HttpServletRequest request = requestAttributes.getRequest();
                request.getSession().setAttribute("accessToken", authResponse.getToken());
                request.getSession().setAttribute("refreshToken", authResponse.getRefreshToken());
                request.getSession().setAttribute("email", email);
                
                // Obtener y guardar rol
                Rol rol = usuarioService.getRolBy(authResponse.getToken());
                request.getSession().setAttribute("rol", rol.name());
                
                logger.info("Token JWT generado y guardado en sesión para usuario SSO: {}", email);
            } else {
                logger.warn("No se pudo generar token JWT para usuario SSO: {}", email);
            }
        } catch (Exception e) {
            logger.error("Error al generar token JWT para usuario SSO {}: {}", email, e.getMessage(), e);
            // No lanzamos excepción para no bloquear la autenticación SSO
        }

        // Crear un mapa de atributos modificado con email como nombre principal
        Map<String, Object> modifiedAttributes = new java.util.HashMap<>(oidcUser.getAttributes());
        modifiedAttributes.put("name", email);
        
        // Retornar OidcUser con atributos modificados
        logger.info("Autenticación OIDC completada para: {}", email);
        return new DefaultOidcUser(
                authorities,
                oidcUser.getIdToken(),
                oidcUser.getUserInfo(),
                "name"
        );
    }

    private UserRegisterDTO crearUsuarioEnAuthSSO(String email, String nombre, String apellido) {
        logger.info("Creando usuario SSO en auth-sso: Email={}, Nombre={}, Apellido={}", email, nombre, apellido);
        
        // Usar el método específico para registro SSO que no requiere password
        return usuarioService.registrarUsuarioSSO(email, nombre, apellido);
    }

    private List<GrantedAuthority> construirAuthoritiesDesdeAuthSSO(UserRegisterDTO usuario) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        // Por defecto todos los usuarios creados desde SSO tienen rol CONTRIBUYENTE
        // (según RegisterService en auth-sso)
        authorities.add(new SimpleGrantedAuthority("ROLE_CONTRIBUYENTE"));
        return authorities;
    }

    private String extraerEmail(Map<String, Object> attributes) {
        String email = (String) attributes.get("email");
        if (email == null) email = (String) attributes.get("mail");
        if (email == null) email = (String) attributes.get("userPrincipalName");
        if (email == null) email = (String) attributes.get("preferred_username");
        
        if (email == null) {
            logger.error("No se encontró el email en ningún atributo. Atributos disponibles: {}", attributes.keySet());
            throw new IllegalArgumentException("No se pudo obtener el email del usuario OIDC. Atributos disponibles: " + attributes.keySet());
        }
        return email.toLowerCase().trim();
    }

    private String extraerNombre(Map<String, Object> attributes) {
        String nombre = (String) attributes.get("givenName");
        if (nombre == null) nombre = (String) attributes.get("first_name");
        if (nombre == null) nombre = (String) attributes.get("given_name");
        if (nombre == null) {
            String displayName = (String) attributes.get("displayName");
            if (displayName != null && displayName.contains(" ")) {
                nombre = displayName.split(" ")[0];
            } else {
                nombre = displayName;
            }
        }
        if (nombre == null) {
            String nombreCompleto = (String) attributes.get("name");
            if (nombreCompleto != null && nombreCompleto.contains(" ")) {
                nombre = nombreCompleto.split(" ")[0];
            } else {
                nombre = nombreCompleto;
            }
        }
        return nombre;
    }

    private String extraerApellido(Map<String, Object> attributes) {
        String apellido = (String) attributes.get("surname");
        if (apellido == null) apellido = (String) attributes.get("last_name");
        if (apellido == null) apellido = (String) attributes.get("family_name");
        if (apellido == null) {
            String displayName = (String) attributes.get("displayName");
            if (displayName != null && displayName.contains(" ")) {
                String[] partes = displayName.split(" ");
                if (partes.length > 1) {
                    apellido = partes[partes.length - 1];
                }
            }
        }
        if (apellido == null) {
            String nombreCompleto = (String) attributes.get("name");
            if (nombreCompleto != null && nombreCompleto.contains(" ")) {
                String[] partes = nombreCompleto.split(" ");
                if (partes.length > 1) {
                    apellido = partes[partes.length - 1];
                }
            }
        }
        if (apellido == null) {
            apellido = "OAuth2";
        }
        return apellido;
    }
}
