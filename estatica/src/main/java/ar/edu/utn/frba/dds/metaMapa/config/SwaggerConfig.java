package ar.edu.utn.frba.dds.metaMapa.config;
/*
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI estaticaOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Estática - MetaMapa")
                        .description("API para la gestión de fuentes estáticas y hechos del sistema MetaMapa. Permite cargar archivos CSV y obtener hechos desde fuentes estáticas.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipo MetaMapa")
                                .email("metamapa@utn.edu.ar"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .components(new Components()
                        .addSecuritySchemes("bearer-jwt", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT para autenticación")))
                .addSecurityItem(new SecurityRequirement().addList("bearer-jwt"));
    }
}



 */