package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UserRegisterDTO;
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

            model.addAttribute("solicitudSeleccionada", esMod ? solicitudesService.buscarSolicitudPorId(id, usuario.getId()) : null);
            model.addAttribute("solicitudSeleccionadaElim", esElim ? solicitudesService.buscarSolicitudPorIdEliminacion(id) : null);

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
            Long idUsuario = this.usuarioService.obtenerIdUsuario(authentication.getName());

            List<SolicitudDeModificacionDTO> solicitudesModificacion = solicitudesService.obtenerSolicitudesDeModificacionDe(idUsuario);
            model.addAttribute("solicitudesModificacion", solicitudesModificacion != null ? solicitudesModificacion : List.of());

            List<SolicitudDeEliminacionDTO> solicitudesEliminacion = solicitudesService.obtenerSolicitudesEliminacionDe(idUsuario);
            System.out.println("=== [ADMIN SOLICITUDES CONTROLLER] Obteniendo solicitudes de eliminación por admin ===");
            System.out.println("  - ID Admin: " + idUsuario);
            System.out.println("  - Total solicitudes gestionadas: " + (solicitudesEliminacion != null ? solicitudesEliminacion.size() : 0));

            model.addAttribute("solicitudesEliminacion", solicitudesEliminacion != null ? solicitudesEliminacion : List.of());

            if (idSeleccionado != null && tipo != null) {

                if ("modificacion".equals(tipo)) {
                    var solicitud = solicitudesService.buscarSolicitudPorIdComoAdmin(idSeleccionado, idUsuario);
                    model.addAttribute("solicitudSeleccionada", solicitud);
                    model.addAttribute("solicitudSeleccionadaElim", null);

                } else if ("eliminacion".equals(tipo)) {
                    var solicitud = solicitudesService.buscarSolicitudPorIdEliminacion(idSeleccionado);
                    model.addAttribute("solicitudSeleccionadaElim", solicitud);
                    model.addAttribute("solicitudSeleccionada", null);


                    // Buscar Solicitante
                    if(solicitud.getIdContribuyente() != null) {
                        try {
                            UserRegisterDTO solicitante = usuarioService.obtenerUsuarioPorId(solicitud.getIdContribuyente());
                            model.addAttribute("solicitanteDetalle", solicitante);
                        } catch (Exception ex) {
                            model.addAttribute("solicitanteDetalle", null);
                        }
                    }

                    // Buscar Hecho
                    if(solicitud.getIdHecho() != null) {
                        try {
                            // Asegúrate de inyectar IHechoService en este controller también
                            var hecho = hechoService.obtenerHechoPorId(solicitud.getIdHecho());
                            model.addAttribute("hechoDetalle", hecho);
                        } catch (Exception ex) {
                            model.addAttribute("hechoDetalle", null);
                        }
                    }
                }
            } else {
                model.addAttribute("solicitudSeleccionada", null);
                model.addAttribute("solicitudSeleccionadaElim", null);
            }

            return "solicitudes/administrador/mis-solicitudes";
        } catch (Exception e) {
            e.printStackTrace();
            return "solicitudes/administrador/mis-solicitudes";
        }

    }
}


