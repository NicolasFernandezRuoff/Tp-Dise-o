package ar.edu.utn.frba.dds.metaMapa.config;

import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import lombok.Data;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;


import java.util.Collections;
import java.util.List;

@Component
public class IpFilterGatewayFilterFactory extends AbstractGatewayFilterFactory<IpFilterGatewayFilterFactory.Config> {
    public IpFilterGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String clientIp = getClientIp(exchange);
            System.out.println("IP Filter Check: " + clientIp); // Log para debug

            // Lógica de Blacklist (Prioridad Alta: Bloquear explícitamente) NOS LO TOMO LUQUITAS EN EL EXAMEN
            if (config.bannedList != null && !config.bannedList.isEmpty()) {
                if (matches(clientIp, config.bannedList)) {
                    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                    return exchange.getResponse().setComplete();
                }
            }

            // Lógica de Whitelist (Si está definida, SOLO permitir estos)
            if (config.allowedList != null && !config.allowedList.isEmpty()) {
                if (!matches(clientIp, config.allowedList)) {
                    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                    return exchange.getResponse().setComplete();
                }
            }

            return chain.filter(exchange);
        };
    }

    /**
     * Extrae la IP real del cliente, considerando headers de proxy (X-Forwarded-For)
     */
    private String getClientIp(ServerWebExchange exchange) {
        String xForwardedFor = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
    }

    /**
     * Verifica si la IP está en la lista
     */
    private boolean matches(String ip, List<String> list) {
        for (String pattern : list) {
            if (pattern.trim().equals(ip)) {
                return true;
            }
        }
        return false;
    }

    // Clase de Configuración (Define los argumentos que usas en el YAML)
    @Data
    public static class Config {
        private List<String> allowedList = Collections.emptyList();
        private List<String> bannedList = Collections.emptyList();
    }
}
