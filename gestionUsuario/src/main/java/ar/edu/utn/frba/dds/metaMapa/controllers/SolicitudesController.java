package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IContribuyenteService;
import ar.edu.utn.frba.dds.metaMapa.service.ISolicitudesService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequestMapping("/solicitudes")
@RequiredArgsConstructor
public class SolicitudesController {
    private final IContribuyenteService contribuyenteService;
    private final ISolicitudesService solicitudesService;

    @GetMapping("/pendientes")
    public Mono<String> mostrarPaginaDeSolicitudes(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            Model model,
            Authentication authentication
    ) {
        if (authentication != null && authentication.getName() != null) {
            return contribuyenteService.obtenerContribuyentePorEmail(authentication.getName())
                    .flatMap(contribuyenteDTO ->
                            solicitudesService.obtenerSolicitudesPendientes(contribuyenteDTO.getIdContribuyente())
                                    .collectList()
                                    .flatMap(listaCompleta -> {
                                        model.addAttribute("SolicitudesModificacion", listaCompleta);
                                        System.out.println("SolicitudesModificacion: " + listaCompleta);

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
                                    })
                    );
        }

        // Si no hay autenticación
        return Mono.just("redirect:/error/403");
    }

    // Tengo que hacer esto ya que dinamica certifica las solicitudes segun el contribuyente
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/solicitudesPendientes/{idSolicitud}/aprobar")
    public Mono<String> aprobarSolicitudPendiente(@PathVariable Long idSolicitud, Authentication authentication) {
        return contribuyenteService.obtenerContribuyentePorEmail(authentication.getName())
                .flatMap(contribuyenteDTO -> {
                    return solicitudesService.aprobarSolicitudPendiente(
                            1L,
                            idSolicitud,
                            contribuyenteDTO.getIdContribuyente()

                    );
                })
                .then(Mono.just("redirect:/solicitudes/pendientes"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/solicitudesPendientes/{idSolicitud}/rechazar")
    public Mono<String> rechazarSolicitudPendiente(@PathVariable Long idSolicitud, Authentication authentication) {
        return contribuyenteService.obtenerContribuyentePorEmail(authentication.getName())
                .flatMap(contribuyenteDTO -> {
                    return solicitudesService.rechazarSolicitudPendiente(
                            1L,
                            idSolicitud,
                            contribuyenteDTO.getIdContribuyente()

                    );
                })
                .then(Mono.just("redirect:/solicitudes/pendientes"));
    }

    @GetMapping("/eliminacion")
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

    @PostMapping("/eliminacion")
    public Mono<String> crearSolicitudEliminacion(@ModelAttribute SolicitudDeEliminacionDTO solicitudDTO,
                                                Authentication authentication) {
        return contribuyenteService.obtenerContribuyentePorEmail(authentication.getName())
                .flatMap(c -> {
                    SolicitudDeEliminacionDTO soliFinal = SolicitudDeEliminacionDTO.builder()
                            .idContribuyente(c.getIdContribuyente())
                            .idHecho(solicitudDTO.getIdHecho())
                            .motivoDeEliminacion(solicitudDTO.getMotivoDeEliminacion())
                            .build();
                    return this.solicitudesService.crearSolicitudEliminacion(soliFinal);
                })
                .then(Mono.just("redirect:/")); // ToDo
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/solicitudesEliminacion/{idSolicitud}/aprobar")
    public Mono<String> aprobarSolicitudEliminacion(@PathVariable Long idSolicitud) {
        return solicitudesService.aprobarSolicitudEliminacion(idSolicitud)
                .then(Mono.just("redirect:/solicitudes/eliminacion"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/solicitudesEliminacion/{idSolicitud}/rechazar")
    public Mono<String> rechazarSolicitudEliminacion(@PathVariable Long idSolicitud) {
        return solicitudesService.rechazarSolicitudEliminacion(idSolicitud)
                .then(Mono.just("redirect:/solicitudes/eliminacion"));
    }

    /**
     * Vista "Mis Solicitudes" para Contribuyente
     * Muestra todas las solicitudes (modificación y eliminación) del contribuyente logueado
     */
    @GetMapping("/mis-solicitudes")
    public Mono<String> misSolicitudesContribuyente(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            @RequestParam(name = "tipo", required = false) String tipo,
            Model model,
            Authentication authentication
    ) {
        if (authentication != null && authentication.getName() != null) {
            return contribuyenteService.obtenerContribuyentePorEmail(authentication.getName())
                    .flatMap(contribuyenteDTO -> {
                        // Obtener solicitudes de modificación del contribuyente con manejo de errores
                        Mono<Void> solicitudesModificacion = solicitudesService
                                .obtenerSolicitudesPendientes(contribuyenteDTO.getIdContribuyente())
                                .collectList()
                                .doOnSuccess(lista -> {
                                    model.addAttribute("solicitudesModificacion", lista != null ? lista : List.of());
                                })
                                .onErrorResume(error -> {
                                    System.err.println("Error al obtener solicitudes de modificación: " + error.getMessage());
                                    model.addAttribute("solicitudesModificacion", List.of());
                                    return Mono.empty();
                                })
                                .then();

                        // Obtener solicitudes de eliminación del contribuyente con manejo de errores
                        Mono<Void> solicitudesEliminacion = solicitudesService
                                .obtenerSolicitudesEliminacion()
                                .filter(solicitud -> solicitud.getContribuyente() != null 
                                        && solicitud.getContribuyente().getIdContribuyente().equals(contribuyenteDTO.getIdContribuyente()))
                                .collectList()
                                .doOnSuccess(lista -> {
                                    model.addAttribute("solicitudesEliminacion", lista != null ? lista : List.of());
                                })
                                .onErrorResume(error -> {
                                    System.err.println("Error al obtener solicitudes de eliminación: " + error.getMessage());
                                    model.addAttribute("solicitudesEliminacion", List.of());
                                    return Mono.empty();
                                })
                                .then();

                        return Mono.when(solicitudesModificacion, solicitudesEliminacion)
                                .then(Mono.defer(() -> {
                                    if (idSeleccionado != null && tipo != null) {
                                        if ("modificacion".equals(tipo)) {
                                            return solicitudesService.buscarSolicitudPorId(idSeleccionado)
                                                    .doOnSuccess(solicitud -> {
                                                        model.addAttribute("solicitudSeleccionada", solicitud);
                                                        model.addAttribute("solicitudSeleccionadaElim", null);
                                                    })
                                                    .onErrorResume(error -> {
                                                        System.err.println("Error al buscar solicitud de modificación: " + error.getMessage());
                                                        model.addAttribute("solicitudSeleccionada", null);
                                                        model.addAttribute("solicitudSeleccionadaElim", null);
                                                        return Mono.empty();
                                                    })
                                                    .thenReturn("solicitudes/mis-solicitudes");
                                        } else if ("eliminacion".equals(tipo)) {
                                            return solicitudesService.buscarSolicitudPorIdEliminacion(idSeleccionado)
                                                    .doOnSuccess(solicitud -> {
                                                        model.addAttribute("solicitudSeleccionadaElim", solicitud);
                                                        model.addAttribute("solicitudSeleccionada", null);
                                                    })
                                                    .onErrorResume(error -> {
                                                        System.err.println("Error al buscar solicitud de eliminación: " + error.getMessage());
                                                        model.addAttribute("solicitudSeleccionadaElim", null);
                                                        model.addAttribute("solicitudSeleccionada", null);
                                                        return Mono.empty();
                                                    })
                                                    .thenReturn("solicitudes/mis-solicitudes");
                                        }
                                    }
                                    model.addAttribute("solicitudSeleccionada", null);
                                    model.addAttribute("solicitudSeleccionadaElim", null);
                                    return Mono.just("solicitudes/mis-solicitudes");
                                }));
                    })
                    .onErrorResume(error -> {
                        System.err.println("Error general en misSolicitudesContribuyente: " + error.getMessage());
                        // En caso de error, mostrar página vacía
                        model.addAttribute("solicitudesModificacion", List.of());
                        model.addAttribute("solicitudesEliminacion", List.of());
                        model.addAttribute("solicitudSeleccionada", null);
                        model.addAttribute("solicitudSeleccionadaElim", null);
                        return Mono.just("solicitudes/mis-solicitudes");
                    });
        }
        return Mono.just("redirect:/error/403");
    }

    /**
     * Vista "Mis Solicitudes" para Administrador
     * Muestra todas las solicitudes gestionadas por el administrador
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/administrador/mis-solicitudes")
    public Mono<String> misSolicitudesAdmin(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            @RequestParam(name = "tipo", required = false) String tipo,
            Model model,
            Authentication authentication
    ) {
        if (authentication != null && authentication.getName() != null) {
            return contribuyenteService.obtenerContribuyentePorEmail(authentication.getName())
                    .flatMap(contribuyenteDTO -> {
                        // Obtener todas las solicitudes de modificación con manejo de errores
                        Mono<Void> solicitudesModificacion = solicitudesService
                                .obtenerSolicitudesPendientes(contribuyenteDTO.getIdContribuyente())
                                .collectList()
                                .doOnSuccess(lista -> {
                                    model.addAttribute("solicitudesModificacion", lista != null ? lista : List.of());
                                })
                                .onErrorResume(error -> {
                                    System.err.println("Error al obtener solicitudes de modificación (admin): " + error.getMessage());
                                    model.addAttribute("solicitudesModificacion", List.of());
                                    return Mono.empty();
                                })
                                .then();

                        // Obtener todas las solicitudes de eliminación con manejo de errores
                        Mono<Void> solicitudesEliminacion = solicitudesService
                                .obtenerSolicitudesEliminacion()
                                .collectList()
                                .doOnSuccess(lista -> {
                                    model.addAttribute("solicitudesEliminacion", lista != null ? lista : List.of());
                                })
                                .onErrorResume(error -> {
                                    System.err.println("Error al obtener solicitudes de eliminación (admin): " + error.getMessage());
                                    model.addAttribute("solicitudesEliminacion", List.of());
                                    return Mono.empty();
                                })
                                .then();

                        return Mono.when(solicitudesModificacion, solicitudesEliminacion)
                                .then(Mono.defer(() -> {
                                    if (idSeleccionado != null && tipo != null) {
                                        if ("modificacion".equals(tipo)) {
                                            return solicitudesService.buscarSolicitudPorId(idSeleccionado)
                                                    .doOnSuccess(solicitud -> {
                                                        model.addAttribute("solicitudSeleccionada", solicitud);
                                                        model.addAttribute("solicitudSeleccionadaElim", null);
                                                    })
                                                    .onErrorResume(error -> {
                                                        System.err.println("Error al buscar solicitud de modificación (admin): " + error.getMessage());
                                                        model.addAttribute("solicitudSeleccionada", null);
                                                        model.addAttribute("solicitudSeleccionadaElim", null);
                                                        return Mono.empty();
                                                    })
                                                    .thenReturn("solicitudes/administrador/mis-solicitudes");
                                        } else if ("eliminacion".equals(tipo)) {
                                            return solicitudesService.buscarSolicitudPorIdEliminacion(idSeleccionado)
                                                    .doOnSuccess(solicitud -> {
                                                        model.addAttribute("solicitudSeleccionadaElim", solicitud);
                                                        model.addAttribute("solicitudSeleccionada", null);
                                                    })
                                                    .onErrorResume(error -> {
                                                        System.err.println("Error al buscar solicitud de eliminación (admin): " + error.getMessage());
                                                        model.addAttribute("solicitudSeleccionadaElim", null);
                                                        model.addAttribute("solicitudSeleccionada", null);
                                                        return Mono.empty();
                                                    })
                                                    .thenReturn("solicitudes/administrador/mis-solicitudes");
                                        }
                                    }
                                    model.addAttribute("solicitudSeleccionada", null);
                                    model.addAttribute("solicitudSeleccionadaElim", null);
                                    return Mono.just("misSolicitudesAdmin");
                                }));
                    })
                    .onErrorResume(error -> {
                        System.err.println("Error general en misSolicitudesAdmin: " + error.getMessage());
                        // En caso de error, mostrar página vacía
                        model.addAttribute("solicitudesModificacion", List.of());
                        model.addAttribute("solicitudesEliminacion", List.of());
                        model.addAttribute("solicitudSeleccionada", null);
                        model.addAttribute("solicitudSeleccionadaElim", null);
                        return Mono.just("misSolicitudesAdmin");
                    });
        }
        return Mono.just("redirect:/error/403");
    }
}
