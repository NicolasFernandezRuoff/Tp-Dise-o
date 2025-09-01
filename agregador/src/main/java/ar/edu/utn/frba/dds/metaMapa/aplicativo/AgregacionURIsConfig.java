package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class AgregacionURIsConfig {

    @Value("${agregacion.dinamica-url:http://localhost:8082}")
    private String baseUrlDinamica;

    @Value("${agregacion.estatica-url:http://localhost:8084}")
    private String baseUrlEstatica;

    @Value("${agregacion.proxy-url:http://localhost:8083}")
    private String baseUrlProxy;

    @PostConstruct
    public void init() {
        System.out.println("Configuration loaded:");
        System.out.println("Dinamica: " + baseUrlDinamica);
        System.out.println("Estatica: " + baseUrlEstatica);
        System.out.println("Proxy: " + baseUrlProxy);
    }
}
