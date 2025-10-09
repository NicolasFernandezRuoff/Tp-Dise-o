package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.service.*;
import ar.edu.utn.frba.dds.metaMapa.service.impl.ColeccionesService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class FrontController {

    private final IColeccionesService coleccionesService;
    private final IHechoService hechosService;
    private final ICategoriaService categoriaService;
    private final ISolicitudesService solicitudesService;
    private final IFuenteService fuenteService;


    // Menu principla Incompleto por agregador
    @GetMapping("/")
    public Mono<String> home(Model model) {
        return coleccionesService.obtenerColecciones()
                .collectList() // juntamos el Flux en una lista para pasarlo al modelo
                .doOnNext(colecciones -> {
                    model.addAttribute("colecciones", colecciones);
                    if (!colecciones.isEmpty()) {
                        model.addAttribute("coleccionDestacada", colecciones.get(0));
                    }
                })
                .then(Mono.just("homePage"));
    }

    //======================================
    // Adminsitrador
    //=====================================

    @GetMapping("/administrador")
    public String administrador() {
        return "administrador";
    }

    @PostMapping(value = "/crearFuente", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<String> crearFuente(
            @ModelAttribute FuenteDTO fuenteDTO,
            @RequestPart(name = "archivo", required = false) FilePart archivo
    ){
        System.out.println("Fuentes" + fuenteDTO);
        System.out.println("Archivo" + archivo);
        this.fuenteService.crearFuente(fuenteDTO, archivo);

        return fuenteService.crearFuente(fuenteDTO, archivo)
                .then(Mono.just("redirect:/administrador"));
    }

    @GetMapping("/solicitudes/pendientes")
    public String SolicitudesPendientes() {
        return "SolicitudesPendientes";
    }

    @GetMapping("/solicitudes/eliminacion")
    public Mono<String> SolicitudesEliminacion(Model model) {
//        return solicitudesService.obtenerSolicitudesEliminacion()
//                .collectList()
//                .doOnNext(colecciones -> {
//                    model.addAttribute("colecciones", solicitudesEliminadas);
//                })
//                .then(Mono.just("SolicitudesEliminadas"));
        return Mono.just("SolicitudesEliminacion");
    }


    //============================
    // Noc si hay que hacer algo siento que esta mas de facha que otra cosa
    //=============================
    @GetMapping("/coleccion")
    public String coleccion() {
        return "coleccion";
    }



    //=================================
    // CARGA DE HECHOS
    //================================
    // Muestra la vista al usuario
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
    @PostMapping("/hechos")
    public Mono<String> registrarNuevoHecho(
            @ModelAttribute HechoInputDTO hechoInputDTO,
            @RequestPart("imagenes") Flux<FilePart> fotos
    ) {
        return hechosService.guardarHecho(hechoInputDTO, fotos)
                .then(Mono.just("redirect:/hechos")); // Falta agregar el id pero para eso neceisto de agregador
    }






    @GetMapping("/contactenos")
    public String contactenos() {
        return "contactenos";
    }
    @GetMapping("/mapa")
    public String mapa() {
        return "mapa";
    }
    @GetMapping("/hechosPorColeccion")
    public String hechosPorColeccion() {
        return "hechosPorColeccion";
    }
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
