package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISolicitudesService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IUsuarioService;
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
    private final IUsuarioService usuarioService;
    private final ISolicitudesService solicitudesService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/mis-solicitudes")
    public String misSolicitudesContribuyente(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String tipo,
            Model model,
            Authentication auth
    ) {
        try {
            UserRegisterDTO user = this.usuarioService.obtenerUsuarioPorEmail(auth.getName());
            if(user.getRol().equalsIgnoreCase(String.valueOf(Rol.ADMIN))) {

            } else if (user.getRol().equalsIgnoreCase(String.valueOf(Rol.CONTRIBUYENTE))) {

            } else {
                return "redirect:/login?error=tokenInvalido";
            }

            model.addAttribute("solicitudesModificacion", solicitudesService.obtenerTodaSolicitudModificacionPendiente(idUsuario));
            model.addAttribute("solicitudesEliminacion", solicitudesService.obtenerTodaSolicitudEliminacionPendiente());

            boolean esMod = "modificacion".equals(tipo) && id != null;
            boolean esElim = "eliminacion".equals(tipo) && id != null;

            model.addAttribute("solicitudSeleccionada", esMod ? solicitudesService.buscarSolicitudPorId(id, idUsuario) : null);
            model.addAttribute("solicitudSeleccionadaElim", esElim ? solicitudesService.buscarSolicitudPorIdEliminacion(id) : null);

            return "solicitudes/mis-solicitudes";

        } catch (Exception e) {
            return "redirect:/login?error=tokenInvalido"; // O a tu vista de error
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
        try {
            Long idUsuario = this.usuarioService.obtenerIdUsuario(authentication.getName());

            // Obtener todas las solicitudes de modificación
            List<SolicitudDeModificacionDTO> solicitudesModificacion = solicitudesService.obtenerSolicitudesDeModificacionDe(idUsuario);
            model.addAttribute("solicitudesModificacion", solicitudesModificacion != null ? solicitudesModificacion : List.of());

            // Obtener solo las solicitudes gestionadas por este administrador
            List<SolicitudDeEliminacionDTO> solicitudesEliminacion = solicitudesService.obtenerSolicitudesEliminacionDe(idUsuario);
            System.out.println("=== [ADMIN SOLICITUDES CONTROLLER] Obteniendo solicitudes de eliminación por admin ===");
            System.out.println("  - ID Admin: " + idUsuario);
            System.out.println("  - Total solicitudes gestionadas: " + (solicitudesEliminacion != null ? solicitudesEliminacion.size() : 0));

            model.addAttribute("solicitudesEliminacion", solicitudesEliminacion != null ? solicitudesEliminacion : List.of());

            // Si hay una solicitud seleccionada, cargarla
            if (idSeleccionado != null && tipo != null) {
                if ("modificacion".equals(tipo)) {
                    var solicitud = solicitudesService
                            .buscarSolicitudPorIdComoAdmin(idSeleccionado, idUsuario);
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


