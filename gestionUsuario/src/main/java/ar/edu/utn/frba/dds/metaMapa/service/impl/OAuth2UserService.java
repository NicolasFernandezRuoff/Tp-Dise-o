package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Permisos;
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

/**
 * Servicio que maneja la autenticación y creación automática de usuarios mediante OAuth2/SSO (Casdoor).
 * 
 * Cuando un usuario se autentica por primera vez con un proveedor OAuth2 (Google, GitHub, etc.),
 * este servicio:
 * 1. Obtiene la información del usuario desde el proveedor OAuth2
 * 2. Busca si el usuario ya existe en nuestra base de datos
 * 3. Si no existe, lo crea automáticamente como CONTRIBUYENTE
 * 4. Retorna el usuario autenticado con sus permisos
 */
@Service
@RequiredArgsConstructor
public class OAuth2UserService extends DefaultOAuth2UserService {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2UserService.class);
    private final IContribuyenteService contribuyenteService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // Obtener información del usuario desde el proveedor OAuth2 (Casdoor)
        OAuth2User oauth2User = super.loadUser(userRequest);
        
        logger.info("Usuario OAuth2 recibido: {}", oauth2User.getAttributes());

        try {
            // Procesar y crear/actualizar usuario en nuestra base de datos
            return procesarUsuarioOAuth2(oauth2User);
        } catch (Exception e) {
            logger.error("Error procesando usuario OAuth2: {}", e.getMessage(), e);
            throw new OAuth2AuthenticationException("Error al procesar usuario OAuth2: " + e.getMessage());
        }
    }

    /**
     * Procesa la información del usuario OAuth2 y crea/actualiza el registro en la base de datos
     */
    private OAuth2User procesarUsuarioOAuth2(OAuth2User oauth2User) {
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        // Extraer información del usuario desde los atributos OAuth2
        String email = extraerEmail(attributes);
        String nombre = extraerNombre(attributes);
        String apellido = extraerApellido(attributes);

        logger.info("=== PROCESANDO USUARIO OAUTH2 ===");
        logger.info("Email: {}", email);
        logger.info("Nombre: {}", nombre);
        logger.info("Apellido: {}", apellido);
        logger.info("Todos los atributos OAuth2: {}", attributes);

        // Verificar si el usuario ya existe
        ContribuyenteDTO usuarioExistente = null;
        try {
            logger.info("Buscando usuario con email: {}", email);
            usuarioExistente = contribuyenteService.obtenerContribuyentePorEmail(email).block();
            
            if (usuarioExistente != null) {
                logger.info("Usuario encontrado: ID={}, Email={}", usuarioExistente.getIdContribuyente(), usuarioExistente.getEmail());
            } else {
                logger.info("Usuario no encontrado (retornó null)");
            }
        } catch (Exception e) {
            logger.warn("Error al buscar usuario (se creará uno nuevo): {}", e.getMessage());
            logger.debug("Detalles del error:", e);
        }

        ContribuyenteDTO usuario;
        
        if (usuarioExistente == null) {
            // Crear nuevo usuario automáticamente
            logger.info("=== CREANDO NUEVO USUARIO ===");
            usuario = crearNuevoUsuarioDesdeOAuth2(email, nombre, apellido);
            logger.info("DTO a crear: {}", usuario);
            
            try {
                ContribuyenteDTO usuarioCreado = contribuyenteService.crearUsuario(usuario).block();
                
                if (usuarioCreado == null) {
                    logger.error("La creación del usuario retornó null");
                    throw new RuntimeException("Error: La creación del usuario retornó null");
                }
                
                logger.info("=== USUARIO CREADO EXITOSAMENTE ===");
                logger.info("ID: {}", usuarioCreado.getIdContribuyente());
                logger.info("Email: {}", usuarioCreado.getEmail());
                logger.info("Rol: {}", usuarioCreado.getRol());
                
                usuario = usuarioCreado;
            } catch (Exception e) {
                logger.error("=== ERROR AL CREAR USUARIO ===");
                logger.error("Mensaje: {}", e.getMessage());
                logger.error("Tipo de excepción: {}", e.getClass().getName());
                logger.error("Detalles completos:", e);
                throw new RuntimeException("Error al crear usuario en la base de datos: " + e.getMessage(), e);
            }
        } else {
            logger.info("=== USANDO USUARIO EXISTENTE ===");
            logger.info("ID: {}", usuarioExistente.getIdContribuyente());
            usuario = usuarioExistente;
        }

        // Construir authorities para Spring Security
        List<GrantedAuthority> authorities = construirAuthorities(usuario);
        logger.info("Authorities asignados: {}", authorities);

        // Retornar OAuth2User con los authorities correctos
        logger.info("=== AUTENTICACIÓN OAUTH2 COMPLETADA ===");
        return new DefaultOAuth2User(
                authorities,
                oauth2User.getAttributes(),
                "email" // Atributo que se usa como nombre de usuario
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
     * [Inference] Casdoor usa el atributo "email" estándar de OpenID Connect
     */
    private String extraerEmail(Map<String, Object> attributes) {
        logger.info("=== EXTRAYENDO EMAIL DE CASDOOR ===");
        logger.info("Todos los atributos disponibles: {}", attributes.keySet());
        
        String email = (String) attributes.get("email");
        logger.info("Atributo 'email': {}", email);
        
        if (email == null) {
            // Fallback: algunos proveedores pueden usar "mail"
            email = (String) attributes.get("mail");
            logger.info("Atributo 'mail' (fallback): {}", email);
        }
        
        if (email == null) {
            // Fallback adicional: buscar en "preferred_username"
            email = (String) attributes.get("preferred_username");
            logger.info("Atributo 'preferred_username' (fallback 2): {}", email);
        }
        
        if (email == null) {
            logger.error("No se encontró el email en ningún atributo");
            logger.error("Atributos completos: {}", attributes);
            throw new IllegalArgumentException("No se pudo obtener el email del usuario OAuth2. Atributos disponibles: " + attributes.keySet());
        }
        
        // Normalizar el email (lowercase, trim)
        email = email.toLowerCase().trim();
        logger.info("Email extraído y normalizado: '{}'", email);
        return email;
    }

    /**
     * Extrae el nombre desde los atributos OAuth2
     * [Inference] Intenta múltiples atributos comunes en proveedores OAuth2
     */
    private String extraerNombre(Map<String, Object> attributes) {
        // Intentar "given_name" (OpenID Connect estándar)
        String nombre = (String) attributes.get("given_name");
        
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
     */
    private String extraerApellido(Map<String, Object> attributes) {
        // Intentar "family_name" (OpenID Connect estándar)
        String apellido = (String) attributes.get("family_name");
        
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
        
        return apellido;
    }
}

