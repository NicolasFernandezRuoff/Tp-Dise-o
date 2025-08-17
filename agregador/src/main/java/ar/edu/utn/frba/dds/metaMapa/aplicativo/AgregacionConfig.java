package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AgregacionConfig {

    @Getter
    @Value("${api.proxy.url}")
    static String proxyUrl;

    @Getter
    @Value("${api.dinamica.url}")
    static String dinamicaUrl;

    @Getter
    @Value("${api.estatica.url}")
    static String estaticaUrl;

}
