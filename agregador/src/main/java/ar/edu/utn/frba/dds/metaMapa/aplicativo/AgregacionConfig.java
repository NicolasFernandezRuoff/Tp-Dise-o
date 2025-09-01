package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "agregacion")
public class AgregacionConfig {

    @Getter
    static String proxyUrl;
    @Getter
    static String dinamicaUrl;
    @Getter
    static String estaticaUrl;

}

