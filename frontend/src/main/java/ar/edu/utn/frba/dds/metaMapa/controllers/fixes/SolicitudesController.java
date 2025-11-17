package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IContribuyenteService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ISolicitudesService;
import ar.edu.utn.frba.dds.metaMapa.utils.AuthenticationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/solicitudes")
@RequiredArgsConstructor
public class SolicitudesController {
    private final IContribuyenteService contribuyenteService;
    private final ISolicitudesService solicitudesService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/mis-solicitudes")
    public String misSolicitudesContribuyente(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            @RequestParam(name = "tipo", required = false) String tipo,
            Model model,
            Authentication authentication
    ) {
        if (authentication == null) {
            System.err.println("=== [SOLICITUDES CONTROLLER] Usuario no autenticado ===");
            return "redirect:/login";
        }
        
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            System.err.println("=== [SOLICITUDES CONTROLLER] No se pudo obtener email del token JWT ===");
            System.err.println("Principal type: " + (authentication.getPrincipal() != null ? authentication.getPrincipal().getClass().getName() : "null"));
            return "redirect:/login";
        }
        
        System.out.println("=== [SOLICITUDES CONTROLLER] Usuario autenticado. Email: " + email + " ===");

        try {
            var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
            if (contribuyenteDTO == null) {
                return "redirect:/login";
            }

            // Obtener solicitudes de modificación
            var solicitudesModificacion = solicitudesService
                    .obtenerSolicitudesPendientes(contribuyenteDTO.getIdContribuyente());
            model.addAttribute("solicitudesModificacion", solicitudesModificacion != null ? solicitudesModificacion : List.of());

            // Obtener solicitudes de eliminación y filtrar por contribuyente
            var todasSolicitudesEliminacion = solicitudesService.obtenerSolicitudesEliminacion();
            var solicitudesEliminacion = todasSolicitudesEliminacion != null 
                    ? todasSolicitudesEliminacion.stream()
                            .filter(solicitud -> solicitud.getIdContribuyente() != null 
                                    && solicitud.getIdContribuyente().equals(contribuyenteDTO.getIdContribuyente()))
                            .toList()
                    : List.of();
            model.addAttribute("solicitudesEliminacion", solicitudesEliminacion);

            // Si hay una solicitud seleccionada, cargarla
            if (idSeleccionado != null && tipo != null) {
                if ("modificacion".equals(tipo)) {
                    var solicitud = solicitudesService
                            .buscarSolicitudPorIdComoAdmin(idSeleccionado, contribuyenteDTO.getIdContribuyente());
                    model.addAttribute("solicitudSeleccionada", solicitud);
                    model.addAttribute("solicitudSeleccionadaElim", null);
                } else if ("eliminacion".equals(tipo)) {
                    var solicitud = solicitudesService.buscarSolicitudPorIdEliminacion(idSeleccionado);
                    model.addAttribute("solicitudSeleccionadaElim", solicitud);
                    model.addAttribute("solicitudSeleccionada", null);
                }
            } else {
                model.addAttribute("solicitudSeleccionada", null);
                model.addAttribute("solicitudSeleccionadaElim", null);
            }

            return "solicitudes/mis-solicitudes";
        } catch (Exception e) {
            System.err.println("Error al cargar mis solicitudes: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("solicitudesModificacion", List.of());
            model.addAttribute("solicitudesEliminacion", List.of());
            model.addAttribute("solicitudSeleccionada", null);
            model.addAttribute("solicitudSeleccionadaElim", null);
            return "solicitudes/mis-solicitudes";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/administrador/mis-solicitudes")
    public String misSolicitudesAdmin(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            @RequestParam(name = "tipo", required = false) String tipo,
            Model model,
            Authentication authentication
    ) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return "redirect:/error/403";
        }

        try {
            var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
            if (contribuyenteDTO == null) {
                return "redirect:/error/403";
            }

            // Obtener todas las solicitudes de modificación
            var solicitudesModificacion = solicitudesService
                    .obtenerTodasLasSolicitudes(contribuyenteDTO.getIdContribuyente());
            model.addAttribute("solicitudesModificacion", solicitudesModificacion != null ? solicitudesModificacion : List.of());

            // Obtener todas las solicitudes de eliminación
            var solicitudesEliminacion = solicitudesService.obtenerSolicitudesEliminacion();
            model.addAttribute("solicitudesEliminacion", solicitudesEliminacion != null ? solicitudesEliminacion : List.of());

            // Si hay una solicitud seleccionada, cargarla
            if (idSeleccionado != null && tipo != null) {
                if ("modificacion".equals(tipo)) {
                    var solicitud = solicitudesService
                            .buscarSolicitudPorIdComoAdmin(idSeleccionado, contribuyenteDTO.getIdContribuyente());
                    model.addAttribute("solicitudSeleccionada", solicitud);
                    model.addAttribute("solicitudSeleccionadaElim", null);
                } else if ("eliminacion".equals(tipo)) {
                    var solicitud = solicitudesService.buscarSolicitudPorIdEliminacion(idSeleccionado);
                    model.addAttribute("solicitudSeleccionadaElim", solicitud);
                    model.addAttribute("solicitudSeleccionada", null);
                }
            } else {
                model.addAttribute("solicitudSeleccionada", null);
                model.addAttribute("solicitudSeleccionadaElim", null);
            }

            return "solicitudes/administrador/mis-solicitudes";
        } catch (Exception e) {
            System.err.println("Error al cargar solicitudes de administrador: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("solicitudesModificacion", List.of());
            model.addAttribute("solicitudesEliminacion", List.of());
            model.addAttribute("solicitudSeleccionada", null);
            model.addAttribute("solicitudSeleccionadaElim", null);
            return "solicitudes/administrador/mis-solicitudes";
        }
    }
}

