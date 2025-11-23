package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.EstadoModificacion;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IContribuyenteService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ISolicitudesService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IUbicacionService;
import ar.edu.utn.frba.dds.metaMapa.utils.AuthenticationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


@Controller
@RequestMapping("/hechos")
@RequiredArgsConstructor
public class HechoController {

    private final IColeccionService coleccionesService;
    private final IHechoService hechosService;
    private final ICategoriaService categoriaService;
    private final IContribuyenteService contribuyenteService;
    private final ISolicitudesService solicitudesService;
    private final IUbicacionService ubicacionService;

    @GetMapping("/cargaDeHechos")
    public String mostrarFormularioCarga(Model model) {
        System.out.println("=== [GESTIÓN USUARIO] Mostrar Formulario Carga de Hechos ===");
        
        try {
            List<CategoriaDTO> categorias = categoriaService.getAllCategorias();
            System.out.println("Categorías obtenidas: " + categorias.size());
            model.addAttribute("categorias", categorias);

            List<ProvinciaDTO> provincias = ubicacionService.getProvincias();
            System.out.println("Provincias obtenidas: " + provincias.size());
            model.addAttribute("provincias", provincias);

        } catch (Exception error) {
            System.err.println(" Error al cargar formulario: " + error.getMessage());
            error.printStackTrace();
            model.addAttribute("categorias", java.util.Collections.emptyList());
            model.addAttribute("provincias", java.util.Collections.emptyList());
        }
        
        return "cargaDeHechos";
    }

    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String registrarNuevoHecho(
            @ModelAttribute HechoInputDTO hechoInputDTO,
            @RequestParam("imagenes") List<MultipartFile> fotos,
            @RequestParam(value = "coleccion.nombre", required = false) String nombreColeccion,
            Authentication authentication
    ) {
        System.out.println("=== [GESTIÓN USUARIO] Registrar Nuevo Hecho ===");
        System.out.println("HechoInputDTO recibido: " + hechoInputDTO);
        System.out.println("Nombre de colección recibido: '" + nombreColeccion + "'");
        System.out.println("Cantidad de imágenes: " + (fotos != null ? fotos.size() : 0));
        
        try {
            String email = AuthenticationUtils.obtenerEmail(authentication);
            System.out.println("Email del usuario autenticado: " + email);
            
            Long idContribuyente = null;
            if (email != null) {
                var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
                if (contribuyenteDTO != null) {
                    System.out.println("Contribuyente encontrado: ID=" + contribuyenteDTO.getIdContribuyente() + ", Email=" + contribuyenteDTO.getEmail());
                    idContribuyente = contribuyenteDTO.getIdContribuyente();
                } else {
                    System.out.println("No se encontró contribuyente para el email: " + email);
                }
            } else {
                System.out.println("Usuario anónimo - guardando hecho sin contribuyente");
            }

            hechosService.guardarHecho(hechoInputDTO, fotos, idContribuyente);
            System.out.println(" [GESTIÓN USUARIO] Hecho guardado exitosamente");
            
            if (nombreColeccion != null && !nombreColeccion.trim().isEmpty()) {
                System.out.println(" [GESTIÓN USUARIO] ATENCIÓN: Se recibió colección '" + nombreColeccion + "' pero no se procesa aún");
            }
            
            return "redirect:/?hechoCreado=true";

        } catch (Exception ex) {
            System.err.println(" [GESTIÓN USUARIO] Error al registrar hecho: " + ex.getMessage());
            ex.printStackTrace();
            return "redirect:/error/500";
        }
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{idHecho}/solicitudes/modificacion")
    public String crearUnaSolicitudModificacion(
            @PathVariable Long idHecho,
            @ModelAttribute SolicitudDeModificacionDTO solicitudDeModificacionDTO,
            Authentication authentication
    ) {
        solicitudDeModificacionDTO.setIdHecho(idHecho);
        System.out.println("Solicitud de modificación: " + solicitudDeModificacionDTO);

        HechoInputDTO hecho = solicitudDeModificacionDTO.getSolicitudDehecho();
        if (hecho != null && hecho.getFechaAcontecimiento() != null) {
            String fechaStr = hecho.getFechaAcontecimiento().trim();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate fecha = LocalDate.parse(fechaStr, formatter);
            LocalDateTime fechaHora = fecha.atStartOfDay();
            hecho.setFechaAcontecimiento(fechaHora.toString());
        }

        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email != null) {
            try {
                var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
                if (contribuyenteDTO != null) {
                    solicitudDeModificacionDTO.getSolicitudDehecho()
                            .setIdContribuyente(contribuyenteDTO.getIdContribuyente());
                    solicitudesService.crearSolicitudDeModificacion(solicitudDeModificacionDTO);
                    return "redirect:/";
                }
            } catch (Exception e) {
                System.err.println("Error al crear solicitud de modificación: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return "redirect:/error/403";
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/mis-hechos")
    public String misHechos(Model model, Authentication authentication) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return "redirect:/login";
        }

        try {
            // El servicio de hechos ya llama directamente al agregador que busca el contribuyente por email del JWT
            // No necesitamos buscar el contribuyente aquí, el agregador lo hace automáticamente
            System.out.println("=== [FRONTEND CONTROLLER] Obteniendo mis hechos ===");
            System.out.println("  - Email del usuario: " + email);
            
            // Pasamos null como ID porque el servicio ya no lo usa, el agregador obtiene el email del JWT
            List<HechoOutputDTO> hechos = hechosService.obtenerHechosPorContribuyente(null);
            
            System.out.println("  - Hechos obtenidos: " + (hechos != null ? hechos.size() : 0));
            
            model.addAttribute("hechos", hechos != null ? hechos : java.util.Collections.emptyList());
            
            // Si necesitas el contribuyente para mostrar en la vista, puedes obtenerlo del primer hecho
            if (hechos != null && !hechos.isEmpty() && hechos.get(0).getIdContribuyente() != null) {
                // El contribuyente ya está asociado a los hechos, no necesitamos buscarlo por separado
                model.addAttribute("contribuyente", null);
            } else {
                model.addAttribute("contribuyente", null);
            }
        } catch (Exception error) {
            System.err.println("Error al obtener hechos del contribuyente: " + error.getMessage());
            error.printStackTrace();
            model.addAttribute("hechos", java.util.Collections.emptyList());
            model.addAttribute("contribuyente", null);
        }
        
        return "misHechos";
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{idHecho}/editar")
    public String editarHecho(
            @PathVariable Long idHecho,
            Model model,
            Authentication authentication
    ) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return "redirect:/login";
        }

        try {
            var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
            if (contribuyenteDTO == null) {
                return "redirect:/error/404";
            }

            HechoOutputDTO hecho = hechosService.obtenerHechoPorId(idHecho);
            if (hecho == null) {
                return "redirect:/error/404";
            }

            if (!hecho.getIdContribuyente().equals(contribuyenteDTO.getIdContribuyente())) {
                return "redirect:/error/403";
            }

            if (!hecho.puedeSerEditado()) {
                model.addAttribute("error", "Este hecho ya no puede ser modificado. Han pasado más de 7 días desde su creación.");
                return "redirect:/hechos/mis-hechos?error=tiempoExpirado";
            }

            List<CategoriaDTO> categorias = categoriaService.getAllCategorias();
            
            String fechaFormateada = null;
            if (hecho.getFechaAcontecimiento() != null) {
                try {
                    LocalDateTime fecha = LocalDateTime.parse(hecho.getFechaAcontecimiento());
                    fechaFormateada = fecha.toLocalDate().toString();
                } catch (Exception e) {
                    String fechaStr = hecho.getFechaAcontecimiento();
                    if (fechaStr != null && fechaStr.length() >= 10) {
                        fechaFormateada = fechaStr.substring(0, 10);
                    }
                }
            }
            
            model.addAttribute("hecho", hecho);
            model.addAttribute("fechaFormateada", fechaFormateada);
            model.addAttribute("categorias", categorias);
            model.addAttribute("diasRestantes", hecho.diasRestantesParaEditar());
            return "editarHecho";
        } catch (Exception e) {
            System.err.println("Error al editar hecho: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/error/404";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/solicitudes/{solicitudId}/aceptar-con-modificaciones")
    public String aceptarConModificaciones(
            @PathVariable Long solicitudId,
            Model model,
            Authentication authentication
    ) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return "redirect:/login";
        }

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!esAdmin) {
            return "redirect:/error/403";
        }

        try {
            var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
            if (contribuyenteDTO == null) {
                return "redirect:/error/404";
            }

            var solicitud = solicitudesService.buscarSolicitudPorIdComoAdmin(solicitudId, contribuyenteDTO.getIdContribuyente());
            if (solicitud == null) {
                return "redirect:/error/404";
            }

            HechoInputDTO hechoConCambios = solicitud.getSolicitudDehecho();
            List<CategoriaDTO> categorias = categoriaService.getAllCategorias();
            
            String fechaFormateada = null;
            if (hechoConCambios.getFechaAcontecimiento() != null) {
                try {
                    LocalDateTime fecha = LocalDateTime.parse(hechoConCambios.getFechaAcontecimiento());
                    fechaFormateada = fecha.toLocalDate().toString();
                } catch (Exception e) {
                    String fechaStr = hechoConCambios.getFechaAcontecimiento();
                    if (fechaStr != null && fechaStr.length() >= 10) {
                        fechaFormateada = fechaStr.substring(0, 10);
                    }
                }
            }
            
            model.addAttribute("hecho", hechoConCambios);
            model.addAttribute("fechaFormateada", fechaFormateada);
            model.addAttribute("categorias", categorias);
            model.addAttribute("solicitudId", solicitudId);
            return "aceptarConModificaciones";
        } catch (Exception e) {
            System.err.println("Error al aceptar con modificaciones: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/error/404";
        }
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{idHecho}/actualizar")
    public String actualizarHecho(
            @PathVariable Long idHecho,
            @ModelAttribute HechoInputDTO hechoActualizado,
            @RequestParam("imagenes") List<MultipartFile> fotos,
            Authentication authentication
    ) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return "redirect:/login";
        }

        try {
            var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
            if (contribuyenteDTO == null) {
                return "redirect:/error/404";
            }

            HechoOutputDTO hecho = hechosService.obtenerHechoPorId(idHecho);
            if (hecho == null) {
                return "redirect:/error/404";
            }

            if (!hecho.getIdContribuyente().equals(contribuyenteDTO.getIdContribuyente())) {
                return "redirect:/error/403";
            }

            if (!hecho.puedeSerEditado()) {
                return "redirect:/hechos/mis-hechos?error=tiempoExpirado";
            }

            hechoActualizado.setIdContribuyente(contribuyenteDTO.getIdContribuyente());
            
            SolicitudDeModificacionDTO solicitudDTO = SolicitudDeModificacionDTO.builder()
                    .idHecho(idHecho)
                    .solicitudDehecho(hechoActualizado)
                    .estado(EstadoModificacion.PENDIENTE)
                    .build();
            
            solicitudesService.crearSolicitudDeModificacion(solicitudDTO);
            return "redirect:/hechos/mis-hechos?success=solicitudCreada";
        } catch (Exception error) {
            System.err.println("Error al procesar solicitud de modificación: " + error.getMessage());
            error.printStackTrace();
            return "redirect:/hechos/mis-hechos?error=solicitudModificacion";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/solicitudes/{solicitudId}/aceptar-con-sugerencia")
    public String aceptarConSugerencia(
            @PathVariable Long solicitudId,
            @ModelAttribute HechoInputDTO hechoActualizado,
            @RequestParam("imagenes") List<MultipartFile> fotos,
            Authentication authentication
    ) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return "redirect:/login";
        }

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!esAdmin) {
            return "redirect:/error/403";
        }

        try {
            var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
            if (contribuyenteDTO == null) {
                return "redirect:/error/404";
            }

            var solicitudOriginal = solicitudesService.buscarSolicitudPorIdComoAdmin(solicitudId, contribuyenteDTO.getIdContribuyente());
            if (solicitudOriginal == null) {
                return "redirect:/error/404";
            }

            hechoActualizado.setIdContribuyente(solicitudOriginal.getSolicitudDehecho().getIdContribuyente());
            
            SolicitudDeModificacionDTO solicitudConSugerencia = SolicitudDeModificacionDTO.builder()
                    .idHecho(solicitudOriginal.getIdHecho())
                    .solicitudDehecho(hechoActualizado)
                    .estado(EstadoModificacion.ACEPTADO_CON_SUGERENCIA)
                    .build();
            
            solicitudesService.aceptarConSugerencia(1L, solicitudId, contribuyenteDTO.getIdContribuyente(), solicitudConSugerencia);
            return "redirect:/solicitudes/pendientes?success=aceptadoConSugerencia";
        } catch (Exception error) {
            System.err.println("Error al aceptar con sugerencia: " + error.getMessage());
            error.printStackTrace();
            return "redirect:/solicitudes/pendientes?error=aceptarConSugerencia";
        }
    }
}


