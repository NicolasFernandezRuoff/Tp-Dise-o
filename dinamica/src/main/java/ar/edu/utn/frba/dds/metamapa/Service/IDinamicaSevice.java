package ar.edu.utn.frba.dds.metamapa.Service;


import ar.edu.utn.frba.dds.metamapa.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.SolicitudDTO;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;


public interface IDinamicaSevice {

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

