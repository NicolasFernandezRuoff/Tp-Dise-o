package ar.edu.utn.frba.dds.metaMapa.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        JwtAuthenticationConverter jwtAuthConverter = new JwtAuthenticationConverter();
        jwtAuthConverter.setJwtGrantedAuthoritiesConverter(
                new RolesAndScopesAuthoritiesConverter()
        );

        String ROL_ADMIN = "SCOPE_ADMIN";
        String ROL_USUARIO = "SCOPE_USER";
        String ROL_SERVICIO = "SCOPE_SERVICE";


        ReactiveJwtAuthenticationConverterAdapter reactiveAdapter =
                new ReactiveJwtAuthenticationConverterAdapter(jwtAuthConverter);
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges

                        //  -- RUTAS PÚBLICAS -- //
                        .pathMatchers(HttpMethod.GET,
                                "/api/agregacion/colecciones",
                                "/api/agregacion/colecciones/{id}",
                                "/api/agregacion/colecciones/{id}/hechos",
                                "/api/agregacion/navegacion/colecciones/{idColeccion}/**",
                                "/api/agregacion/navegacion/hechos/{idHecho}",
                                "/api/agregacion/categorias/**",
                                "/api/agregacion/fuentes/{id]/hechos",
                                "/api/agregacion/fuentes",
                                "/api/agregacion/tipos-fuente",
                                "/api/estadisticas/**"
                        ).permitAll()

                        // -- RUTAS DE CONTRIBUYENTE (podes ser admin o user y acceder) -- //
                        .pathMatchers(HttpMethod.POST,
                                "/api/agregacion/solicitudes" // Crear solicitud
                        ).hasAnyAuthority(ROL_ADMIN, ROL_USUARIO)

                        .pathMatchers(HttpMethod.POST,
                                "/api/agregacion/hechos" // Agregar un hecho
                        ).hasAnyAuthority(ROL_ADMIN, ROL_USUARIO)

                        // -- RUTAS DE ADMINISTRADOR -- //
                        .pathMatchers(
                                "/api/agregacion/categorias/**",
                                "/api/agregacion/colecciones",
                                "/api/agregacion/colecciones/{id}",
                                "/api/agregacion/colecciones/{id}/algoritmo",
                                "/api/agregacion/colecciones/{id}/fuentes",
                                "/api/agregacion/fuentes",
                                "/api/agregacion/fuentes/{id}",
                                "/api/agregacion/solicitudes",
                                "/api/agregacion/solicitudes/{id}/aceptacion",
                                "/api/agregacion/solicitudes/{id}/cancelacion"
                        ).hasAuthority(ROL_ADMIN)


                        // -- RUTAS DE MICROSERVICIOS -- //
                        .pathMatchers(HttpMethod.GET,
                                "/api/agregacion/hechos" // El 'findAll' que usa Estadisticas
                        ).hasAuthority(ROL_SERVICIO) // ¡Solo para máquinas!


                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwtSpec -> jwtSpec.jwtAuthenticationConverter(reactiveAdapter)));

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Acá lo que hacemos es permitirle al front ingresar a este servicio
        // (OJO QUE SI CAMBIA HAY QUE CAMBIARLO TAMBIEN)
        configuration.setAllowedOriginPatterns(List.of("http://127.0.0.1:3000","http://localhost:3000"));

        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        configuration.setAllowedHeaders(List.of("*"));

        configuration.setAllowCredentials(true);

        configuration.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }


}