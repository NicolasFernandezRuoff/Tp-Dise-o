package ar.edu.utn.frba.dds.metaMapa.services;


import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.contribuyentes.Contribuyente;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterOutputDTO;

import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.SolicitudDeModificacionDTO;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.List;


public interface IDinamicaService {
    Flux<SolicitudDeModificacionDTO> obtenerSolicitudesModificacionGestionadasPor(Long idAdmin);
    Flux<HechoDTO> obtenerHechos(LocalDateTime fechaActualizacion);
    Flux<HechoDTO> obtenerHechosPorContribuyente(Long idContribuyente, LocalDateTime fechaActualizacion);
    Mono<HechoDTO> cargarHecho(HechoInputDTO hecho, List<FilePart> imagenes);
    Mono<HechoDTO> obtenerHechosPorId(Long idHechos);
    Mono<HechoDTO> actualizarHecho(Long idHecho, HechoInputDTO hecho, List<FilePart> imagenes);
    Mono<HechoDTO> eliminarHecho(Long idHecho);

    Flux<SolicitudDeModificacionDTO> obtenerSolicitudes();
    Flux<SolicitudDeModificacionDTO> obtenerSolicitudesPorContribuyente(Long idContribuyente);
    Mono<SolicitudDeModificacionDTO> obtenerSolicitudesPorId(Long idAdministrador, Long idsolicitud);
    Mono<SolicitudDeModificacionDTO> obtenerSolicitudesPorIdParaContribuyente(Long idContribuyente, Long idsolicitud);
    Mono<SolicitudDeModificacionDTO> aceptarSolicitudes(Long idAdministrador, Long idSolicitud);
    Mono<SolicitudDeModificacionDTO> rechazarSolicitudes(Long idAdministrador, Long idSolicitud);
    Mono<SolicitudDeModificacionDTO> aceptarSolicitudesConSugerencia(Long idAdministrador, Long idSolicitud, SolicitudDeModificacionDTO solicitudSugerida);
    Mono<SolicitudDeModificacionDTO> generarSolicitud(SolicitudDeModificacionDTO solicitud, Long idAdmin);

    Mono<Contribuyente> crearContribuyente(ContribuyenteDTO contribuyenteDTO);
    Contribuyente obtenerContribuyentePorId(Long idContribuyente);
    Contribuyente obtenerContribuyentePorEmail(String email);
    UserRegisterOutputDTO obtenerUsuarioDesdeAuthSSO(String email);
}