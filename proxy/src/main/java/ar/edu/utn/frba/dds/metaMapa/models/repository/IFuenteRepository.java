package ar.edu.utn.frba.dds.metaMapa.models.repository;

import ar.edu.utn.frba.dds.metaMapa.models.fuente.Fuente;
import reactor.core.publisher.Mono;

public interface IFuenteRepository {
    void agregarFuente(Long id , Fuente fuente);
    Mono<Fuente> obtenerFuentePorId(Long id);
    Boolean existeFuenteCon(Long id);
}
