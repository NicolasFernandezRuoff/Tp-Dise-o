package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;


import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IDinamicaRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Repository
public class DinamicaRepository implements IDinamicaRepository {
    private List<Hecho> hechos;
    private List<SolicitudDeModificacion> solicitudHechos;

    public DinamicaRepository() {
        this.hechos = new ArrayList<>();
        this.solicitudHechos = new ArrayList<>();
    }


    @Override
    public Flux<Hecho> BuscarHechos(LocalDateTime lastUpdate) {
        return Flux.fromIterable(this.filtrarPorFecha(this.hechos, lastUpdate));
    }

    private  List<Hecho> filtrarPorFecha(List<Hecho> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdateAt().isAfter(updatedAt)).toList();
    }

    @Override
    public Mono<Hecho> buscarHechoPorId(Long idHecho) {
        return Mono.justOrEmpty(this.hechos.stream()
                .filter(h -> h.getId().equals(idHecho))
                .findFirst());
    }

    @Override
    public Mono<Hecho> guardar(Hecho hecho) {
        this.hechos.add(hecho); //implementacion momentanea hasta que haya una base de datos persistente
        return Mono.just(hecho);
    }

    @Override
    public Mono<Void> generarSolicitud(SolicitudDeModificacion solicitudHecho) {
        solicitudHechos.add(solicitudHecho);
        return Mono.empty();
    }

    @Override
    public Boolean esAdministrador(Long idAdministrador) {
        return true; // Ya que no tenemos persistencia de usuario todavia ni forma de verificar qeu tipos de usuario son
    }

    @Override
    public Mono<SolicitudDeModificacion> buscarSolicitudPorId(Long idSolicitud){
        return Mono.justOrEmpty(this.solicitudHechos.stream() //implementacion momentanea hasta que haya una base de datos persistente
                .filter(s -> s.getIdModificacion() == idSolicitud)
                .findFirst());
    }

    @Override
    public Flux<SolicitudDeModificacion> obtenerSolicitudes() {
        return Flux.fromIterable(this.solicitudHechos);
    }

    @Override
    public void actualizarHecho(Hecho hechoActualizado) {
        for (int i = 0; i < hechos.size(); i++) {
            if (hechos.get(i).getId().equals(hechoActualizado.getId())) {
                hechos.set(i, hechoActualizado); // Sobreescribo el hecho
            }
        }
    }

    @Override
    public Boolean esValidaLaSolicitud(Long idSolicitud) {
        for (SolicitudDeModificacion solicitud : solicitudHechos) {
            if (solicitud.getIdModificacion().equals(idSolicitud)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Boolean existeUnHechoConId(Long idHecho) {
        for (SolicitudDeModificacion solicitud : solicitudHechos) {
            if (solicitud.getIdHecho().equals(idHecho)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Mono<Hecho> marcarComoEliminado(Long idHecho) {
        for (int i = 0; i < hechos.size(); i++) {
            if (hechos.get(i).getId().equals(idHecho)) {
                Hecho hec = hechos.get(i);
                hec.setEliminado(true);
                hechos.set(i, hec); // Sobreescribo el hecho
                return Mono.just(hec);
            }
        }
        return Mono.empty();
    }
}