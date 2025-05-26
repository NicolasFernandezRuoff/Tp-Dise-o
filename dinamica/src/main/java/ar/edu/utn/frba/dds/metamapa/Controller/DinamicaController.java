package ar.edu.utn.frba.dds.metamapa.Controller;


import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.SolicitudDTO;
import ar.edu.utn.frba.dds.metamapa.Service.IDinamicaSevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/dinamica")
public class DinamicaController {

    @Autowired
    private IDinamicaSevice dinamicaService;


    @GetMapping("/hechos")
    public Mono<List<HechoOutputDTO>> obtenerHechos(
            @RequestParam(name = "lastUpdate", required = false) String updateAt
            ){
        LocalDateTime fechaActualizacion = null;
        if (updateAt != null) {
            fechaActualizacion = LocalDateTime.parse(updateAt);
        }
        return this.dinamicaService.obtenerHechos(fechaActualizacion);
    }

    @GetMapping("/hechos/{idHechos}")
    public Mono<HechoOutputDTO> obtenerHechosPorId(
            @PathVariable Integer idHechos
            ){
        return this.dinamicaService.obtenerHechosPorId(idHechos);
    }


    @PostMapping(value = "/hechos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<HechoOutputDTO> crearHecho(
            @RequestPart("hecho") HechoInputDTO hecho,
            @RequestPart(value = "file", required = false) Flux<FilePart> imagenes // para cargar imagenes de forma dinamica
    ){
        return imagenes
                .collectList() // juntamos todas las imágenes en una lista
                .flatMap(listaImagenes -> { // Caso hay umagnes
                    return this.dinamicaService.cargarHecho(hecho, listaImagenes);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    return this.dinamicaService.cargarHecho(hecho, null);
                }));
    }

    @PostMapping( "/solicitudes")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDTO> crearSolicitud(
            @RequestBody SolicitudDTO solicitud
    ){
        return this.dinamicaService.generarSolicitud(solicitud);
    }

    @GetMapping("/solicitudes")
    public Mono<List<SolicitudDTO>> obtenerSolicitudes(
            @RequestParam Integer idAdministrador
    ){
        return this.dinamicaService.obtenerSolicitudes(idAdministrador);
    }


    @GetMapping("/solicitudes/{idsolicitud}")
    public Mono<SolicitudDTO> obtenerSolicitudPorId(
            @PathVariable Integer idsolicitud,
            @RequestParam Integer idAdministrador
    ){
        return this.dinamicaService.obtenerSolicitudesPorId(idAdministrador, idsolicitud);
    }


    @PostMapping("/solicitudes/aceptar/{idSolicitud}")
    public Mono<SolicitudDTO> aceptarSolicitudes(
            @PathVariable Integer idSolicitud,
            @RequestParam Integer idAdministrador
    ){
        return this.dinamicaService.aceptarSolicitudes(idAdministrador, idSolicitud);
    }

    @PostMapping("/solicitudes/rechazar/{idSolicitud}")
    public Mono<SolicitudDTO> rechazarSolicitudes(
            @PathVariable Integer idSolicitud,
            @RequestParam Integer idAdministrador
    ){
        return this.dinamicaService.rechazarSolicitudes(idAdministrador, idSolicitud);
    }

    @PostMapping("/solicitudes/aceptar-con-sugerencia/{idSolicitud}")
    public Mono<SolicitudDTO> aceptarSolicitudesConSugerencia(
            @PathVariable Integer idSolicitud,
            @RequestParam Integer idAdministrador,
            @RequestBody SolicitudDTO solicitudSugerida
    ){
        return this.dinamicaService.aceptarSolicitudesConSugerencia(idAdministrador, idSolicitud, solicitudSugerida);
    }



}