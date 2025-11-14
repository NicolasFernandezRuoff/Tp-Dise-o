package ar.edu.utn.frba.dds.metaMapa.service.fixes.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.dtosCaller.AuthResponseDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IContribuyenteService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IUsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class OAuth2UserService extends DefaultOAuth2UserService {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2UserService.class);
    private final IContribuyenteService contribuyenteService;
    private final IUsuarioService usuarioService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        String provider = userRequest.getClientRegistration().getRegistrationId();
        logger.info("Iniciando autenticación OAuth2 con proveedor: {}", provider);
        
        // Si es Microsoft, usar lógica específica
        if ("microsoft".equalsIgnoreCase(provider)) {
            return procesarUsuarioMicrosoft(userRequest);
        }
        
        OAuth2User oauth2User;
        try {
            oauth2User = super.loadUser(userRequest);
            logger.info("Usuario OAuth2 obtenido exitosamente de {}", provider);
        } catch (Exception e) {
            logger.error("Error al obtener usuario de {}: {}", provider, e.getMessage());
            throw new OAuth2AuthenticationException("Error al obtener usuario de " + provider + ": " + e.getMessage());
        }

        try {
            return procesarUsuarioOAuth2(oauth2User, provider);
        } catch (Exception e) {
            logger.error("Error procesando usuario OAuth2 de {}: {}", provider, e.getMessage());
            throw new OAuth2AuthenticationException("Error al procesar usuario OAuth2 de " + provider + ": " + e.getMessage());
        }
    }

    private OAuth2User procesarUsuarioMicrosoft(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        String provider = userRequest.getClientRegistration().getRegistrationId();
        logger.info("Procesando usuario Microsoft");
        
        OAuth2User oauth2User;
        try {
            oauth2User = super.loadUser(userRequest);
            logger.info("Usuario Microsoft obtenido exitosamente");
        } catch (Exception e) {
            logger.error("Error al obtener usuario de Microsoft: {}", e.getMessage());
            throw new OAuth2AuthenticationException("Error al obtener usuario de Microsoft: " + e.getMessage());
        }

        try {
            return procesarUsuarioOAuth2(oauth2User, provider);
        } catch (Exception e) {
            logger.error("Error procesando usuario Microsoft: {}", e.getMessage());
            throw new OAuth2AuthenticationException("Error al procesar usuario Microsoft: " + e.getMessage());
        }
    }

    private OAuth2User procesarUsuarioOAuth2(OAuth2User oauth2User, String provider) {
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        // Extraer información del usuario desde los atributos OAuth2
        String email = extraerEmail(attributes);
        String nombre = extraerNombre(attributes);
        String apellido = extraerApellido(attributes);

        logger.info("Procesando usuario OAuth2 de {}: {}", provider, email);

        // Verificar si el usuario ya existe
        ContribuyenteDTO usuarioExistente = null;
        try {
            usuarioExistente = contribuyenteService.obtenerContribuyentePorEmail(email).block();
        } catch (Exception e) {
            logger.warn("Error al buscar usuario (se creará uno nuevo): {}", e.getMessage());
        }

        ContribuyenteDTO usuario;
        
        if (usuarioExistente == null) {
            // Crear nuevo usuario automáticamente
            logger.info("Creando nuevo usuario desde {}: {}", provider, email);
            usuario = crearNuevoUsuarioDesdeOAuth2(email, nombre, apellido);
            
            try {
                ContribuyenteDTO usuarioCreado = contribuyenteService.crearUsuario(usuario).block();
                
                if (usuarioCreado == null) {
                    throw new RuntimeException("Error: La creación del usuario retornó null");
                }
                
                logger.info("Usuario creado exitosamente: ID={}, Email={}", usuarioCreado.getIdContribuyente(), usuarioCreado.getEmail());
                usuario = usuarioCreado;
            } catch (ar.edu.utn.frba.dds.metaMapa.exception.UsuarioYaExisteException e) {
                // Si el usuario ya existe, intentar obtenerlo nuevamente
                logger.warn("El usuario ya existía al intentar crearlo desde {}, obteniéndolo: {}", provider, e.getMessage());
                usuarioExistente = contribuyenteService.obtenerContribuyentePorEmail(email).block();
                if (usuarioExistente != null) {
                    logger.info("Usuario existente recuperado: ID={}, Email={}", usuarioExistente.getIdContribuyente(), usuarioExistente.getEmail());
                    usuario = usuarioExistente;
                } else {
                    logger.error("No se pudo recuperar el usuario existente después del error");
                    throw new RuntimeException("El usuario ya existe pero no se pudo recuperar: " + e.getMessage(), e);
                }
            } catch (Exception e) {
                logger.error("Error al crear usuario desde {}: {}", provider, e.getMessage());
                throw new RuntimeException("Error al crear usuario en la base de datos desde " + provider + ": " + e.getMessage(), e);
            }
        } else {
            logger.info("Usuario existente encontrado: ID={}", usuarioExistente.getIdContribuyente());
            usuario = usuarioExistente;
        }

        // Construir authorities para Spring Security
        List<GrantedAuthority> authorities = construirAuthorities(usuario);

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
        Map<String, Object> modifiedAttributes = new java.util.HashMap<>(oauth2User.getAttributes());
        modifiedAttributes.put("name", email);
        
        // Retornar OAuth2User con atributos modificados
        logger.info("Autenticación OAuth2 completada para: {}", email);
        return new DefaultOAuth2User(
                authorities,
                modifiedAttributes,
                "name"
        );
    }

    private ContribuyenteDTO crearNuevoUsuarioDesdeOAuth2(String email, String nombre, String apellido) {
        ContribuyenteDTO nuevoUsuario = new ContribuyenteDTO();
        nuevoUsuario.setEmail(email);
        nuevoUsuario.setNombre(nombre != null ? nombre : "Usuario");
        nuevoUsuario.setApellido(apellido != null ? apellido : "OAuth2");
        nuevoUsuario.setRol(Rol.CONTRIBUYENTE);
        nuevoUsuario.setPermisos(List.of());
        nuevoUsuario.setContraseña(null);
        return nuevoUsuario;
    }

    private List<GrantedAuthority> construirAuthorities(ContribuyenteDTO usuario) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
        if (usuario.getPermisos() != null) {
            usuario.getPermisos().forEach(permiso -> 
                authorities.add(new SimpleGrantedAuthority(permiso.name()))
            );
        }
        return authorities;
    }

    private String extraerEmail(Map<String, Object> attributes) {
        String email = (String) attributes.get("email");
        if (email == null) email = (String) attributes.get("mail");
        if (email == null) email = (String) attributes.get("userPrincipalName");
        if (email == null) email = (String) attributes.get("preferred_username");
        
        if (email == null) {
            logger.error("No se encontró el email en ningún atributo. Atributos disponibles: {}", attributes.keySet());
            throw new IllegalArgumentException("No se pudo obtener el email del usuario OAuth2. Atributos disponibles: " + attributes.keySet());
        }
        return email.toLowerCase().trim();
    }

    private String extraerNombre(Map<String, Object> attributes) {
        String nombre = (String) attributes.get("givenName");
        if (nombre == null) nombre = (String) attributes.get("first_name");
        if (nombre == null) nombre = (String) attributes.get("given_name");
        if (nombre == null) nombre = (String) attributes.get("global_name");
        if (nombre == null) nombre = (String) attributes.get("username");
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
            String globalName = (String) attributes.get("global_name");
            if (globalName != null && globalName.contains(" ")) {
                String[] partes = globalName.split(" ");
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

