package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISolicitudesService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IUsuarioService;
import ar.edu.utn.frba.dds.metaMapa.utils.AuthenticationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/solicitudes")
@RequiredArgsConstructor
public class SolicitudEliminacionController {

    private final ISolicitudesService solicitudesService;
    private final IUsuarioService usuarioService;
    private final IHechoService hechoService; // Inyectamos servicio de Hechos

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/eliminacion/pendientes")
    public String obtenerSolicitudesEliminacionPendientes(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            Model model,
            Authentication authentication
    ) {
        System.out.println("=== [SOLICITUDES ELIMINACIÓN] Accediendo a solicitudes de eliminación ===");

        try {
            var solicitudesEliminacion = solicitudesService.obtenerTodaSolicitudEliminacionPendiente();
            model.addAttribute("solicitudesEliminacion", solicitudesEliminacion != null ? solicitudesEliminacion : List.of());

            if (idSeleccionado != null) {
                var solicitud = solicitudesService.buscarSolicitudPorIdEliminacion(idSeleccionado);
                model.addAttribute("solicitudSeleccionadaEliminacion", solicitud);

                // Buscamos Datos del Solicitante (Contribuyente)
                if(solicitud.getIdContribuyente() != null) {
                    try {
                        var solicitante = usuarioService.obtenerUsuarioPorEmail(authentication.getName());
                        model.addAttribute("solicitanteDetalle", solicitante);
                    } catch (Exception ex) {
                        System.err.println("No se encontró usuario con ID: " + solicitud.getIdContribuyente());
                        model.addAttribute("solicitanteDetalle", null);
                    }
                }

                // Buscamos Datos del Hecho (Título, Ubicación, Origen)
                if(solicitud.getIdHecho() != null) {
                    try {
                        var hecho = hechoService.obtenerHechoPorId(solicitud.getIdHecho());
                        model.addAttribute("hechoDetalle", hecho);
                    } catch (Exception ex) {
                        System.err.println("No se encontró hecho con ID: " + solicitud.getIdHecho());
                        model.addAttribute("hechoDetalle", null);
                    }
                }

            } else {
                model.addAttribute("solicitudSeleccionadaEliminacion", null);
                model.addAttribute("solicitanteDetalle", null);
                model.addAttribute("hechoDetalle", null);
            }
            return "SolicitudesEliminadas";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("solicitudesEliminacion", List.of());
            return "SolicitudesEliminadas";
        }
    }

    @PostMapping("/eliminacion")
    public String crearSolicitudEliminacion(
            @ModelAttribute SolicitudDeEliminacionDTO solicitudDTO,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Long idContribuyente = usuarioService.obtenerIdUsuario(authentication.getName());
            solicitudDTO.setIdContribuyente(idContribuyente);
            SolicitudDeEliminacionDTO solicitudCreada = solicitudesService.crearSolicitudEliminacion(solicitudDTO);

            if (solicitudCreada.getEstadoReciente() != null
                    && "RECHAZADO_SPAM".equals(solicitudCreada.getEstadoReciente().getEstado())) {
                redirectAttributes.addAttribute("error", "spam_detectado");
                return "redirect:/hechos/" + solicitudDTO.getIdHecho();
            }

            return "redirect:/solicitudes/eliminacion/pendientes?success=aprobada";
        } catch (Exception error) {
            error.printStackTrace();
            return "redirect:/solicitudes/eliminacion/pendientes?error=aprobar";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/eliminacion/{idSolicitud}/aprobar")
    public String aprobarSolicitudEliminacion(
            @PathVariable Long idSolicitud,
            Authentication authentication
    ) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) return "redirect:/error/403";
        try {
            Long idUser = usuarioService.obtenerIdUsuario(email);
            solicitudesService.aprobarSolicitudEliminacion(idSolicitud, idUser);
            return "redirect:/solicitudes/eliminacion/pendientes?success=aprobada";
        } catch (Exception error) {
            error.printStackTrace();
            return "redirect:/solicitudes/eliminacion/pendientes?error=aprobar";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/eliminacion/{idSolicitud}/rechazar")
    public String rechazarSolicitudEliminacion(
            @PathVariable Long idSolicitud,
            Authentication authentication
    ) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) return "redirect:/error/403";
        try {
            Long idUser = usuarioService.obtenerIdUsuario(email);
            solicitudesService.rechazarSolicitudEliminacion(idSolicitud, idUser);
            return "redirect:/solicitudes/eliminacion/pendientes?success=rechazada";
        } catch (Exception error) {
            error.printStackTrace();
            return "redirect:/solicitudes/eliminacion/pendientes?error=rechazar";
        }
    }
}
