package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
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

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/eliminacion/pendientes")
    public String obtenerSolicitudesEliminacionPendientes(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            Model model,
            Authentication authentication
    ) {
        System.out.println("=== [SOLICITUDES ELIMINACIÓN] Accediendo a solicitudes de eliminación ===");
        
        Long id = usuarioService.obtenerIdUsuario(authentication.getName());

        try {
            var solicitudesEliminacion = solicitudesService.obtenerSolicitudesEliminacionDe(id);
            model.addAttribute("solicitudesEliminacion", solicitudesEliminacion != null ? solicitudesEliminacion : List.of());
            System.out.println("Solicitudes de eliminación cargadas: " + (solicitudesEliminacion != null ? solicitudesEliminacion.size() : 0));

            // Si hay una solicitud seleccionada, cargarla
            if (idSeleccionado != null) {
                var solicitud = solicitudesService.buscarSolicitudPorIdEliminacion(idSeleccionado);
                System.out.println("Solicitud seleccionada: " + solicitud);
                model.addAttribute("solicitudSeleccionadaEliminacion", solicitud);
            } else {
                model.addAttribute("solicitudSeleccionadaEliminacion", null);
            }

            return "SolicitudesEliminadas";
        } catch (Exception e) {
            System.err.println("Error al obtener solicitudes de eliminación: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("solicitudesEliminacion", List.of());
            model.addAttribute("solicitudSeleccionadaEliminacion", null);
            return "SolicitudesEliminadas";
        }
    }

    @PostMapping("/eliminacion")
    public String crearSolicitudEliminacion(
            @ModelAttribute SolicitudDeEliminacionDTO solicitudDTO,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        System.out.println("=== [SOLICITUDES ELIMINACIÓN] Creando solicitud de eliminación ===");

        try {
            Long idContribuyente = usuarioService.obtenerIdUsuario(authentication.getName());
            solicitudDTO.setIdContribuyente(idContribuyente);

            SolicitudDeEliminacionDTO solicitudCreada = solicitudesService.crearSolicitudEliminacion(solicitudDTO);

            // Verificamos el estado
            if (solicitudCreada.getEstadoReciente() != null
                    && "RECHAZADO_SPAM".equals(solicitudCreada.getEstadoReciente().getEstado())) {
                System.out.println("Fue rechazado: " + solicitudDTO.getIdHecho());
                redirectAttributes.addAttribute("error", "spam_detectado");
                return "redirect:/hechos/" + solicitudDTO.getIdHecho();
            }

            // CASO ÉXITO
            return "redirect:/?solicitudEliminacionCreada=true";

        } catch (Exception error) {
            error.printStackTrace();
            return "redirect:/?error=solicitudEliminacionFallida";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/eliminacion/{idSolicitud}/aprobar")
    public String aprobarSolicitudEliminacion(
            @PathVariable Long idSolicitud,
            Authentication authentication
    ) {
        System.out.println("=== [SOLICITUDES ELIMINACIÓN] Aprobando solicitud ID: " + idSolicitud + " ===");
        
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return "redirect:/error/403";
        }

        try {
            Long idUser = usuarioService.obtenerIdUsuario(email);
            if (idUser == null) {
                return "redirect:/error/403";
            }
            
            solicitudesService.aprobarSolicitudEliminacion(idSolicitud, idUser);
            System.out.println(" Solicitud de eliminación aprobada exitosamente");
            return "redirect:/solicitudes/eliminacion?success=aprobada";
        } catch (Exception error) {
            System.err.println(" Error al aprobar solicitud: " + error.getMessage());
            error.printStackTrace();
            return "redirect:/solicitudes/eliminacion?error=aprobar";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/eliminacion/{idSolicitud}/rechazar")
    public String rechazarSolicitudEliminacion(
            @PathVariable Long idSolicitud,
            Authentication authentication
    ) {
        System.out.println("=== [SOLICITUDES ELIMINACIÓN] Rechazando solicitud ID: " + idSolicitud + " ===");
        
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return "redirect:/error/403";
        }

        try {
            var contribuyenteDTO = usuarioService.obtenerIdUsuario(email);
            if (contribuyenteDTO == null) {
                return "redirect:/error/403";
            }
            
            solicitudesService.rechazarSolicitudEliminacion(idSolicitud, usuarioService.obtenerIdUsuario(email));
            System.out.println("Solicitud de eliminación rechazada exitosamente");
            return "redirect:/solicitudes/eliminacion?success=rechazada";
        } catch (Exception error) {
            System.err.println("Error al rechazar solicitud: " + error.getMessage());
            error.printStackTrace();
            return "redirect:/solicitudes/eliminacion?error=rechazar";
        }
    }
}
