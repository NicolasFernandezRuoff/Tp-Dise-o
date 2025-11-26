package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISolicitudesService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IUsuarioService;
import ar.edu.utn.frba.dds.metaMapa.utils.AuthenticationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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

                // buscamos al usuario que hizo la solicitud, NO al admin logueado
                if(solicitud.getIdContribuyente() != null) {
                    try {
                        var solicitante = usuarioService.obtenerUsuarioPorId(solicitud.getIdContribuyente());
                        model.addAttribute("solicitanteDetalle", solicitante);
                    } catch (Exception ex) {
                        model.addAttribute("solicitanteDetalle", null);
                    }
                }

                // Datos del Hecho
                if(solicitud.getIdHecho() != null) {
                    try {
                        var hecho = hechoService.obtenerHechoPorId(solicitud.getIdHecho());
                        model.addAttribute("hechoDetalle", hecho);
                    } catch (Exception ex) {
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
            return "redirect:/error/error"; // O manejarlo como prefieras
        }
    }

    @PostMapping("/eliminacion")
    public String crearSolicitudEliminacion(
            @ModelAttribute SolicitudDeEliminacionDTO solicitudDTO,
            // BORRAMOS Authentication DE AQUÍ para evitar el 400 Bad Request
            RedirectAttributes redirectAttributes
    ) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            boolean esAnonimo = authentication == null
                    || !authentication.isAuthenticated()
                    || "anonymousUser".equals(authentication.getPrincipal())
                    || authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken;

            UserRegisterDTO user = null;

            // Si está LOGUEADO, buscamos sus datos
            if (!esAnonimo) {
                user = usuarioService.obtenerUsuarioPorEmail(authentication.getName());
                solicitudDTO.setIdContribuyente(user.getId());
            } else {
                // Si es anónimo, nos aseguramos de que el ID sea null (o un valor default si tu BD lo requiere)
                solicitudDTO.setIdContribuyente(null);
            }
            System.out.println(solicitudDTO);
            SolicitudDeEliminacionDTO solicitudCreada = solicitudesService.crearSolicitudEliminacion(solicitudDTO);

            // VALIDACIÓN SPAM
            if (solicitudCreada.getEstadoReciente() != null
                    && "RECHAZADO_SPAM".equals(solicitudCreada.getEstadoReciente().getEstado())) {
                redirectAttributes.addAttribute("error", "spam_detectado");
                return "redirect:/hechos/" + solicitudDTO.getIdHecho();
            }

            if (esAnonimo) {
                return "redirect:/?success=solicitudEnviada"; // Cartel en Home
            }

            // Si es usuario registrado, vamos a su panel
            return "redirect:/solicitudes/mis-solicitudes?success=creada";

        } catch (Exception error) {
            error.printStackTrace();
            // Si falla, volvemos al hecho para no dejar al usuario en el limbo
            return "redirect:/hechos/" + solicitudDTO.getIdHecho() + "?error=error_tecnico";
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