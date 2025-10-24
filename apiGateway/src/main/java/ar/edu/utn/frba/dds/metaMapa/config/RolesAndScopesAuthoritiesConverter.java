package ar.edu.utn.frba.dds.metaMapa.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.util.ArrayList;
import java.util.Collection;

public class RolesAndScopesAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
    private final JwtGrantedAuthoritiesConverter scopeConverter = new JwtGrantedAuthoritiesConverter();
    
    @Override
    public Collection<GrantedAuthority> convert(Jwt token) {
        String ROL_PREFIX = "SCOPE_";
        String ROL_NAME_PREFIX = "role";

        // Devuelve everything lo que tiene adentro el token
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        Object rolesClaim = token.getClaim(ROL_NAME_PREFIX);

        if(rolesClaim instanceof String) {
            String rol = ((String) rolesClaim).trim();
            if(!rol.isEmpty())
                authorities.add(new SimpleGrantedAuthority(ROL_PREFIX + rol));
        }
        return authorities;
    }
}
