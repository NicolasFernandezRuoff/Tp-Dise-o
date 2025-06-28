package ar.edu.utn.frba.dds.metaMapa.controller;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.hechoInputDTO.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.SolicitudDeModificacionDTO;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


public interface IDinamicaController {
    Flux<HechoDTO> obtenerHechos(String updateAt);
    Mono<HechoDTO> obtenerHechosPorId(Long idHechos);
    Mono<HechoDTO> crearHecho(HechoInputDTO hecho, Flux<FilePart> imagenes);
    Mono<SolicitudDeModificacionDTO> crearSolicitud(SolicitudDeModificacionDTO solicitud);
    Flux<SolicitudDeModificacionDTO> obtenerSolicitudes(Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> obtenerSolicitudPorId(Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> aceptarSolicitudes(Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> rechazarSolicitudes(Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> aceptarSolicitudesConSugerencia(Long idSolicitud, Long idAdministrador, SolicitudDeModificacionDTO solicitudSugerida);
    Mono<HechoDTO> eliminarHecho(Long idFuente, Long idHecho);
}