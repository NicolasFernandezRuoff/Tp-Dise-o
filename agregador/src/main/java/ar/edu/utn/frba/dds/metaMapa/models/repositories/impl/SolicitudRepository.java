package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ISolicitudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.List;

@Repository
public class SolicitudRepository implements ISolicitudRepository {
    private final Map<Long, SolicitudDeEliminacion> solicitudes = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public SolicitudRepository() {

    }

    @Override
    public Mono<SolicitudDeEliminacion> save(SolicitudDeEliminacion solicitud) {
        if(solicitud.getId() != null) {
            solicitudes.put(solicitud.getId(), solicitud);
            return Mono.just(solicitud);
        }
        Long id = idGenerator.getAndIncrement();
        solicitudes.put(id, solicitud);
        solicitud.setId(id);
        return Mono.just(solicitud);
    }

    @Override
    public Mono<SolicitudDeEliminacion> findById(Long id) {
        SolicitudDeEliminacion solicitud = solicitudes.get(id);
        if (solicitud == null) {
            return Mono.empty(); // ToDo: throw new error
        }
        return Mono.just(solicitud);
    }

    @Override
    public Mono<List<SolicitudDeEliminacion>> findAll() {
        List<SolicitudDeEliminacion> solicitudesEncontradas = solicitudes.values().stream().collect(Collectors.toList());
        return Mono.just(solicitudesEncontradas);
    }

    @Override
    public Mono<SolicitudDeEliminacion> findByHecho(HechoHashCode hs) {
        return Mono.justOrEmpty(
                solicitudes.values().stream()
                        .filter(s ->
                                Objects.equals(s.getHechoHashCode().getIdHecho(), hs.getIdHecho()) &&
                                        Objects.equals(s.getHechoHashCode().getFuenteKey().getIdFuente(), hs.getFuenteKey().getIdFuente()) &&
                                        Objects.equals(s.getHechoHashCode().getFuenteKey().getOrigen(), hs.getFuenteKey().getOrigen())
                        )
                        .findFirst()
        );
    }

}
