package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public interface IHechosRepository {

    Flux<Hecho> BuscarHechos(LocalDateTime lastUpdate);
    Flux<Hecho> BuscarHechosPorContribuyente(Long idContribuyente, LocalDateTime lastUpdate);
    Mono<Hecho> buscarHechoPorId(Long idHecho);
    Mono<Hecho> guardar(Hecho hecho);
    void actualizarHecho(Hecho hechoActualizado);
    Boolean existeUnHechoConId(Long idHecho);
    Mono<Hecho> marcarComoEliminado(Long idHecho);
}
