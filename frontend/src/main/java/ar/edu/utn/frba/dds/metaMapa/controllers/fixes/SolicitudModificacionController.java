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
        try {
            List<SolicitudDeModificacionDTO> solicitudesModificacion = solicitudesService.obtenerTodaSolicitudModificacionPendiente();
            model.addAttribute("SolicitudesModificacion", solicitudesModificacion != null ? solicitudesModificacion : List.of());
            System.out.println("Solicitud Modificacion: " + solicitudesModificacion);
            //System.out.println(solicitudesModificacion.get(0).toString());
            if (idSeleccionado != null) {
                // Primero recuperamos el Admin logueado para cumplir con la firma del servicio si es necesario
                String emailAdmin = AuthenticationUtils.obtenerEmail(authentication);
                Long idAdmin = usuarioService.obtenerIdUsuario(emailAdmin);

                SolicitudDeModificacionDTO solicitud = solicitudesService.buscarSolicitudPorIdComoAdmin(idSeleccionado, idAdmin);
                System.out.println(solicitud.toString());
                System.out.println("ACAAAAAA: " + solicitud.getIdContribuyente());
                if (solicitud.getIdContribuyente() != null) {
                    var usuarioOriginal = usuarioService.obtenerUsuarioPorId(solicitud.getIdContribuyente());

                    // Mapeamos al DTO interno para que el HTML lo lea fácil
                    ContribuyenteDTO contribuyenteDTO = ContribuyenteDTO.builder()
                            .idContribuyente(usuarioOriginal.getId())
                            .apellido(usuarioOriginal.getApellido())
                            .nombre(usuarioOriginal.getNombre())
                            .email(usuarioOriginal.getEmail())
                            .build();

                    if(solicitud.getSolicitudDehecho() != null) {
                        solicitud.getSolicitudDehecho().setContribuyente(contribuyenteDTO);
                    }
                }

                model.addAttribute("solicitudSeleccionada", solicitud);
            } else {
                model.addAttribute("solicitudSeleccionada", null);
            }

            return "SolicitudesPendientes";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/error/error";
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
            return "redirect:/solicitudes/modificacion/pendientes?exito=aprobar";
        } catch (Exception e) {
            System.err.println(" Error al aprobar solicitud: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/solicitudes/modificacion/pendientes?error=aprobar";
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
            return "redirect:/solicitudes/modificacion/pendientes";
        } catch (Exception e) {
            System.err.println(" Error al rechazar solicitud: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/solicitudes/modificacion/pendientes?error=rechazar";
        }
    }
}