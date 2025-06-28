package ar.edu.utn.frba.dds.metaMapa.controller.impl;

import ar.edu.utn.frba.dds.metaMapa.controller.IDinamicaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.hechoInputDTO.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IDinamicaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/dinamicas")
public class DinamicaController implements IDinamicaController {

    @Autowired
    private IDinamicaService dinamicaService;

    @Override
    @GetMapping("/hechos")
    public Flux<HechoDTO> obtenerHechos(
            @RequestParam(name = "lastUpdate", required = false) String updateAt
    ){
        LocalDateTime fechaActualizacion = null;
        if (updateAt != null) {
            fechaActualizacion = LocalDateTime.parse(updateAt);
        }
        return this.dinamicaService.obtenerHechos(fechaActualizacion);
    }

    @Override
    @GetMapping("/hechos/{idHechos}")
    public Mono<HechoDTO> obtenerHechosPorId(
            @PathVariable Long idHechos
            ){
        return this.dinamicaService.obtenerHechosPorId(idHechos);
    }


    @Override
    @PostMapping(value = "/hechos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<HechoDTO> crearHecho(
            @RequestPart("hecho") HechoInputDTO hecho,
            @RequestPart(value = "file", required = false) Flux<FilePart> imagenes
    ) {

        if (imagenes == null) {
            return this.dinamicaService.cargarHecho(hecho, null);
        }

        return imagenes
                .collectList()
                .flatMap(lista -> this.dinamicaService.cargarHecho(hecho, lista));
    }

    @Override
    @PostMapping( "/solicitudes") //TODO comvertirlo a patch cuando haya base de datos (poder pasarlke parametro esfecificos)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDeModificacionDTO> crearSolicitud(
            @RequestBody SolicitudDeModificacionDTO solicitud
    ){
        return this.dinamicaService.generarSolicitud(solicitud);
    }

    @Override
    @GetMapping("/solicitudes")
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudes(
            @RequestParam Long idAdministrador
    ){
        return this.dinamicaService.obtenerSolicitudes(idAdministrador);
    }


    @Override
    @GetMapping("/solicitudes/{idsolicitud}")
    public Mono<SolicitudDeModificacionDTO> obtenerSolicitudPorId(
            @PathVariable Long idsolicitud,
            @RequestParam Long idAdministrador
    ){
        return this.dinamicaService.obtenerSolicitudesPorId(idAdministrador, idsolicitud);
    }

    @Override
    @PostMapping("/solicitudes/aceptacion/{idSolicitud}")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDeModificacionDTO> aceptarSolicitudes(
            @PathVariable Long idSolicitud,
            @RequestParam Long idAdministrador
    ){
        return this.dinamicaService.aceptarSolicitudes(idAdministrador, idSolicitud);
    }

    @Override
    @PostMapping("/solicitudes/rechazar/{idSolicitud}")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDeModificacionDTO> rechazarSolicitudes(
            @PathVariable Long idSolicitud,
            @RequestParam Long idAdministrador
    ){
        return this.dinamicaService.rechazarSolicitudes(idAdministrador, idSolicitud);
    }

    @Override
    @PostMapping("/solicitudes/sugerencia/{idSolicitud}")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDeModificacionDTO> aceptarSolicitudesConSugerencia(
            @PathVariable Long idSolicitud,
            @RequestParam Long idAdministrador,
            @RequestBody SolicitudDeModificacionDTO solicitudSugerida
    ){
        return this.dinamicaService.aceptarSolicitudesConSugerencia(idAdministrador, idSolicitud, solicitudSugerida);
    }

    @Override
    @PatchMapping("/{idFuetnte}/hechos/{idHecho}/eliminacion")
    public Mono<HechoDTO> eliminarHecho(
            @PathVariable Long idFuetnte,
            @PathVariable Long idHecho
    ){
        return this.dinamicaService.eliminarHecho(idHecho);
    }

}