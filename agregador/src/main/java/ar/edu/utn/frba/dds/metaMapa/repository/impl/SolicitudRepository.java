package ar.edu.utn.frba.dds.metaMapa.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.ISolicitudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class SolicitudRepository implements ISolicitudRepository {
    private final Map<Long, SolicitudDeEliminacion> solicitudes = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final IHechoRepository hechoRepository;

    public SolicitudRepository(IHechoRepository hechoRepository) {
        this.hechoRepository = hechoRepository;
    }

    @Override
    public Mono<SolicitudDeEliminacion> save(SolicitudDeEliminacion solicitud) {
        Long id = idGenerator.getAndIncrement();
        solicitudes.put(id, solicitud);
        System.out.println("Se puteo bien la soli en el repo?");
        return Mono.just(solicitud);
    }

    @Override
    public Mono<SolicitudDeEliminacion> findById(Long id) {
        SolicitudDeEliminacion solicitud = solicitudes.get(id);
        if (solicitud == null) {
            return Mono.empty(); // ToDo: throw new error
        }
        System.out.println("ID Soli: " + id);
        return Mono.just(solicitud);
    }

}
