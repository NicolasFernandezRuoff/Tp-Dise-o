package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IContribuyenteService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ISolicitudesService;
import ar.edu.utn.frba.dds.metaMapa.utils.AuthenticationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/solicitudes")
@RequiredArgsConstructor
public class SolicitudEliminacionController {
    private final IContribuyenteService contribuyenteService;
    private final ISolicitudesService solicitudesService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/eliminacion")
    public String solicitudesEliminacion(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            Model model,
            Authentication authentication
    ) {
        System.out.println("=== [SOLICITUDES ELIMINACIÓN] Accediendo a solicitudes de eliminación ===");
        
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            System.err.println("=== [SOLICITUDES ELIMINACIÓN] No se pudo obtener email del token JWT ===");
            return "redirect:/error/403";
        }

        try {
            var solicitudesEliminacion = solicitudesService.obtenerSolicitudesEliminacion();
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

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/eliminacion")
    public String crearSolicitudEliminacion(
            @ModelAttribute SolicitudDeEliminacionDTO solicitudDTO,
            Authentication authentication
    ) {
        System.out.println("=== [SOLICITUDES ELIMINACIÓN] Creando solicitud de eliminación ===");
        
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            System.err.println("=== [SOLICITUDES ELIMINACIÓN] No se pudo obtener email del token JWT ===");
            return "redirect:/error/403";
        }

        try {
            var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
            if (contribuyenteDTO == null) {
                System.err.println("=== [SOLICITUDES ELIMINACIÓN] No se encontró contribuyente para el email: " + email + " ===");
                return "redirect:/error/403";
            }

            System.out.println("=== [SOLICITUDES ELIMINACIÓN] Contribuyente encontrado: ID=" + contribuyenteDTO.getIdContribuyente() + " ===");
            System.out.println("  - ID Hecho: " + solicitudDTO.getIdHecho());
            System.out.println("  - Motivo: " + solicitudDTO.getMotivoDeEliminacion());

            SolicitudDeEliminacionDTO soliFinal = SolicitudDeEliminacionDTO.builder()
                    .idContribuyente(contribuyenteDTO.getIdContribuyente())
                    .idHecho(solicitudDTO.getIdHecho())
                    .motivoDeEliminacion(solicitudDTO.getMotivoDeEliminacion())
                    .build();

            solicitudesService.crearSolicitudEliminacion(soliFinal);
            
            System.out.println(" Solicitud de eliminación creada exitosamente");
            return "redirect:/?solicitudEliminacionCreada=true";
        } catch (Exception error) {
            System.err.println(" Error al crear solicitud de eliminación: " + error.getMessage());
            error.printStackTrace();

            String mensajeError = error.getMessage();
            if (mensajeError != null && mensajeError.contains("spam")) {
                return "redirect:/?error=solicitudSpam";
            } else {
                return "redirect:/?error=solicitudEliminacionFallida";
            }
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
            var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
            if (contribuyenteDTO == null) {
                return "redirect:/error/403";
            }
            
            solicitudesService.aprobarSolicitudEliminacion(idSolicitud, contribuyenteDTO.getIdContribuyente());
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
            var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
            if (contribuyenteDTO == null) {
                return "redirect:/error/403";
            }
            
            solicitudesService.rechazarSolicitudEliminacion(idSolicitud, contribuyenteDTO.getIdContribuyente());
            System.out.println("Solicitud de eliminación rechazada exitosamente");
            return "redirect:/solicitudes/eliminacion?success=rechazada";
        } catch (Exception error) {
            System.err.println("Error al rechazar solicitud: " + error.getMessage());
            error.printStackTrace();
            return "redirect:/solicitudes/eliminacion?error=rechazar";
        }
    }
}
