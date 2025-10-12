package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.*;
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
    private final IUsuariosService usuariosService;


    // Menu principla Incompleto por agregador
    @GetMapping("/")
    public Mono<String> home(@RequestParam(name = "startIndex", defaultValue = "0") int startIndex,
                             Model model) {
        int pageSize = 4; // !cantidad de colecciones por página!

        return coleccionesService.obtenerColecciones()
                .collectList()
                .doOnNext(colecciones -> {
                    int total = colecciones.size();
                    int fromIndex = Math.max(0, startIndex);
                    int toIndex = Math.min(fromIndex + pageSize, total);

                    List<ColeccionDTO> pagina = colecciones.subList(fromIndex, toIndex);

                    model.addAttribute("colecciones", pagina);
                    model.addAttribute("startIndex", fromIndex);
                    model.addAttribute("hasPrevious", fromIndex > 0);
                    model.addAttribute("hasNext", toIndex < total);

                    if (!colecciones.isEmpty()) {
                        ColeccionDTO destacada = colecciones.stream()
                                .filter(c -> c.getImagen() != null && !c.getImagen().isEmpty())
                                .findFirst()
                                .orElse(colecciones.get(0));

                        model.addAttribute("coleccionDestacada", destacada);
                    }
                })
                .then(Mono.just("homePage"));
    }

    @GetMapping("/colecciones/{id}")
    public Mono<String> verColeccion(
            @PathVariable Long id,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) String latitud,
            @RequestParam(required = false) String longitud,
            Model model) {

        FiltrosDTO filtros = new FiltrosDTO();
        filtros.setCategoria(categoria);
        filtros.setTitulo(titulo);
        filtros.setFechaInicio(fechaInicio);
        filtros.setFechaFin(fechaFin);
        filtros.setLatitud(latitud);
        filtros.setLongitud(longitud);

        return categoriaService.obtenerCategorias()
                .collectList()
                .flatMap(categorias ->
                        coleccionesService.obtenerColeccionPorIdConFiltro(id, filtros)
                                .doOnNext(coleccion -> {
                                    model.addAttribute("coleccion", coleccion);
                                    model.addAttribute("categorias", categorias);
                                    model.addAttribute("param", filtros);
                                })
                                .then(Mono.just("coleccion"))
                );
    }


    @GetMapping("/colecciones/{idColeccion}/hechos/{idHecho}")
    public Mono<String> verHecho(@PathVariable Long idColeccion, @PathVariable Long idHecho, Model model) {
        return null;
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


    //=================================
    // View a parte
    //================================

    @GetMapping("/contactenos")
    public String contactenos() {
        return "contactenos";
    }

    //=================================
    // Mapa
    //================================

    @GetMapping("/mapa")
    public String mapa() {
        return "mapa";
    }



    // SpringSegurity se encarga de bastantes cosas
    //=================================
    // login
    //================================
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/register")
    public Mono<String> registrarUsuario(
            @RequestParam String nombre,
            @RequestParam String apellido,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false, defaultValue = "false") boolean administrador,
            jakarta.servlet.http.HttpServletRequest request
    ) {
        ContribuyenteDTO nuevoUsuario = new ContribuyenteDTO();
        nuevoUsuario.setNombre(nombre);
        nuevoUsuario.setApellido(apellido);
        nuevoUsuario.setEmail(email);
        nuevoUsuario.setContraseña(password);

        System.out.println("nuevoUsuario" + nuevoUsuario);

        return this.usuariosService.crearUsuario(nuevoUsuario, administrador)
                .flatMap(usuarioCreado -> {
                    try {
                        request.login(usuarioCreado.getEmail(), password); // Liena para hgacer el login automatico
                        return Mono.just("redirect:/"); // te redirije a la homepegae
                    } catch (Exception e) {
                        return Mono.error(new RuntimeException("Error al iniciar sesión automáticamente", e));
                    }
                });
    }
}
