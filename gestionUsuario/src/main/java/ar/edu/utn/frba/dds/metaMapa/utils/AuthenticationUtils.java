package ar.edu.utn.frba.dds.metaMapa.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Map;

/**
 * Utilidades para trabajar con autenticación OAuth2
 */
public class AuthenticationUtils {

    /**
     * Obtiene el email del usuario autenticado
     * En OAuth2UserService, el atributo "name" se modifica para contener el email
     * Si eso no funciona, intenta obtener el email desde los atributos OAuth2
     */
    public static String obtenerEmail(Authentication authentication) {
        if (authentication == null) {
            return null;
        }

        // Primero intentar con getName() - debería contener el email si OAuth2UserService funcionó correctamente
        String name = authentication.getName();
        
        // Si el principal es OAuth2User, intentar obtener el email desde los atributos
        if (authentication.getPrincipal() instanceof OAuth2User) {
            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
            Map<String, Object> attributes = oauth2User.getAttributes();
            
            // Intentar obtener el email desde los atributos
            String email = (String) attributes.get("email");
            if (email != null && !email.isEmpty() && email.contains("@")) {
                return email.toLowerCase().trim();
            }
            
            // Si "name" contiene @, probablemente es el email
            if (name != null && name.contains("@")) {
                return name.toLowerCase().trim();
            }
            
            // Si "name" es un nombre completo con espacios, buscar email en atributos
            if (name != null && name.contains(" ")) {
                // Intentar otros atributos comunes
                email = (String) attributes.get("mail");
                if (email != null && !email.isEmpty() && email.contains("@")) {
                    return email.toLowerCase().trim();
                }
                
                email = (String) attributes.get("userPrincipalName");
                if (email != null && !email.isEmpty() && email.contains("@")) {
                    return email.toLowerCase().trim();
                }
                
                email = (String) attributes.get("preferred_username");
                if (email != null && !email.isEmpty() && email.contains("@")) {
                    return email.toLowerCase().trim();
                }
            }
        }
        
        // Si getName() contiene @, usarlo directamente
        if (name != null && name.contains("@")) {
            return name.toLowerCase().trim();
        }
        
        // Si no se encontró email válido, retornar null
        return null;
    }
}

