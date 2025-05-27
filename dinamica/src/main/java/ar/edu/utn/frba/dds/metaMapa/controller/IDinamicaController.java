package ar.edu.utn.frba.dds.metaMapa.controller;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;


public interface IDinamicaController {
    Flux<HechoDTO> obtenerHechos(String updateAt);
    Mono<HechoDTO> obtenerHechosPorId(Long idHechos);
    Mono<HechoDTO> crearHecho(HechoInputDTO hecho, Flux<FilePart> imagenes);
    Mono<SolicitudDTO> crearSolicitud(SolicitudDTO solicitud);
    Flux<SolicitudDTO> obtenerSolicitudes(Long idAdministrador);
    Mono<SolicitudDTO> obtenerSolicitudPorId(Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDTO> aceptarSolicitudes(Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDTO> rechazarSolicitudes(Long idSolicitud, Long idAdministrador);
    Mono<SolicitudDTO> aceptarSolicitudesConSugerencia(Long idSolicitud, Long idAdministrador, SolicitudDTO solicitudSugerida);
}