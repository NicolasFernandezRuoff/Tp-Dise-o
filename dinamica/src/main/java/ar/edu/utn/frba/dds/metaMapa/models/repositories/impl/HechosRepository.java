package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechosRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.JpaHechoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class HechosRepository implements IHechosRepository {
    private final static Logger log = LoggerFactory.getLogger(HechosRepository.class);

    private final JpaHechoRepository jpaRepo;


    public HechosRepository(JpaHechoRepository jpaRepository) {
        this.jpaRepo = jpaRepository;
    }


    @Override
    public Flux<Hecho> BuscarHechos(LocalDateTime lastUpdate) {
        if (lastUpdate == null) {
            return Flux.fromIterable(jpaRepo.findAll());
        }
        List<Hecho> hechos = jpaRepo.findByUpdateAtAfter(lastUpdate);
        return Flux.fromIterable(hechos);
    }

    @Override
    public Flux<Hecho> BuscarHechosPorContribuyente(Long idContribuyente, LocalDateTime lastUpdate) {
        List<Hecho> hechos;
        if (lastUpdate == null) {
            hechos = jpaRepo.findByIdContribuyente(idContribuyente);
        } else {
            hechos = jpaRepo.findByIdContribuyenteAndUpdateAtAfter(idContribuyente, lastUpdate);
        }
        return Flux.fromIterable(hechos);
    }

    @Override
    public Mono<Hecho> buscarHechoPorId(Long idHecho) {
        return Mono.justOrEmpty(jpaRepo.findById(idHecho));
    }

    @Override
    public Mono<Hecho> guardar(Hecho hecho) {
        log.info("[Dinamica.HechoRepository] Guardando Hecho con ID: {}", hecho.getId());
        return Mono.fromCallable(() -> jpaRepo.save(hecho))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public void actualizarHecho(Hecho hechoActualizado) {
        log.info("[Dinamica.HechoRepository] Actualizando Hecho con ID: {}", hechoActualizado.getId());
        jpaRepo.save(hechoActualizado);
    }


    @Override
    public Boolean existeUnHechoConId(Long idHecho) {
        return jpaRepo.existsById(idHecho);
    }

    @Override
    public Mono<Hecho> marcarComoEliminado(Long idHecho) {
        log.info("[Dinamica.HechoRepository] Marcando como eliminado Hecho con ID: {}", idHecho);
        return Mono.justOrEmpty(
                jpaRepo.findById(idHecho).map(hecho -> {
                    hecho.setEliminado(true);
                    return jpaRepo.save(hecho);
                })
        );
    }
}
