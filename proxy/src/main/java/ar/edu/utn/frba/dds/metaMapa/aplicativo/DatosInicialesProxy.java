package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import ar.edu.utn.frba.dds.metaMapa.models.Fuente.FuenteDTOInput;
import ar.edu.utn.frba.dds.metaMapa.models.Fuente.TipoFuente;
import ar.edu.utn.frba.dds.metaMapa.services.IProxyService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class DatosInicialesProxy implements CommandLineRunner {

    private final IProxyService proxyService;
    private final String apiKey;
    private final String baseUrl;



    public DatosInicialesProxy(IProxyService proxyService,
                               @Value("${APICatedra.api.key}") String apiKey,
                               @Value("${APICatedra.api.base-url}") String baseUrl) {
        this.proxyService = proxyService;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;

    }

    @Override
    public void run(String... args) {
        FuenteDTOInput fuente = FuenteDTOInput.builder()
                .tipoFuente(TipoFuente.CATEDRA)
                .apiKey(this.apiKey)
                .url(this.baseUrl)
                .build();

        // Asignamos id 1 explícitamente
       //this.proxyService.agregarFuente(fuente);
    }
}