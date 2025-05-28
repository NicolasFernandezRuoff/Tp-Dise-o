package ar.edu.utn.frba.dds.metaMapa.models.repository;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDeModificacionDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface IDinamicaRepository {

    Flux<HechoDTO> BuscarHechos(LocalDateTime lastUpdate);
    Mono<HechoDTO> buscarHechoPorId(Long id);
    Mono<HechoDTO> guardar(HechoDTO hecho);
    Mono<SolicitudDeModificacionDTO> generarSolicitud(SolicitudDeModificacionDTO Solicitudhecho);
    Boolean esAdministrador(Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> buscarSolisitudPorId(Long idSolicitud);
    Flux<SolicitudDeModificacionDTO> obtenerSolicitudes();
    void actualizarHecho(HechoDTO hechoActualizado);
    Boolean esValidaLaSolicitud(Long idSolicitud);
    Boolean existeUnHechoConId(Long idHecho);
}


