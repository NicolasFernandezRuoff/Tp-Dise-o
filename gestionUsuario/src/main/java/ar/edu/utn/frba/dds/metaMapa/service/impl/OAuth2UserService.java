package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.IContribuyenteService;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class OAuth2UserService extends DefaultOAuth2UserService {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2UserService.class);
    private final IContribuyenteService contribuyenteService;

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

    /**
     * Procesa específicamente usuarios de Microsoft Graph API
     */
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

    /**
     * Procesa la información del usuario OAuth2 y crea/actualiza el registro en la base de datos
     */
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

        // Crear un mapa de atributos modificado con email como nombre principal
        Map<String, Object> modifiedAttributes = new java.util.HashMap<>(oauth2User.getAttributes());
        modifiedAttributes.put("name", email);
        
        // Retornar OAuth2User con atributos modificados
        logger.info("Autenticación OAuth2 completada para: {}", email);
        return new DefaultOAuth2User(
                authorities,
                modifiedAttributes,
                "name" // Usar "name" como atributo principal (que ahora contiene el email)
        );
    }


    /**
     * Crea un nuevo ContribuyenteDTO desde información de OAuth2
     */
    private ContribuyenteDTO crearNuevoUsuarioDesdeOAuth2(String email, String nombre, String apellido) {
        ContribuyenteDTO nuevoUsuario = new ContribuyenteDTO();
        nuevoUsuario.setEmail(email);
        nuevoUsuario.setNombre(nombre != null ? nombre : "Usuario");
        nuevoUsuario.setApellido(apellido != null ? apellido : "OAuth2");
        
        // Por defecto, los usuarios de OAuth2 son CONTRIBUYENTES sin permisos especiales
        nuevoUsuario.setRol(Rol.CONTRIBUYENTE);
        nuevoUsuario.setPermisos(List.of()); // Sin permisos especiales
        
        // No necesitamos contraseña porque se autentica vía OAuth2
        nuevoUsuario.setContraseña(null);
        
        return nuevoUsuario;
    }

    /**
     * Construye la lista de authorities (roles y permisos) para Spring Security
     */
    private List<GrantedAuthority> construirAuthorities(ContribuyenteDTO usuario) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        
        // Agregar rol
        authorities.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
        
        // Agregar permisos
        if (usuario.getPermisos() != null) {
            usuario.getPermisos().forEach(permiso -> 
                authorities.add(new SimpleGrantedAuthority(permiso.name()))
            );
        }
        
        return authorities;
    }

    /**
     * Extrae el email desde los atributos OAuth2
     * [Inference] Google usa el atributo "email" estándar de OpenID Connect
     * [Inference] Facebook también usa "email" en su Graph API
     * [Inference] Discord con scope "email" proporciona el atributo "email" estándar
     */
    private String extraerEmail(Map<String, Object> attributes) {
        String email = (String) attributes.get("email");
        
        if (email == null) {
            email = (String) attributes.get("mail");
        }
        
        if (email == null) {
            email = (String) attributes.get("userPrincipalName");
        }
        
        if (email == null) {
            email = (String) attributes.get("preferred_username");
        }
        
        if (email == null) {
            logger.error("No se encontró el email en ningún atributo. Atributos disponibles: {}", attributes.keySet());
            throw new IllegalArgumentException("No se pudo obtener el email del usuario OAuth2. Atributos disponibles: " + attributes.keySet());
        }
        
        // Normalizar el email (lowercase, trim)
        return email.toLowerCase().trim();
    }

    /**
     * Extrae el nombre desde los atributos OAuth2
     * [Inference] Intenta múltiples atributos comunes en proveedores OAuth2
     * [Inference] Facebook usa "first_name" en su Graph API
     * [Inference] Discord con scope "identify" proporciona "username" y "global_name"
     */
    private String extraerNombre(Map<String, Object> attributes) {
        // Intentar "givenName" (Microsoft Graph API)
        String nombre = (String) attributes.get("givenName");
        
        if (nombre == null) {
            // Intentar "first_name" (Facebook Graph API)
            nombre = (String) attributes.get("first_name");
        }
        
        if (nombre == null) {
            // Intentar "given_name" (OpenID Connect estándar - Google)
            nombre = (String) attributes.get("given_name");
        }
        
        if (nombre == null) {
            // Intentar "global_name" (Discord API - nombre completo del usuario)
            nombre = (String) attributes.get("global_name");
        }
        
        if (nombre == null) {
            // Intentar "username" (Discord API - nombre de usuario)
            nombre = (String) attributes.get("username");
        }
        
        if (nombre == null) {
            // Intentar "displayName" (Microsoft Graph API) y dividir
            String displayName = (String) attributes.get("displayName");
            if (displayName != null && displayName.contains(" ")) {
                nombre = displayName.split(" ")[0];
            } else {
                nombre = displayName;
            }
        }
        
        if (nombre == null) {
            // Intentar "name" y dividir
            String nombreCompleto = (String) attributes.get("name");
            if (nombreCompleto != null && nombreCompleto.contains(" ")) {
                nombre = nombreCompleto.split(" ")[0];
            } else {
                nombre = nombreCompleto;
            }
        }
        
        return nombre;
    }

    /**
     * Extrae el apellido desde los atributos OAuth2
     * [Inference] Intenta múltiples atributos comunes en proveedores OAuth2
     * [Inference] Facebook usa "last_name" en su Graph API
     * [Inference] Discord con scope "identify" puede tener "global_name" que se puede dividir
     */
    private String extraerApellido(Map<String, Object> attributes) {
        // Intentar "surname" (Microsoft Graph API)
        String apellido = (String) attributes.get("surname");
        
        if (apellido == null) {
            // Intentar "last_name" (Facebook Graph API)
            apellido = (String) attributes.get("last_name");
        }
        
        if (apellido == null) {
            // Intentar "family_name" (OpenID Connect estándar - Google)
            apellido = (String) attributes.get("family_name");
        }
        
        if (apellido == null) {
            // Intentar "displayName" (Microsoft Graph API) y dividir
            String displayName = (String) attributes.get("displayName");
            if (displayName != null && displayName.contains(" ")) {
                String[] partes = displayName.split(" ");
                if (partes.length > 1) {
                    apellido = partes[partes.length - 1];
                }
            }
        }
        
        if (apellido == null) {
            // Intentar "global_name" de Discord y dividir
            String globalName = (String) attributes.get("global_name");
            if (globalName != null && globalName.contains(" ")) {
                String[] partes = globalName.split(" ");
                if (partes.length > 1) {
                    apellido = partes[partes.length - 1];
                }
            }
        }
        
        if (apellido == null) {
            // Intentar "name" y dividir
            String nombreCompleto = (String) attributes.get("name");
            if (nombreCompleto != null && nombreCompleto.contains(" ")) {
                String[] partes = nombreCompleto.split(" ");
                if (partes.length > 1) {
                    apellido = partes[partes.length - 1];
                }
            }
        }
        
        // Si no se encuentra apellido, usar "Microsoft" como identificador
        if (apellido == null) {
            apellido = "Microsoft";
        }
        
        return apellido;
    }

}

