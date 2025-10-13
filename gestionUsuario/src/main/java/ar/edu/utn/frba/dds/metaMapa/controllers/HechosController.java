package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;


@Controller
@RequestMapping("/hechos")
@RequiredArgsConstructor
public class HechosController {

    private final IColeccionesService coleccionesService;
    private final IHechoService hechosService;
    private final ICategoriaService categoriaService;
    private final IContribuyenteService contribuyenteService;

    @GetMapping("/cargaDeHechos")
    public Mono<String> mostrarFormularioCarga(Model model) {
        return categoriaService.obtenerCategorias()
                .collectList() // juntamos todas las categorías
                .flatMap(categorias -> {
                    model.addAttribute("categorias", categorias);

                    return coleccionesService.obtenerColecciones()
                            .collectList()
                            .flatMap(colecciones -> {
                                model.addAttribute("colecciones", colecciones);
                                return Mono.just("cargaDeHechos");
                            });
                });
    }

//    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    public ResponseEntity<String> registrarNuevoHecho(
//            @ModelAttribute HechoInputDTO hechoInputDTO,
//            @RequestParam("imagenes") List<MultipartFile> fotos,
//            Authentication authentication
//    ) {
//        Long idUsuario = 1L;
//        System.out.println("Hecho DTO recibido: " + hechoInputDTO);
//        System.out.println("Cantidad de fotos: " + fotos.size());
//
//        hechosService.guardarHecho(hechoInputDTO, fotos, idUsuario).subscribe();
//        return ResponseEntity.ok("Hecho registrado correctamente");
//    }
//
    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> registrarNuevoHecho(
            @ModelAttribute HechoInputDTO hechoInputDTO,
            @RequestParam("imagenes") List<MultipartFile> fotos,
            Authentication authentication
    ) {
        Mono<Void> guardarHechoMono;
        try {
            if (authentication != null && authentication.getName() != null) {

                guardarHechoMono = contribuyenteService.obtenerContribuyentePorEmail(authentication.getName())
                        .flatMap(contribuyenteDTO -> {
                            return hechosService.guardarHecho(hechoInputDTO, fotos, contribuyenteDTO.getIdContribuyente());
                        })
                        .then();
            } else {
                guardarHechoMono = hechosService.guardarHecho(hechoInputDTO, fotos, null).then();
            }

            guardarHechoMono.block();
            return ResponseEntity.ok("Hecho registrado correctamente"); // Va a ser una redireccion esto

        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al registrar hecho: " + ex.getMessage());
        }
    }
}