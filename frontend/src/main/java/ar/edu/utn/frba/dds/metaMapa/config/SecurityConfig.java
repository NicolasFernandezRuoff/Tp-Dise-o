package ar.edu.utn.frba.dds.metaMapa.config;

import ar.edu.utn.frba.dds.metaMapa.providers.CustomAuthProvider;
import ar.edu.utn.frba.dds.metaMapa.service.impl.CustomOidcUserService;
import ar.edu.utn.frba.dds.metaMapa.service.impl.OAuth2UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de seguridad del Frontend.
 * Soporta dos modos de autenticación simultáneos:
 * 1. CustomAuthProvider (form login) - Login tradicional con email/password
 * 2. OAuth2/OIDC (SSO) - Login con Google, Facebook, Discord, Microsoft
 */
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@Configuration
public class SecurityConfig {

    private final CustomAuthProvider customAuthProvider;
    private final OAuth2UserService oauth2UserService;
    private final CustomOidcUserService customOidcUserService;

    public SecurityConfig(CustomAuthProvider customAuthProvider,
                         OAuth2UserService oauth2UserService,
                         CustomOidcUserService customOidcUserService) {
        this.customAuthProvider = customAuthProvider;
        this.oauth2UserService = oauth2UserService;
        this.customOidcUserService = customOidcUserService;
    }

    /**
     * Este es el "enganche" (Paso 1).
     * Le dice a Spring: "Usa mi 'CustomAuthProvider' como el motor
     * para el 'formLogin'".
     */
    @Bean
    public AuthenticationManager authManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Configuración de seguridad que combina Form Login y OAuth2/OIDC.
     * Los usuarios pueden elegir entre:
     * - Login tradicional (email/password)
     * - Login con redes sociales (Google, Facebook, Discord, Microsoft)
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/login",
                                "/register",
                                "/registration",
                                "/css/**",
                                "/js/**",
                                "/img/**",
                                "/error/**",
                                "/mapa/**",
                                "/mapa",
                                "/colecciones",
                                "/hechos/cargaDeHechos", // Permite ver el formulario
                                "/hechos",               // Permite enviar el POST del formulario
                                "/hechos/**",
                                "/api/internal/ubicacion/**",
                                "/contactenos",
                                "/colecciones/**",
                                "/hechos/**",
                                "/estadisticas/**",
                                "/estadisticas",
                                "/solicitudes/eliminacion"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                // 3. Activa el login por formulario con el CustomAuthProvider
                .authenticationProvider(customAuthProvider)
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()

                        // 4. A dónde vas después de loguearte
                        .defaultSuccessUrl("/", true)
                )
                // 5. Configuración de Logout 
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .userInfoEndpoint(userInfo -> userInfo
                                .oidcUserService(customOidcUserService)  // Para Google y Microsoft (OIDC)
                                .userService(oauth2UserService)           // Para Facebook y Discord (OAuth2)
                        )
                )
                // Logout
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                // 6. Manejo de Errores
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendRedirect("/login?unauthorized")
                        )
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.sendRedirect("/403")
                        )
                );

        return http.build();
    }
}