package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IClient {
    Mono<Void> actualizarHechos();
    Mono<List<Hecho>> obtenerHechosDeApi();
}
