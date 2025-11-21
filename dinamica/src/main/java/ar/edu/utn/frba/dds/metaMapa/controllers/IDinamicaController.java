package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.SolicitudDeModificacionDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.core.Authentication;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


public interface IDinamicaController {
    Flux<HechoDTO> obtenerHechos(Long idFuente, String updateAt, org.springframework.security.core.Authentication authentication);
    Mono<HechoDTO> obtenerHechosPorId(Long idFuente,Long idHechos);
    Mono<HechoDTO> crearHecho(Long idFuente, String hechoJson, Flux<FilePart> imagenes, Authentication authentication) throws JsonProcessingException;
    Mono<HechoDTO> actualizarHecho(Long idFuente, Long idHecho, String hechoJson, Flux<FilePart> imagenes) throws JsonProcessingException;
    Mono<SolicitudDeModificacionDTO> crearSolicitud(Long idFuente, SolicitudDeModificacionDTO solicitud);
    Flux<SolicitudDeModificacionDTO> obtenerSolicitudes(Long idFuente,Long idAdministrador);
    Flux<SolicitudDeModificacionDTO> obtenerSolicitudesPorContribuyente(Long idFuente, Long idContribuyente);
    Mono<SolicitudDeModificacionDTO> obtenerSolicitudPorId(Long idFuente,Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> obtenerSolicitudPorIdParaContribuyente(Long idFuente, Long idSolicitud, Long idContribuyente);
    Mono<SolicitudDeModificacionDTO> aceptarSolicitudes(Long idFuente,Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> rechazarSolicitudes(Long idFuente,Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> aceptarSolicitudesConSugerencia(Long idFuente,Long idSolicitud, Long idAdministrador, SolicitudDeModificacionDTO solicitudSugerida);
    Mono<HechoDTO> eliminarHecho(Long idFuente, Long idHecho);
    Mono<ContribuyenteDTO> crearUsuario(ContribuyenteDTO contribuyente);
    Mono<ContribuyenteDTO> obtenerContribuyentePorId (Long idContribuyente);
    Mono<ContribuyenteDTO> obtenerContribuyentePorEmail (String email);
}
