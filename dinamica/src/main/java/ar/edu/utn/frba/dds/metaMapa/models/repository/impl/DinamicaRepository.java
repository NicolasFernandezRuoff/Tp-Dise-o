package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IDinamicaRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Repository
public class DinamicaRepository implements IDinamicaRepository {
    private List<HechoOutputDTO> hechos;
    private List<SolicitudDTO> solicitudHechos;

    public DinamicaRepository() {
        this.hechos = new ArrayList<>();
        this.solicitudHechos = new ArrayList<>();
    }


    @Override
    public Flux<HechoOutputDTO> BuscarHechos(LocalDateTime lastUpdate) {
        return Flux.fromIterable(this.filtrarPorFecha(this.hechos, lastUpdate));
    }

    private  List<HechoOutputDTO> filtrarPorFecha(List<HechoOutputDTO> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdateAt().isAfter(updatedAt)).toList();
    }

    @Override
    public Mono<HechoOutputDTO> buscarHechoPorId(Integer idHecho) {
        return Mono.justOrEmpty(this.hechos.stream()
                .filter(h -> h.getIdHecho().equals(idHecho))
                .findFirst());
    }

    @Override
    public Mono<HechoOutputDTO> guardar(HechoOutputDTO hecho) {
        this.hechos.add(hecho); //implementacion momentanea hasta que haya una base de datos persistente
        return Mono.just(hecho);
    }

    @Override
    public Mono<SolicitudDTO> generarSolicitud(SolicitudDTO solicitudHecho){
        solicitudHechos.add(solicitudHecho);
        return Mono.just(solicitudHecho);
    }

    @Override
    public Boolean esAdministrador(Integer idAdministrador) {
        return true; // Ya que no tenemos persistencia de usuario todavia ni forma de verificar qeu tipos de usuario son
    }

    @Override
    public Mono<SolicitudDTO> buscarSolisitudPorId(Integer idSolicitud){
        return Mono.justOrEmpty(this.solicitudHechos.stream() //implementacion momentanea hasta que haya una base de datos persistente
                .filter(s -> s.getIdSolicitud() == idSolicitud)
                .findFirst());
    }

    @Override
    public Flux<SolicitudDTO> obtenerSolicitudes() {
        return Flux.fromIterable(this.solicitudHechos);
    }

    @Override
    public void actualizarHecho(HechoOutputDTO hechoActualizado) {
        for (int i = 0; i < hechos.size(); i++) {
            if (hechos.get(i).getIdHecho().equals(hechoActualizado.getIdHecho())) {
                hechos.set(i, hechoActualizado); // Sobreescribo el hecho
            }
        }
    }

    @Override
    public Boolean esValidaLaSolicitud(Integer idSolicitud) {
        for (SolicitudDTO solicitud : solicitudHechos) {
            if (solicitud.getIdSolicitud().equals(idSolicitud)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Boolean existeUnHechoConId(Integer idHecho) {
        for (SolicitudDTO solicitud : solicitudHechos) {
            if (solicitud.getIdHecho().equals(idHecho)) {
                return true;
            }
        }
        return false;
    }


}