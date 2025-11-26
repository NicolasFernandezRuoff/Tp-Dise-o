package ar.edu.utn.frba.dds.metaMapa.config;

import ar.edu.utn.frba.dds.metaMapa.filters.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        System.out.println("=== CONFIGURANDO SECURITY ===");

        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    // -- Rutas de Swagger/OpenAPI -- Permitir acceso sin autenticación
                    auth.requestMatchers(
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/v3/api-docs/**",
                            "/webjars/**"
                    ).permitAll();
                    
                    auth.requestMatchers(
                            "/api/auth/login",
                            "/api/auth/sso/login", "/api/auth/register",
                            "/api/auth/sso/register",
                            "/api/auth/refresh"
                    ).permitAll();
//                    auth.requestMatchers(HttpMethod.GET, "/api/auth/users/email").permitAll();
                    auth.requestMatchers(HttpMethod.GET, "/api/auth/users/**").permitAll();
                    auth.anyRequest().authenticated();
                })
                // 5. USAR EL FILTRO INYECTADO (no 'new()')
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}