package ar.edu.utn.frba.dds.metaMapa.config; // (El paquete de tu Frontend)

import ar.edu.utn.frba.dds.metaMapa.providers.CustomAuthProvider; // (Tu provider)
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@EnableMethodSecurity(prePostEnabled = true)
@Configuration
public class SecurityConfig {

    /**
     * Este es el "enganche" (Paso 1).
     * Le dice a Spring: "Usa mi 'CustomAuthProvider' como el motor
     * para el 'formLogin'".
     */
    @Bean
    public AuthenticationManager authManager(HttpSecurity http, CustomAuthProvider provider) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .authenticationProvider(provider)
                .build();
    }

    /**
     * Este es el "guardia" (Paso 2).
     * Define las reglas de seguridad de tu Frontend.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 1. ADAPTACIÓN: Tus rutas públicas
                        .requestMatchers(
                                "/login",
                                "/register", // (La ruta GET que MUESTRA el form)
                                "/auth/registration", // (La ruta POST que PROCESA el form)
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/error/**",
                                "/mapa/**",
                                "/colecciones/**" // (Y cualquier otra ruta pública)
                        ).permitAll()

                        // 2. Lo demás requiere autenticación
                        .anyRequest().authenticated()
                )
                // 3. Activa el login por formulario
                .formLogin(form -> form
                        .loginPage("/login")    // Tu página de login (la ruta GET)
                        .loginProcessingUrl("/login") // La ruta POST que el <form> envía
                        .permitAll()

                        // 4. ADAPTACIÓN: A dónde vas después de loguearte
                        .defaultSuccessUrl("/", true) // (Tu home, no /alumnos)
                )
                // 5. Configuración de Logout (perfecta)
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                // 6. Manejo de Errores (perfecto)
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