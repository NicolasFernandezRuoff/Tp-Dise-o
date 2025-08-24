package ar.edu.utn.frba.dds.metaMapa.service;


import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoDTO;


import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.SolicitudDeModificacionDTO;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.List;


public interface IDinamicaService {

    Flux<HechoDTO> obtenerHechos(LocalDateTime fechaActualizacion);
    Mono<HechoDTO> cargarHecho(HechoInputDTO hecho, List<FilePart> imagenes);
    Mono<HechoDTO> obtenerHechosPorId(Long idHechos);
    Mono<SolicitudDeModificacionDTO> generarSolicitud(SolicitudDeModificacionDTO solicitud);



    Flux<SolicitudDeModificacionDTO> obtenerSolicitudes(Long idAdministrador);
    Mono<SolicitudDeModificacionDTO> obtenerSolicitudesPorId(Long idAdministrador, Long idsolicitud);
    Mono<SolicitudDeModificacionDTO> aceptarSolicitudes(Long idAdministrador, Long idSolicitud);
    Mono<SolicitudDeModificacionDTO> rechazarSolicitudes(Long idAdministrador, Long idSolicitud);
    Mono<SolicitudDeModificacionDTO> aceptarSolicitudesConSugerencia(Long idAdministrador, Long idSolicitud, SolicitudDeModificacionDTO solicitudSugerida);
    Mono<HechoDTO> eliminarHecho(Long idHecho);
    Mono<Void> pushBaseFuente(Long baseUrl);
}

