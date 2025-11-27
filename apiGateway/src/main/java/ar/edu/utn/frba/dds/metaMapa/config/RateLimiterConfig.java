package ar.edu.utn.frba.dds.metaMapa.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimiterConfig {

    private static final Logger logger = LoggerFactory.getLogger(RateLimiterConfig.class);
    /**
     * Define el KeyResolver para el Rate Limiting.
     * En este caso, la clave es la IP del cliente (la mejor opción para protección perimetral).
     * @return KeyResolver basado en la dirección IP.
     */
    @Bean
    public KeyResolver ipKeyResolver() {

        return exchange -> {
            // 1. Intentamos obtener la IP real del cliente a través del header X-Forwarded-For.
            String xForwardedFor = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
            String clientIp;

            if (xForwardedFor != null) {
                // Si existe, tomamos la primera IP, que es la del cliente original.
                clientIp = xForwardedFor.split(",")[0].trim();
            } else {
                // Si no existe usamos la dirección remota del socket.
                clientIp = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
            }

            logger.info("La ip delante de la cabecera es X-Forwarded-For: {}", clientIp);
            // Esto es útil para logging y observabilidad

            return Mono.just(clientIp);
        };
    }

}

