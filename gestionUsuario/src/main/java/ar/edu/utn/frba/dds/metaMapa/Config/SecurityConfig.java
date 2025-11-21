package ar.edu.utn.frba.dds.metaMapa.Config;

import ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.CustomOAuth2UserService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.CustomOidcUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@EnableMethodSecurity(prePostEnabled = true)
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    @Qualifier("customOAuth2UserServiceFixes")
    private final CustomOAuth2UserService oAuth2UserService;
    
    @Qualifier("customOidcUserServiceFixes")
    private final CustomOidcUserService oidcUserService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Recomendacion

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/register",
                                "/login",
                                "/oauth2/**",
                                "/css/**",
                                "/js/**",
                                "/img/**",
                                "/",
                                "/colecciones/**",
                                "/hechos/**",
                                "/error/**",
                                "/mapa/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                // Login tradicional (usuario/contraseña)
                .formLogin(form -> form
                        .loginPage("/login")
                        .failureUrl("/login?error=true")
                        .permitAll()
                        .defaultSuccessUrl("/", true)
                )
                // Login OAuth2/SSO con Google, Facebook, Microsoft, etc.
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(oAuth2UserService)
                                .oidcUserService(oidcUserService)
                        )
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?oauth_error=true")
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, authException) ->
                                res.sendRedirect("/login?unauthorized")
                        )
                        .accessDeniedHandler((req, res, accessDeniedException) ->
                                res.sendRedirect("/error/403")
                        )
                );

        return http.build();
    }
}