package ar.edu.utn.frba.dds.metaMapa.service;


import ar.edu.utn.frba.dds.metaMapa.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDTO;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.List;


public interface IDinamicaService {

    Flux<HechoOutputDTO> obtenerHechos(LocalDateTime fechaActualizacion);
    Mono<HechoOutputDTO> cargarHecho(HechoInputDTO hecho, List<FilePart> imagenes);
    Mono<HechoOutputDTO> obtenerHechosPorId(Integer idHechos);
    Mono<SolicitudDTO> generarSolicitud(SolicitudDTO solicitud);



    Flux<SolicitudDTO> obtenerSolicitudes(Integer idAdministrador);
    Mono<SolicitudDTO> obtenerSolicitudesPorId(Integer idAdministrador, Integer idsolicitud);
    Mono<SolicitudDTO> aceptarSolicitudes(Integer idAdministrador,Integer idSolicitud);
    Mono<SolicitudDTO> rechazarSolicitudes(Integer idAdministrador,Integer idSolicitud);
    Mono<SolicitudDTO> aceptarSolicitudesConSugerencia(Integer idAdministrador,Integer idSolicitud, SolicitudDTO solicitudSugerida);
}

