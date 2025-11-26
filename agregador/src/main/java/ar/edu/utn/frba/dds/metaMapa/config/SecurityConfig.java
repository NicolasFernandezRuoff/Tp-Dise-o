package ar.edu.utn.frba.dds.metaMapa.config;

// --- ¡¡IMPORTS REACTIVOS!! ---
import org.springframework.http.HttpMethod;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity; // <-- ¡Reactivo!
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity; // <-- ¡Reactivo!
import org.springframework.security.config.web.server.ServerHttpSecurity; // <-- ¡Reactivo!
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.List;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity // Habilita @PreAuthorize para 'Mono' y 'Flux'
public class SecurityConfig {

    /**
     * Este es el middleware reactivo => hay que ponerlo asi porque sino no funciona con el mvc
     * Es idéntico al del Gateway.
     */
    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
        http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges

                        // -- Rutas de Swagger/OpenAPI -- Permitir acceso sin autenticación
                        .pathMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/webjars/**"
                        ).permitAll()

                        // -- Rutas Publicas -- Hay que permitirlas ya que, de lo contrario, se bloquearan al no tener un jwt
                        .pathMatchers(HttpMethod.GET,
                                "/api/agregacion/colecciones",
                                "/api/agregacion/colecciones/{id}",
                                "/api/agregacion/colecciones/{id}/hechos",
                                "/api/agregacion/navegacion/colecciones/*/**",
                                "/api/agregacion/navegacion/hechos/{idHecho}",
                                "/api/agregacion/navegacion/**",
                                "/api/agregacion/categorias/**",
                                "/api/agregacion/fuentes/{id}/hechos",
                                "/api/agregacion/fuentes",
                                "/api/agregacion/tipos-fuente",
                                "/api/agregacion/hechos",
                                "/api/agregacion/solicitudes",
                                "/api/agregacion/solicitudes/{id}",
                                "/api/agregacion/categorias",
                                "/api/agregacion/localidades",
                                "/api/agregacion/municipios",
                                "/api/agregacion/provincias",
                                "/api/agregacion/algoritmos-consenso",
                                "/api/agregacion/usuarios/*/solicitudes",
                                "/api/agregacion/usuarios/*/hechos",
                                "/api/agregacion/colecciones/*/foto",
                                "/api/agregacion/colecciones/*/cantidad-hechos"
                        ).permitAll()

                        .pathMatchers("/graphiql", "/graphql/**").permitAll()
                        .pathMatchers("/actuator/**").permitAll()

                        .pathMatchers(
                                "/api/agregacion/graphiql",
                                "/api/agregacion/graphiql/**"
                        ).permitAll()

                        // Permitir POST de solicitudes sin autenticación
                        .pathMatchers(HttpMethod.POST,
                                "/api/agregacion/solicitudes"
                        ).permitAll()

                        .pathMatchers(HttpMethod.POST,
                                "/api/agregacion/hechos")
                        .permitAll()

                        // Zero Trust --> Como MINIMO deben estar autenticadas
                        // 3. Todas las rutas del agregador requieren autenticación
                        .anyExchange().authenticated()
                )
                // 4. Activa el "lector de tokens" reactivo
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwtSpec ->
                        jwtSpec.jwtAuthenticationConverter(jwtAuthenticationConverter())
                ));

        return http.build();
    }

    /**
     * Este es el "decodificador" (igual que en el Gateway).
     * Lee la clave desde el .properties y la decodifica.
     */
    @Bean
    public ReactiveJwtDecoder jwtDecoder(@Value("${jwt-key}") String secretKey) {
        byte[] keyBytes = Base64.getDecoder().decode(secretKey);
        return NimbusReactiveJwtDecoder.withSecretKey(
                new SecretKeySpec(keyBytes, "HmacSHA256")
        ).build();
    }

    /**
     * Este es el "traductor de roles" (igual que en el Gateway).
     * Lee el claim "rol" y crea las "llaves" (ROLE_).
     */
    @Bean
    public ReactiveJwtAuthenticationConverterAdapter jwtAuthenticationConverter() {
        var jwtConverter = new JwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String ROL_PREFIX = "ROLE_";
            String claimValue = jwt.getClaim("rol");
            if (claimValue == null) return List.of();
            return List.of(new SimpleGrantedAuthority(ROL_PREFIX + claimValue.toUpperCase()));
        });
        return new ReactiveJwtAuthenticationConverterAdapter(jwtConverter);
    }
}