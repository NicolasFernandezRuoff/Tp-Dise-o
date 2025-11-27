package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.colecciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.FactoryFiltros;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos.hechos.JpaHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IColeccionRepository;
import jakarta.persistence.criteria.*;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("dev")
public class AdapterJpaColeccionRepository implements IColeccionRepository {
    private final JpaColeccionRepository jpaColeccionRepository;
    private final JpaHechoRepository jpaHechoRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public AdapterJpaColeccionRepository(JpaColeccionRepository jpaColeccionRepository, JpaHechoRepository jpaHechoRepository) {
        this.jpaColeccionRepository = jpaColeccionRepository;
        this.jpaHechoRepository = jpaHechoRepository;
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
    public Flux<Fuente> getFuentesById(Long id) {
        return Mono.fromCallable(() -> jpaColeccionRepository.findFuentesByColeccionId(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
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
    public Mono<Long> contarHechosDe(Long idColeccion,
                                     List<String> categorias,
                                     List<String> titulos,
                                     List<String> provincias,
                                     List<String> municipios,
                                     List<String> localidades,
                                     String fechaInicio,
                                     String fechaFin) {

        return Mono.fromCallable(() -> {
                    FiltrosDTO filtrosDTO = new FiltrosDTO();
                    filtrosDTO.setCategorias(categorias);
                    filtrosDTO.setTitulos(titulos);
                    filtrosDTO.setProvincias(provincias);
                    filtrosDTO.setMunicipios(municipios);
                    filtrosDTO.setLocalidades(localidades);
                    filtrosDTO.setFechaInicio(Optional.ofNullable(fechaInicio));
                    filtrosDTO.setFechaFin(Optional.ofNullable(fechaFin));

                    Specification<Hecho> specBase = FactoryFiltros.crearFiltro(filtrosDTO);

                    Specification<Hecho> specColeccion = (root, query, cb) -> {
                        Subquery<Long> subquery = query.subquery(Long.class);
                        Root<Coleccion> subRoot = subquery.from(Coleccion.class);
                        Join<Coleccion, Fuente> subFuentes = subRoot.join("fuentes");
                        subquery.select(subFuentes.get("id"))
                                .where(cb.equal(subRoot.get("id"), idColeccion));
                        return cb.in(root.get("fuente").get("id")).value(subquery);
                    };

                    // 4. Unir ambas especificaciones (AND)
                    Specification<Hecho> specFinal = specBase.and(specColeccion);

                    // 5. Ejecutar count
                    return jpaHechoRepository.count(specFinal);
                })
                .subscribeOn(Schedulers.boundedElastic());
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



