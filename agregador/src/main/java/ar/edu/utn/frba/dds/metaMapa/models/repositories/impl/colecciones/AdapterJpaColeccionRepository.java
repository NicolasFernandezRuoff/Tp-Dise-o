package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.colecciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IColeccionRepository;
import jakarta.persistence.criteria.*;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.ArrayList;
import java.util.List;

@Repository
@Profile("dev")
public class AdapterJpaColeccionRepository implements IColeccionRepository {
    private final JpaColeccionRepository jpaColeccionRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public AdapterJpaColeccionRepository(JpaColeccionRepository jpaColeccionRepository) {
        this.jpaColeccionRepository = jpaColeccionRepository;
    }

    @Override
    public Mono<Coleccion> findById(Long id) {
        return Mono.fromCallable(() -> jpaColeccionRepository.findById(id).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Coleccion> findByIdWithCriterios(Long id) {
        return Mono.fromCallable(() -> jpaColeccionRepository.findByIdWithCriterios(id).orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<List<Fuente>> getFuentesById(Long id) {
        return Mono.fromCallable(() -> jpaColeccionRepository.findFuentesByColeccionId(id))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Coleccion> save(Coleccion coleccion) {
        return Mono.fromCallable(() -> jpaColeccionRepository.save(coleccion))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Void> delete(Long id) {
        return Mono.fromRunnable(() -> jpaColeccionRepository.deleteById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    // Se usa defer() ya que es LAZY y nos da un verdadero comportamiento reactivo,
    // asegurando que la operación bloqueante (findAll) se ejecute solo al suscribirse
    // y en el hilo designado (boundedElastic), mientras que si usamos el flux directo
    // la operación se ejecutaría inmediatamente en el hilo llamador, bloqueándolo
    @Override
    public Flux<Coleccion> findAll() {
        return Flux.defer(() -> Flux.fromIterable(jpaColeccionRepository.findAll()))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Long> contarHechosDe(Long id, List<String> categorias, List<String> titulos, List<String> provincias, List<String> municipios, List<String> localidades, String fechaInicio, String fechaFin) {
        return Mono.fromCallable(() -> {

            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Long> query = cb.createQuery(Long.class);
            Root<Hecho> h = query.from(Hecho.class);

            query.select(cb.count(h));

            List<Predicate> predicates = new ArrayList<>();

            // Hechos activos
            predicates.add(cb.isFalse(h.get("eliminado")));

            // Filtrar por colección
            Subquery<Long> sub = query.subquery(Long.class);
            Root<Coleccion> c = sub.from(Coleccion.class);
            Join<Object, Object> f = c.join("fuentes");
            sub.select(f.get("id"))
                    .where(cb.equal(c.get("id"), id));

            predicates.add(h.get("fuente").get("id").in(sub));

            // Filtros dinámicos:

            if (categorias != null && !categorias.isEmpty()) {
                predicates.add(h.get("categoria").in(categorias));
            }

            if (titulos != null && !titulos.isEmpty()) {
                predicates.add(h.get("titulo").in(titulos));
            }

            if (provincias != null && !provincias.isEmpty()) {
                predicates.add(h.get("provincia").in(provincias));
            }

            if (municipios != null && !municipios.isEmpty()) {
                predicates.add(h.get("municipio").in(municipios));
            }

            if (localidades != null && !localidades.isEmpty()) {
                predicates.add(h.get("localidad").in(localidades));
            }

            if (fechaInicio != null) {
                predicates.add(cb.greaterThanOrEqualTo(h.get("fecha"), fechaInicio));
            }

            if (fechaFin != null) {
                predicates.add(cb.lessThanOrEqualTo(h.get("fecha"), fechaFin));
            }

            query.where(predicates.toArray(new Predicate[0]));

            return entityManager.createQuery(query).getSingleResult();

        }).subscribeOn(Schedulers.boundedElastic());
    }


    @Override
    public Mono<String> buscarPrimeraFotoAsociadaAunHecho(Long id, Pageable pag) {
        return Mono.fromCallable(() -> jpaColeccionRepository.findPrimeraFotoDeColeccion(id, pag))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(lista -> {
                    if (lista.isEmpty()) {
                        return Mono.empty();
                    }

                    return Mono.just(lista.get(0));
                });
    }
}



