package ar.edu.utn.frba.dds.metaMapa.models.repository;

import ar.edu.utn.frba.dds.metaMapa.dtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface IDinamicaRepository {

    Flux<Hecho> BuscarHechos(LocalDateTime lastUpdate);
    Mono<Hecho> buscarHechoPorId(Long id);
    Mono<Hecho> guardar(Hecho hecho);
    Mono<Void> generarSolicitud(SolicitudDeModificacion Solicitudhecho);
    Boolean esAdministrador(Long idAdministrador);
    Mono<SolicitudDeModificacion> buscarSolicitudPorId(Long idSolicitud);
    Flux<SolicitudDeModificacion> obtenerSolicitudes();
    void actualizarHecho(Hecho hechoActualizado);
    Boolean esValidaLaSolicitud(Long idSolicitud);
    Boolean existeUnHechoConId(Long idHecho);
    Mono<Hecho> marcarComoEliminado(Long idHecho);
}


