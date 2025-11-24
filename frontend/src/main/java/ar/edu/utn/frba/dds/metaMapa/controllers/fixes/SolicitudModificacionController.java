package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISolicitudesService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IUsuarioService;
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
public class SolicitudModificacionController {
    private final IUsuarioService usuarioService;
    private final ISolicitudesService solicitudesService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/modificacion/pendientes")
    public String mostrarPaginaDeSolicitudes(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            Model model,
            Authentication authentication
    ) {
        System.out.println("=== [SOLICITUDES PENDIENTES] Accediendo a solicitudes pendientes ===");
        
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            System.err.println("=== [SOLICITUDES PENDIENTES] No se pudo obtener email del token JWT ===");
            return "redirect:/error/403";
        }

        try {
            Long idUsuario = usuarioService.obtenerIdUsuario(email);
            if (idUsuario == null) {
                System.err.println("=== [SOLICITUDES PENDIENTES] No se encontró contribuyente para el email: " + email + " ===");
                return "redirect:/error/403";
            }

            System.out.println("=== [SOLICITUDES PENDIENTES] Contribuyente encontrado: ID=" + idUsuario + " ===");

            // Obtener todas las solicitudes pendientes para gestionar (incluyendo las pendientes)
            var solicitudesModificacion = solicitudesService.obtenerTodaSolicitudModificacionPendiente();
            model.addAttribute("SolicitudesModificacion", solicitudesModificacion != null ? solicitudesModificacion : List.of());
            System.out.println("SolicitudesModificacion cargadas para gestionar: " + (solicitudesModificacion != null ? solicitudesModificacion.size() : 0));

            // Si hay una solicitud seleccionada, cargarla
            if (idSeleccionado != null) {
                SolicitudDeModificacionDTO solicitud = solicitudesService
                        .buscarSolicitudPorIdComoAdmin(idSeleccionado, idUsuario);

                UserRegisterDTO usuario =  usuarioService.obtenerUsuarioPorEmail(authentication.getName());
                ContribuyenteDTO contribuyenteDTO = ContribuyenteDTO.builder()
                        .idContribuyente(usuario.getId())
                        .apellido(usuario.getApellido())
                        .nombre(usuario.getNombre())
                        .email(usuario.getEmail())
                        .build();

                solicitud.getSolicitudDehecho().setContribuyente(contribuyenteDTO);

                System.out.println("--------------------------------------------");
                System.out.println("Solicitud seleccionada: " + solicitud);
                System.out.println("--------------------------------------------");
                System.out.println("Hecho de la solicitud seleccionada: " + solicitud.getSolicitudDehecho());
                System.out.println("--------------------------------------------");
                System.out.println("Contribuyente" + solicitud.getSolicitudDehecho().getContribuyente());
                System.out.println("--------------------------------------------");

                model.addAttribute("solicitudSeleccionada", solicitud);
                System.out.println("Solicitud seleccionada cargada: ID=" + idSeleccionado);
            } else {
                model.addAttribute("solicitudSeleccionada", null);
            }

            return "SolicitudesPendientes";
        } catch (Exception e) {
            System.err.println("Error al cargar solicitudes pendientes: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("SolicitudesModificacion", List.of());
            model.addAttribute("solicitudSeleccionada", null);
            return "SolicitudesPendientes";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/solicitudesPendientes/{idSolicitud}/aprobar")
    public String aprobarSolicitudPendiente(
            @PathVariable Long idSolicitud, 
            Authentication authentication
    ) {
        System.out.println("=== [SOLICITUDES PENDIENTES] Aprobando solicitud ID: " + idSolicitud + " ===");
        
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return "redirect:/error/403";
        }

        try {
            Long idUsuario = usuarioService.obtenerIdUsuario(email);
            if (idUsuario == null) {
                return "redirect:/error/403";
            }

            solicitudesService.aprobarSolicitudPendiente(
                    1L,
                    idSolicitud,
                    idUsuario
            );
            
            System.out.println(" Solicitud aprobada exitosamente");
            return "redirect:/solicitudes/pendientes";
        } catch (Exception e) {
            System.err.println(" Error al aprobar solicitud: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/solicitudes/pendientes?error=aprobar";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/solicitudesPendientes/{idSolicitud}/rechazar")
    public String rechazarSolicitudPendiente(
            @PathVariable Long idSolicitud, 
            Authentication authentication
    ) {
        System.out.println("=== [SOLICITUDES PENDIENTES] Rechazando solicitud ID: " + idSolicitud + " ===");
        
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return "redirect:/error/403";
        }

        try {
            Long idUsuario = usuarioService.obtenerIdUsuario(email);
            if (idUsuario == null) {
                return "redirect:/error/403";
            }

            solicitudesService.rechazarSolicitudPendiente(
                    1L,
                    idSolicitud,
                    idUsuario
            );
            
            System.out.println(" Solicitud rechazada exitosamente");
            return "redirect:/solicitudes/pendientes";
        } catch (Exception e) {
            System.err.println(" Error al rechazar solicitud: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/solicitudes/pendientes?error=rechazar";
        }
    }
}
