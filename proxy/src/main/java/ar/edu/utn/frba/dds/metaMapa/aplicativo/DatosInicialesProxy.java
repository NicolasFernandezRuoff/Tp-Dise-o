package ar.edu.utn.frba.dds.metaMapa.aplicativo;

import ar.edu.utn.frba.dds.metaMapa.services.IAPIService;
import ar.edu.utn.frba.dds.metaMapa.services.IMetaMapaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@Order(2)
public class DatosInicialesProxy implements CommandLineRunner {

    @Autowired
    private IAPIService apiService;

    @Autowired
    private IMetaMapaService metaMapaService;


    @Override
    public void run(String... args) {

        Mono<Void> push1 = apiService.pushBaseFuente();
        //Mono<Void> push2 = metaMapaService.pushBaseFuente("localhost:8081/api/agregacion");

        //Mono.when(push1, push2) .block();
        Mono.when(push1) .block();
    }

}