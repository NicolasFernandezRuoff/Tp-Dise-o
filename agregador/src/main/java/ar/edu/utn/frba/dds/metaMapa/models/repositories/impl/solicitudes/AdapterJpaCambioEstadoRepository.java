package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.solicitudes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.CambioDeEstado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICambioEstadoRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Repository
@Profile("dev")
public class AdapterJpaCambioEstadoRepository implements ICambioEstadoRepository {
    private final JpaCambioEstadoRepository jpaCambioEstadoRepository;

    public AdapterJpaCambioEstadoRepository(JpaCambioEstadoRepository jpaCambioEstadoRepository) {
        this.jpaCambioEstadoRepository = jpaCambioEstadoRepository;
    }

    public Mono<CambioDeEstado> save(CambioDeEstado cambioDeEstado) {
        return Mono.fromCallable(() -> jpaCambioEstadoRepository.save(cambioDeEstado))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<CambioDeEstado> findTopBySolicitud_IdOrderByFechaCambioDesc(Long idSolicitud) {
        return Mono.fromCallable(() -> jpaCambioEstadoRepository.findTopBySolicitud_IdOrderByFechaCambioDesc(idSolicitud)
                        .orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Flux<CambioDeEstado> findAll() {
        return Mono.fromCallable(jpaCambioEstadoRepository::findAll)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Flux<CambioDeEstado> findByIdAdmin(Long idAdmin) {
        return Mono.fromCallable(() -> jpaCambioEstadoRepository.findByIdAdmin(idAdmin))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

}
