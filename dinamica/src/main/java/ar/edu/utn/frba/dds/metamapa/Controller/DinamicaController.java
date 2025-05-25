package ar.edu.utn.frba.dds.metamapa.Controller;


import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoOutputDTO;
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


    //@PostMapping("/hechos")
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

    @PostMapping("/hechos/solicitud")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<HechoOutputDTO> solicitarCambio(
            @RequestBody HechoInputDTO hecho
    ){
        //return this.dinamicaService.generarSolicitud(hecho);
        return Mono.empty();
    }
}
