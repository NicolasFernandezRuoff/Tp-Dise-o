package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.EstadoModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechosRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ISolicitudesRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.JpaHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.JpaSolicitudRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class SolicitudesRepository implements ISolicitudesRepository {
    private final static Logger log = LoggerFactory.getLogger(SolicitudesRepository.class);
    private final JpaSolicitudRepository jpaRepo;


    public SolicitudesRepository(JpaSolicitudRepository jpaRepository) {
        this.jpaRepo = jpaRepository;
    }

    @Override
    public Mono<SolicitudDeModificacion> generarSolicitud(SolicitudDeModificacion solicitudHecho) {
        log.info("[Dinamica.SolicitudRepository] Guardando Solicitud de Modificación con ID: {}", solicitudHecho.getId());
        return Mono.justOrEmpty(jpaRepo.save(solicitudHecho));
    }

    @Override
    public Mono<SolicitudDeModificacion> buscarSolicitudPorId(Long idSolicitud){
        return Mono.justOrEmpty(jpaRepo.findById(idSolicitud));
    }

    @Override
    public Flux<SolicitudDeModificacion> obtenerSolicitudes() {
        return Flux.fromIterable(jpaRepo.findAll());
    }

    @Override
    public Flux<SolicitudDeModificacion> obtenerSolicitudesPorContribuyente(Long idContribuyente) {
        return Flux.fromIterable(jpaRepo.findByIdContribuyente(idContribuyente));
    }

    @Override
    public Boolean esValidaLaSolicitud(Long idSolicitud) {
        return jpaRepo.existsById(idSolicitud);
    }

    @Override
    public Flux<SolicitudDeModificacion> findByAdministradorInvolucrado(Long idAdmin) {
        return Mono.fromCallable(()-> this.jpaRepo.findByAdministradorInvolucrado(idAdmin))
                .flatMapMany(Flux::fromIterable);
    }
}
