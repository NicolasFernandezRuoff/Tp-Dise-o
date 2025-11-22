package ar.edu.utn.frba.dds.metaMapa.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;

public class AuthenticationUtils {
    public static String obtenerEmail(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        
        Object principal = authentication.getPrincipal();
        
        // Manejar tokens JWT
        if (principal instanceof Jwt jwt) {
            // Opción A: Si el email está en el claim "email"
            String email = jwt.getClaimAsString("email");

            // Opción B: A veces el email es el "subject" (depende de tu Identity Provider como Auth0/Keycloak)
            // String email = jwt.getSubject();

            if (email != null) {
                return email;
            }
        }
        
        // Manejar OidcUser (para OAuth2)
        if (principal instanceof OidcUser oidcUser) {
            return oidcUser.getEmail();
        }
        
        // Manejar String (caso simple)
        if (principal instanceof String) {
            return (String) principal;
        }
        
        // Fallback: usar getName()
        return authentication.getName();
    }
}

