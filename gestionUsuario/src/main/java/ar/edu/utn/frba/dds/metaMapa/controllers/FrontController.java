package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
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
                .collectList()
                .doOnNext(colecciones -> {
                    model.addAttribute("colecciones", colecciones);

                    if (!colecciones.isEmpty()) {
                        // Buscar la primera colección que SÍ tenga imagen
                        ColeccionDTO destacada = colecciones.stream()
                                .filter(c -> c.getImagen() != null && !c.getImagen().isEmpty())
                                .findFirst()
                                .orElse(colecciones.get(0)); // si ninguna tiene imagen, uso la primera

                        model.addAttribute("coleccionDestacada", destacada);


                        System.out.println("Imagen destacada: " + destacada.getImagen());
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
        this.fuenteService.crearFuente(fuenteDTO, archivo);

        return fuenteService.crearFuente(fuenteDTO, archivo)
                .then(Mono.just("redirect:/administrador"));
    }


    @GetMapping("/solicitudes/pendientes")
    public Mono<String> mostrarPaginaDeSolicitudes(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            Model model
    ) {
        return solicitudesService.obtenerSolicitudesPendientes()
                .collectList()
                .flatMap(listaCompleta -> {
                    model.addAttribute("SolicitudesModificacion", listaCompleta);
                    if (idSeleccionado != null) {
                        return solicitudesService.buscarSolicitudPorId(idSeleccionado)
                                .doOnSuccess(solicitud -> {
                                    model.addAttribute("solicitudSeleccionada", solicitud);
                                })
                                .thenReturn("SolicitudesPendientes");
                    } else {
                        model.addAttribute("solicitudSeleccionada", null);
                        return Mono.just("SolicitudesPendientes");
                    }
                });
    }

    @PostMapping("/solicitudesPendientes/{idSolicitud}/aprobar")
    public Mono<String> aprobarSolicitudPendiente(@PathVariable Long idSolicitud) {
        return solicitudesService.aprobarSolicitudPendiente(1L, idSolicitud, 1L)
                .then(Mono.just("redirect:/solicitudes/pendientes"));
    }

    @PostMapping("/solicitudesPendientes/{idSolicitud}/rechazar")
    public Mono<String> rechazarSolicitudPendiente(@PathVariable Long idSolicitud) {
        return solicitudesService.rechazarSolicitudPendiente(1L, idSolicitud, 1L)
                .then(Mono.just("redirect:/solicitudes/pendientes"));
    }




    @GetMapping("/solicitudes/eliminacion")
    public Mono<String> solicitudesEliminacion(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            Model model
    ) {
        return solicitudesService.obtenerSolicitudesEliminacion()
                .collectList()
                .flatMap(listaCompleta -> {
                    model.addAttribute("SolicitudesEliminacion", listaCompleta);

                    if (idSeleccionado != null) {
                        return solicitudesService.buscarSolicitudPorIdEliminacion(idSeleccionado)
                                .doOnSuccess(solicitud -> {
                                    System.out.println("Solicitud seleccionada: " + solicitud);
                                    model.addAttribute("solicitudSeleccionadaEliminacion", solicitud);
                                })
                                .thenReturn("SolicitudesEliminadas");
                    } else {
                        model.addAttribute("solicitudSeleccionadaEliminacion", null);
                        return Mono.just("SolicitudesEliminadas");
                    }
                })
                .doOnError(error -> {
                    System.err.println("Error obteniendo solicitudes de eliminación: " + error.getMessage());
                });
    }

    @PostMapping("/solicitudesEliminacion/{idSolicitud}/aprobar")
    public Mono<String> aprobarSolicitudEliminacion(@PathVariable Long idSolicitud) {
        return solicitudesService.aprobarSolicitudEliminacion(idSolicitud)
                .then(Mono.just("redirect:/solicitudes/eliminacion"));
    }

    @PostMapping("/solicitudesEliminacion/{idSolicitud}/rechazar")
    public Mono<String> rechazarSolicituEliminacion(@PathVariable Long idSolicitud) {
        return solicitudesService.rechazarSolicitudEliminacion(idSolicitud)
                .then(Mono.just("redirect:/solicitudes/eliminacion"));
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
