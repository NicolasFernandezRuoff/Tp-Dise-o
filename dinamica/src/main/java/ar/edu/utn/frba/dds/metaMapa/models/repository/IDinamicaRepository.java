package ar.edu.utn.frba.dds.metaMapa.models.repository;

import ar.edu.utn.frba.dds.metaMapa.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface IDinamicaRepository {

    Flux<HechoOutputDTO> BuscarHechos(LocalDateTime lastUpdate);
    Mono<HechoOutputDTO> buscarHechoPorId(Integer id);
    Mono<HechoOutputDTO> guardar(HechoOutputDTO hecho);
    Mono<SolicitudDTO> generarSolicitud(SolicitudDTO Solicitudhecho);
    Boolean esAdministrador(Integer idAdministrador);
    Mono<SolicitudDTO> buscarSolisitudPorId(Integer idSolicitud);
    Flux<SolicitudDTO> obtenerSolicitudes();
    void actualizarHecho(HechoOutputDTO hechoActualizado);
    Boolean esValidaLaSolicitud(Integer idSolicitud);
    Boolean existeUnHechoConId(Integer idHecho);
}


