package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.service.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.IColeccionesService;
import ar.edu.utn.frba.dds.metaMapa.service.IFuenteService;
import ar.edu.utn.frba.dds.metaMapa.service.IHechoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Controller
@RequestMapping("/hechos")
@RequiredArgsConstructor
public class HechosController {

    private final IColeccionesService coleccionesService;
    private final IHechoService hechosService;
    private final ICategoriaService categoriaService;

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

    // Se encarga de orquestar todos los llamados de guarda hechos y de redirigir al usuario
    @PostMapping("")
    public Mono<String> registrarNuevoHecho(
            @ModelAttribute HechoInputDTO hechoInputDTO,
            @RequestPart("imagenes") Flux<FilePart> fotos
    ) {
        return hechosService.guardarHecho(hechoInputDTO, fotos)
                .then(Mono.just("redirect:/hechos")); // Falta agregar el id pero para eso neceisto de agregador
    }
}
