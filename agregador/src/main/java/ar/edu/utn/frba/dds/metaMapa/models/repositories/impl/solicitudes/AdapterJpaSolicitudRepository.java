package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.solicitudes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ISolicitudRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
@Profile("jpa")
public class AdapterJpaSolicitudRepository implements ISolicitudRepository {
    private final AdapterJpaSolicitudRepository adapterJpaSolicitudRepository;

    public AdapterJpaSolicitudRepository(AdapterJpaSolicitudRepository adapterJpaSolicitudRepository) {
        this.adapterJpaSolicitudRepository = adapterJpaSolicitudRepository;
    }

    @Override
    public Mono<SolicitudDeEliminacion> save(SolicitudDeEliminacion solicitud) {
        return null;
    }

    @Override
    public Mono<SolicitudDeEliminacion> findById(Long id) {
        return null;
    }

    @Override
    public Mono<List<SolicitudDeEliminacion>> findAll() {
        return null;
    }

    @Override
    public Mono<SolicitudDeEliminacion> findByHecho(HechoHashCode hs) {
        return null;
    }
}
