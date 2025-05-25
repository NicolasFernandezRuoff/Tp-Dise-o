package ar.edu.utn.frba.dds.metamapa.Controller;


import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.Service.IDinamicaSevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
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


    //@PostMapping("/hechos")
    @PostMapping(value = "/hechos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<HechoOutputDTO> crearHecho(
            @RequestPart("hecho") HechoInputDTO hecho,
            @RequestPart(value = "file", required = false) Mono<FilePart> imagenes // para cargar imagenes de forma dinamica
    ){
        System.out.println("Entro a la funcion de /hechos");
        //return this.dinamicaService.cargarHecho(hecho, imagenes);

        return imagenes
                .doOnSubscribe(sub -> System.out.println("📦 Subscribed to imagenes"))
                .doOnNext(imagen -> {
                    System.out.println("🖼 Imagen recibida: " + imagen.filename());
                    imagen.headers().forEach((key, value) -> {
                        System.out.println("Header: " + key + " -> " + value);
                    });
                })
                .flatMap(imagen -> {
                    System.out.println("📤 Enviando imagen a servicio");
                    return this.dinamicaService.cargarHecho(hecho, imagen);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    System.out.println("🚫 No se recibió imagen. Llamando a cargarHecho con null.");
                    return this.dinamicaService.cargarHecho(hecho, null);
                }));
    }
}
