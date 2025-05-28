package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IDinamicaRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Repository
public class DinamicaRepository implements IDinamicaRepository {
    private List<HechoDTO> hechos;
    private List<SolicitudDeModificacionDTO> solicitudHechos;

    public DinamicaRepository() {
        this.hechos = new ArrayList<>();
        this.solicitudHechos = new ArrayList<>();
    }


    @Override
    public Flux<HechoDTO> BuscarHechos(LocalDateTime lastUpdate) {
        return Flux.fromIterable(this.filtrarPorFecha(this.hechos, lastUpdate));
    }

    private  List<HechoDTO> filtrarPorFecha(List<HechoDTO> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdateAt().isAfter(updatedAt)).toList();
    }

    @Override
    public Mono<HechoDTO> buscarHechoPorId(Long idHecho) {
        return Mono.justOrEmpty(this.hechos.stream()
                .filter(h -> h.getIdHecho().equals(idHecho))
                .findFirst());
    }

    @Override
    public Mono<HechoDTO> guardar(HechoDTO hecho) {
        this.hechos.add(hecho); //implementacion momentanea hasta que haya una base de datos persistente
        return Mono.just(hecho);
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> generarSolicitud(SolicitudDeModificacionDTO solicitudHecho){
        solicitudHechos.add(solicitudHecho);
        return Mono.just(solicitudHecho);
    }

    @Override
    public Boolean esAdministrador(Long idAdministrador) {
        return true; // Ya que no tenemos persistencia de usuario todavia ni forma de verificar qeu tipos de usuario son
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> buscarSolisitudPorId(Long idSolicitud){
        return Mono.justOrEmpty(this.solicitudHechos.stream() //implementacion momentanea hasta que haya una base de datos persistente
                .filter(s -> s.getIdModificacion() == idSolicitud)
                .findFirst());
    }

    @Override
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudes() {
        return Flux.fromIterable(this.solicitudHechos);
    }

    @Override
    public void actualizarHecho(HechoDTO hechoActualizado) {
        for (int i = 0; i < hechos.size(); i++) {
            if (hechos.get(i).getIdHecho().equals(hechoActualizado.getIdHecho())) {
                hechos.set(i, hechoActualizado); // Sobreescribo el hecho
            }
        }
    }

    @Override
    public Boolean esValidaLaSolicitud(Long idSolicitud) {
        for (SolicitudDeModificacionDTO solicitud : solicitudHechos) {
            if (solicitud.getIdModificacion().equals(idSolicitud)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Boolean existeUnHechoConId(Long idHecho) {
        for (SolicitudDeModificacionDTO solicitud : solicitudHechos) {
            if (solicitud.getIdHecho().equals(idHecho)) {
                return true;
            }
        }
        return false;
    }


}