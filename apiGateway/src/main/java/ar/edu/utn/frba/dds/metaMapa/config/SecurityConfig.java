package ar.edu.utn.frba.dds.metaMapa.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

        String ROL_ADMIN = "ADMIN";
        String ROL_CONTRIBUYENTE = "CONTRIBUYENTE";
        // String ROL_SERVICIO = "SCOPE_SERVICE";

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges


                                //  -- RUTAS PÚBLICAS -- //
                                .pathMatchers(HttpMethod.GET,
                                        "/api/agregacion/colecciones",
                                        "/api/agregacion/colecciones/{id}",
                                        "/api/agregacion/colecciones/{id}/hechos",
                                        "/api/agregacion/navegacion/colecciones/*/**",
                                        "/api/agregacion/navegacion/hechos/{idHecho}",
                                        "/api/agregacion/navegacion",
                                        "/api/agregacion/categorias/**",
                                        "/api/agregacion/categorias",
                                        "/api/agregacion/fuentes/{id}/hechos",
                                        "/api/agregacion/fuentes",
                                        "/api/agregacion/tipos-fuente",
                                        "/api/agregacion/algoritmos-consenso",
                                        "/api/agregacion/hechos", // Permitir GET para comunicación entre servicios
                                        "/api/estadisticas/**",
                                        "/api/agregacion/solicitudes",
                                        "/api/agregacion/solicitudes/{id}",
                                        "/api/agregacion/localidades",
                                        "/api/agregacion/municipios",
                                        "/api/agregacion/provincias",
                                        "/api/agregacion/usuarios/*/solicitudes",
                                        "/api/agregacion/usuarios/*/hechos",
                                        "/api/agregacion/colecciones/*/foto",
                                        "/api/agregacion/colecciones/*/cantidad-hechos"

                                ).permitAll()

                                .pathMatchers(HttpMethod.POST, "/api/agregacion/graphql").permitAll()

                                // Opcional: Si usas la interfaz gráfica GraphiQL
                                .pathMatchers("/api/agregacion/graphiql/**").permitAll()

                                // Permitir POST de solicitudes sin autenticación
                                .pathMatchers(HttpMethod.POST,
                                        "/api/agregacion/solicitudes",
                                        "/api/estadisticas/**"
                                ).permitAll()

                                .pathMatchers(HttpMethod.POST,
                                        "/api/agregacion/hechos")
                                .permitAll()

                                .pathMatchers(HttpMethod.POST,
                                        "/api/dinamicas/fuentes/*/hechos"  // Se remplaza el {idFuente} por *
                                ).permitAll()

                                // -- RUTAS DE SOLICITUDES DE MODIFICACIÓN (DINAMICAS) -- //
                                .pathMatchers(HttpMethod.GET,
                                        "/api/dinamicas/fuentes/*/solicitudes",      // Listar solicitudes (admin/contribuyente)
                                        "/api/dinamicas/fuentes/*/solicitudes/**"    // Detalle de solicitud y subrutas
                                ).permitAll()

                                .pathMatchers(HttpMethod.POST,
                                        "/api/dinamicas/fuentes/*/solicitudes"       // Crear solicitudes de modificación
                                ).permitAll()

                                .pathMatchers(HttpMethod.POST,
                                        "/api/estaticas/path"
                                ).hasAnyRole(ROL_ADMIN)
                                .pathMatchers(HttpMethod.POST,
                                        "/api/estaticas"
                                ).hasAnyRole(ROL_ADMIN)


                                // -- RUTAS DE ADMINISTRADOR -- //
                                .pathMatchers(
                                        "/api/agregacion/fuentes",
                                        "/api/agregacion/fuentes/{id}",
                                        "/api/agregacion/solicitudes/{id}/aceptacion",
                                        "/api/agregacion/solicitudes/{id}/cancelacion"
                                ).hasRole(ROL_ADMIN)


/*
                        // -- RUTAS DE MICROSERVICIOS -- //
                        .pathMatchers(HttpMethod.GET,
                                "/api/agregacion/hechos"
                        ).hasAuthority(ROL_SERVICIO)
*/
                                .anyExchange().authenticated()
                )
                // Esto se ejecuta SIEMPRE antes que lo de arriba, por cuestiones internas de Spring Filters,
                // es lo mismo que el JwtAuthenticationFilter de Auth pero particular del gateway de cloud
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwtSpec ->
                        jwtSpec.jwtAuthenticationConverter(jwtAuthenticationConverter())
                ));

        return http.build();
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder(@Value("${jwt-key}") String secretKey) {
        // Decodifica el Base64 (igual que en el Auth Service)
        byte[] keyBytes = Base64.getDecoder().decode(secretKey);

        return NimbusReactiveJwtDecoder.withSecretKey(
                new SecretKeySpec(keyBytes, "HmacSHA256")
        ).build();
    }

    @Bean
    public ReactiveJwtAuthenticationConverterAdapter jwtAuthenticationConverter() {
        var jwtConverter = new JwtAuthenticationConverter();

        // Agarramos el claim "rol" y ponemos ROLE_rol
        jwtConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String ROL_PREFIX = "ROLE_";
            String claimValue = jwt.getClaim("rol");

            if (claimValue == null) {
                return List.of(); // No hay rol, devuelve lista vacía
            }

            // Creamos la autoridad ROLE_ADMIN x poner ej
            return List.of(new SimpleGrantedAuthority(ROL_PREFIX + claimValue.toUpperCase()));
        });

        // Lo adaptamos a reactivoo
        return new ReactiveJwtAuthenticationConverterAdapter(jwtConverter);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Define la "Lista de Invitados"
        // Solo los frontends que corran en estos orígenes (dominios) tienen permiso.
        // Es vital para que el navegador confíe en las peticiones
        configuration.setAllowedOriginPatterns(List.of("http://127.0.0.1:3000","http://localhost:3000"));

        // 'OPTIONS' es crucial: es la petición de "pre-vuelo" (preflight) que
        // el navegador envía ANTES de un POST o PUT para "pedir permiso".
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Define los Encabezados (Headers) Permitidos:
        // Permite que el frontend nos envíe CUALQUIER encabezado.
        // El "*" (wildcard) es fundamental para permitir 'Content-Type: application/json'
        // y, lo más importante, el header 'Authorization' con el token JWT.
        configuration.setAllowedHeaders(List.of("*"));

        // 5. Permite el Envío de Credenciales:
        // MUY IMPORTANTE. Esto autoriza al navegador a enviar "credenciales".
        // Para las APIs modernas, esto incluye el header 'Authorization'.
        // Si fuera 'false', el navegador enviaría la petición pero sin el token.
        configuration.setAllowCredentials(true);

        // Es para decirle al navegador que puede leer el header 'Authorization'. Se hace en la llamada de OPTIONS
        configuration.setExposedHeaders(List.of("Authorization"));

        // El /** dice: "Che, todas estas reglas que establecimos, aplicáselas a cualquier persona, que no se escape ni una"
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }


}