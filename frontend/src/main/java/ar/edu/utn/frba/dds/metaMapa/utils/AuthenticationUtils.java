package ar.edu.utn.frba.dds.metaMapa.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

public class AuthenticationUtils {
    public static String obtenerEmail(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        
        Object principal = authentication.getPrincipal();
        
        if (principal instanceof OidcUser oidcUser) {
            return oidcUser.getEmail();
        }
        
        if (principal instanceof String) {
            return (String) principal;
        }
        
        return authentication.getName();
    }
}

