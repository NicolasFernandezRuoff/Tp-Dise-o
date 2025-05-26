package ar.edu.utn.frba.dds.metamapa.Models.Repository;

import ar.edu.utn.frba.dds.metamapa.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.SolicitudDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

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


