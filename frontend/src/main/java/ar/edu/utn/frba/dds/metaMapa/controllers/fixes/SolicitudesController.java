package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IContribuyenteService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ISolicitudesService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IUsuarioService;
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
            Long idUsuario = this.usuarioService.obtetenerIdUsuario(auth.getName());

            // 2. Cargar listas (Eliminación filtrada en memoria con una línea)
            model.addAttribute("solicitudesModificacion", solicitudesService.obtenerSolicitudesPendientes(idUsuario));
            model.addAttribute("solicitudesEliminacion", solicitudesService.obtenerSolicitudesEliminacion(idUsuario));

            // 3. Lógica de selección (Ternarios para ahorrar líneas)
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
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return "redirect:/error/403";
        }

        try {
            var idUsuario = usuarioService.obtetenerIdUsuario(email);
            if (idUsuario == null) {
                return "redirect:/error/403";
            }

            // Obtener todas las solicitudes de modificación
            var solicitudesModificacion = solicitudesService
                    .obtenerTodasLasSolicitudes(usuarioService.obtetenerIdUsuario(email));
            model.addAttribute("solicitudesModificacion", solicitudesModificacion != null ? solicitudesModificacion : List.of());

            // Obtener solo las solicitudes gestionadas por este administrador
            var solicitudesEliminacion = solicitudesService.obtenerSolicitudesEliminacionPorAdmin(idUsuario);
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

