package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.colecciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IColeccionRepository;
import io.micrometer.observation.annotation.Observed;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("memory")
public class MemoryColeccionRepository implements IColeccionRepository {
    private Map<Long, Coleccion> colecciones = new HashMap<>(); // Diccionario de colecciones
    private final AtomicLong idGenerator = new AtomicLong(1);

    public MemoryColeccionRepository() {}

    @Override
    public Mono<Coleccion> findById(Long id) {
        Coleccion coleccionBuscada = colecciones.get(id);
        return Mono.justOrEmpty(coleccionBuscada);
    }

    @Override
    public Mono<List<Fuente>> getFuentesById(Long id) {
        Coleccion colec = colecciones.get(id);
        return Mono.just(colec.getFuentes());
    }

    @Override
    public Mono<Coleccion> save(Coleccion coleccion) {
        if (coleccion.getId() == null) {
            coleccion.setId(idGenerator.getAndIncrement()); // asignar id nuevo
        }
        colecciones.put(coleccion.getId(), coleccion);
        return Mono.just(coleccion);
    }

    @Override
    public Mono<Void> delete(Long id) {
        colecciones.remove(id);
        return Mono.empty();
    }

    @Override
    public Flux<Coleccion> findAll() {
        return Flux.fromIterable(colecciones.values());
    }

    @Override
    public Mono<Coleccion> findByIdWithCriterios(Long id) {
        return null;
    }

    @Override
    public Mono<Long> contarHechosDe(Long id, List<String> categorias, List<String> titulos, List<String> provincias, List<String> municipios, List<String> localidades, String fechaInicio, String fechaFin) { return null;}

    @Override
    public Mono<String> buscarPrimeraFotoAsociadaAunHecho(Long id, Pageable pag) {
        return null;
    }

}