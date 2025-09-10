package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.solicitudes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ISolicitudRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Repository
@Profile("dev")
public class AdapterJpaSolicitudRepository implements ISolicitudRepository {
    private final JpaSolicitudRepository jpaSolicitudRepository;

    public AdapterJpaSolicitudRepository(JpaSolicitudRepository jpaSolicitudRepository) {
        this.jpaSolicitudRepository = jpaSolicitudRepository;
    }

    @Override
    public Mono<SolicitudDeEliminacion> save(SolicitudDeEliminacion solicitud) {
        return Mono.fromCallable(() -> this.jpaSolicitudRepository.save(solicitud))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<SolicitudDeEliminacion> findById(Long id) {
        return Mono.fromCallable(() -> this.jpaSolicitudRepository.findById(id).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<List<SolicitudDeEliminacion>> findAll() {
        return Mono.fromCallable(this.jpaSolicitudRepository::findAll)
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<SolicitudDeEliminacion> findByHecho_Id(Long id) {
        return Mono.fromCallable(() -> this.jpaSolicitudRepository.findByHecho_Id(id))
                .subscribeOn(Schedulers.boundedElastic());
    }

}
