package ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.CambioDeEstado;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ICambioEstadoRepository {
    Mono<CambioDeEstado> findTopBySolicitud_IdOrderByFechaCambioDesc(Long idSolicitud);
    Flux<CambioDeEstado> findAll();
    Mono<CambioDeEstado> save(CambioDeEstado estado);
    Flux<CambioDeEstado> findByIdAdmin(Long idAdmin);
}
