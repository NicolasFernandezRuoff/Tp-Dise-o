package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.Rol;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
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
    private final IHechoService hechoService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/mis-solicitudes")
    public String misSolicitudes(
            @RequestParam(required = false) Long id, // IdSolicitud
            @RequestParam(required = false) String tipo,
            Model model,
            Authentication auth
    ) {
        try {
            UserRegisterDTO usuario = this.usuarioService.obtenerUsuarioPorEmail(auth.getName());
            model.addAttribute("solicitudesModificacion", solicitudesService.obtenerSolicitudesDeModificacionDe(usuario.getId()));
            model.addAttribute("solicitudesEliminacion", solicitudesService.obtenerSolicitudesEliminacionDe(usuario.getId()));

            boolean esMod = "modificacion".equals(tipo) && id != null;
            boolean esElim = "eliminacion".equals(tipo) && id != null;
            System.out.println("Que pasa? " + esMod + " - User: " + usuario.getId() + " - Soli: " + id);
            model.addAttribute("solicitudSeleccionada", esMod ? solicitudesService.buscarSolicitudPorId(id, usuario.getId()) : null);
            model.addAttribute("solicitudSeleccionadaElim", esElim ? solicitudesService.buscarSolicitudPorIdEliminacion(id) : null);

            if (esMod) {
                var sol = solicitudesService.buscarSolicitudPorId(id, usuario.getId());
                System.out.println("Buscando ID: " + id + " para Usuario: " + usuario.getId());
                System.out.println("Resultado encontrado: " + (sol != null ? "SI" : "NO (Es NULL)"));
                model.addAttribute("solicitudSeleccionada", sol);
            }

            if (esElim) {
                SolicitudDeEliminacionDTO solElim = solicitudesService.buscarSolicitudPorIdEliminacion(id);
                model.addAttribute("solicitudSeleccionadaElim", solElim);

                // BUSCAR LOS DATOS DEL HECHO PARA MOSTRARLOS
                if (solElim != null && solElim.getIdHecho() != null) {
                    HechoOutputDTO hechoDetalle = hechoService.obtenerHechoPorId(solElim.getIdHecho());
                    model.addAttribute("hechoDetalleEliminacion", hechoDetalle);
                }
            }

            return "solicitudes/mis-solicitudes";

        } catch (Exception e) {
            return "redirect:/login?error=tokenInvalido";
        }
    }


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/administrador/solicitudes-gestionadas")
    public String misSolicitudesGestionadas(
            @RequestParam(name = "id", required = false) Long idSeleccionado,
            @RequestParam(name = "tipo", required = false) String tipo,
            Model model,
            Authentication authentication
    ) {
        try {
            Long idAdmin = this.usuarioService.obtenerIdUsuario(authentication.getName());

            // Obtener todas las solicitudes de modificación
            List<SolicitudDeModificacionDTO> solicitudesModificacion = solicitudesService.obtenerSolicitudesModificacionGestionadasPor(idAdmin); // Me das las solicitudes que yo participe
            model.addAttribute("solicitudesModificacion", solicitudesModificacion != null ? solicitudesModificacion : List.of());

            // Obtener solo las solicitudes gestionadas por este administrador
            List<SolicitudDeEliminacionDTO> solicitudesEliminacion = solicitudesService.obtenerSolicitudesEliminacionGestionadasPor(idAdmin);
            System.out.println("=== [ADMIN SOLICITUDES CONTROLLER] Obteniendo solicitudes de eliminación por admin ===");
            System.out.println("  - ID Admin: " + idAdmin);
            System.out.println("  - Total solicitudes gestionadas: " + (solicitudesEliminacion != null ? solicitudesEliminacion.size() : 0));

            model.addAttribute("solicitudesEliminacion", solicitudesEliminacion != null ? solicitudesEliminacion : List.of());

            // Si hay una solicitud seleccionada, cargarla
            if (idSeleccionado != null && tipo != null) {
                if ("modificacion".equals(tipo)) {
                    var solicitud = solicitudesService
                            .buscarSolicitudPorIdComoAdmin(idSeleccionado, idAdmin);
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