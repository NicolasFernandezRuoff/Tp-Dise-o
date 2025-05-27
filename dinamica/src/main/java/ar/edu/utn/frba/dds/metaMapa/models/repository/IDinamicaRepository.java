package ar.edu.utn.frba.dds.metaMapa.models.repository;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface IDinamicaRepository {

    Flux<HechoDTO> BuscarHechos(LocalDateTime lastUpdate);
    Mono<HechoDTO> buscarHechoPorId(Long id);
    Mono<HechoDTO> guardar(HechoDTO hecho);
    Mono<SolicitudDTO> generarSolicitud(SolicitudDTO Solicitudhecho);
    Boolean esAdministrador(Long idAdministrador);
    Mono<SolicitudDTO> buscarSolisitudPorId(Long idSolicitud);
    Flux<SolicitudDTO> obtenerSolicitudes();
    void actualizarHecho(HechoDTO hechoActualizado);
    Boolean esValidaLaSolicitud(Long idSolicitud);
    Boolean existeUnHechoConId(Long idHecho);
}


