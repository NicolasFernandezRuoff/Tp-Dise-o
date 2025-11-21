package ar.edu.utn.frba.dds.metaMapa.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET,
                                "/api/estadisticas/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/estadisticas/**"
                        ).permitAll()
                        // Zero Trust --> Como MINIMO deben estar autenticadas
                        .anyRequest().authenticated()
                )
                // Activa el "lector de tokens" para Spring MVC
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwtSpec ->
                        jwtSpec.jwtAuthenticationConverter(jwtAuthenticationConverter())
                ));

        return http.build();
    }

    /**
     * Este es el "decodificador" (igual que en el Gateway pero para Spring MVC).
     * Lee la clave desde el .properties y la decodifica.
     */
    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt-key}") String secretKey) {
        byte[] keyBytes = Base64.getDecoder().decode(secretKey);
        return NimbusJwtDecoder.withSecretKey(
                new SecretKeySpec(keyBytes, "HmacSHA256")
        ).build();
    }

    /**
     * Este es el "traductor de roles" (igual que en el Gateway pero para Spring MVC).
     * Lee el claim "rol" y crea las "llaves" (ROLE_).
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        var jwtConverter = new JwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String ROL_PREFIX = "ROLE_";
            String claimValue = jwt.getClaim("rol");
            if (claimValue == null) return List.of();
            return List.of(new SimpleGrantedAuthority(ROL_PREFIX + claimValue.toUpperCase()));
        });
        return jwtConverter;
    }
}
