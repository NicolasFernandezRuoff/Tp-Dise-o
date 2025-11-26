package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.PageDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.models.enums.EstadoModificacion;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.*;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ubicacion.IUbicacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    private final ISolicitudesService solicitudesService;
    private final IUbicacionService ubicacionService;
    private final IUsuarioService usuarioService;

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
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        System.out.println("=== [GESTIÓN USUARIO] Registrar Nuevo Hecho ===");
        System.out.println("HechoInputDTO recibido: " + hechoInputDTO);
        System.out.println("Cantidad de imágenes: " + (fotos != null ? fotos.size() : 0));

        try {
            System.out.println("EMAIL!:" +authentication.getName());
            Long idContribuyente = null;
            if (authentication.getName() != null) {
                idContribuyente = usuarioService.obtenerIdUsuario(authentication.getName());
                System.out.println("idContribuyente: " + idContribuyente);
            } else {
                System.out.println("Usuario anónimo - guardando hecho sin contribuyente");
            }

            hechosService.guardarHecho(hechoInputDTO, fotos, idContribuyente);
            System.out.println(" [GESTIÓN USUARIO] Hecho guardado exitosamente");

            return "redirect:/?hechoCreado=true";

        } catch (Exception ex) {
            ex.printStackTrace();

            redirectAttributes.addFlashAttribute("alertaTipo", "danger");
            redirectAttributes.addFlashAttribute("alertaMensaje",
                    "Debes estar logeado para poder cargar hechos.");

            return "redirect:/cargaDeHechos";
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

        System.out.println("lLEGAMO?: ");

        if (authentication.getName() != null) {
            try {
                Long idcontribuyenteDTO = usuarioService.obtenerIdUsuario(authentication.getName());
                System.out.println("TAMO?: " + idcontribuyenteDTO);
                if (idcontribuyenteDTO != null) {
                    System.out.println("idcontribuyenteDTO: " + idcontribuyenteDTO);
                    solicitudDeModificacionDTO.setIdContribuyente(idcontribuyenteDTO);
                    solicitudDeModificacionDTO.getSolicitudDehecho().setIdContribuyente(idcontribuyenteDTO);
                    solicitudesService.crearSolicitudDeModificacion(solicitudDeModificacionDTO);
                    return "redirect:/solicitudes/mis-solicitudes?success=creada";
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
    public String misHechos(Model model,
                            Authentication authentication,
                            @RequestParam(required = false) Integer page,
                            @RequestParam(required = false) Integer size) {
        if (authentication.getName() == null) {
            return "redirect:/login";
        }

        try {
            System.out.println("=== [FRONTEND CONTROLLER] Obteniendo mis hechos ===");

            // 1. Configuración de parámetros por defecto
            int pageNumber = (page == null) ? 0 : page;
            int pageSize = (size == null || size > 4) ? 4 : size;

            Long idContribuyente = usuarioService.obtenerIdUsuario(authentication.getName());

            // 2. Llamada al servicio (Devuelve el objeto contenedor PageDTO)
            PageDTO<HechoOutputDTO> paginaResultado = hechosService.obtenerHechosPorContribuyente(idContribuyente, pageNumber, pageSize);

            List<HechoOutputDTO> listaHechos = (paginaResultado != null && paginaResultado.getContent() != null)
                    ? paginaResultado.getContent()
                    : java.util.Collections.emptyList();

            int totalPages = (paginaResultado != null) ? paginaResultado.getTotalPages() : 0;
            long totalElements = (paginaResultado != null) ? paginaResultado.getTotalElements() : 0;

            System.out.println(" - Hechos en esta página: " + listaHechos.size());
            System.out.println(" - Total páginas: " + totalPages);

            // 4. Carga del Modelo para la Vista

            // Pasamos la LISTA, no el objeto página entero
            model.addAttribute("hechos", listaHechos);

            // Datos de paginación para los botones
            model.addAttribute("page", pageNumber);
            model.addAttribute("size", pageSize);
            model.addAttribute("totalHechos", totalElements);
            model.addAttribute("totalPages", totalPages);

            model.addAttribute("hasPrevious", pageNumber > 0);
            model.addAttribute("hasNext", pageNumber < (totalPages - 1));

            // Lógica del contribuyente (usando la lista extraída)
            if (!listaHechos.isEmpty() && listaHechos.get(0).getIdContribuyente() != null) {
                model.addAttribute("contribuyente", null); // O el objeto si lo tuvieras
            } else {
                model.addAttribute("contribuyente", null);
            }

        } catch (Exception error) {
            System.err.println("Error al obtener hechos del contribuyente: " + error.getMessage());
            error.printStackTrace();
            model.addAttribute("hechos", java.util.Collections.emptyList());
            model.addAttribute("totalPages", 0);
            model.addAttribute("page", 0);
            model.addAttribute("hasPrevious", false);
            model.addAttribute("hasNext", false);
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
        if (authentication.getName() == null) {
            return "redirect:/login";
        }

        try {
            Long idcontribuyenteDTO = usuarioService.obtenerIdUsuario(authentication.getName());
            if (idcontribuyenteDTO == null) {
                return "redirect:/error/404";
            }

            HechoOutputDTO hecho = hechosService.obtenerHechoPorId(idHecho);
            if (hecho == null) {
                return "redirect:/error/404";
            }

            if (!hecho.getIdContribuyente().equals(idcontribuyenteDTO)) {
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

        if (authentication.getName() == null) {
            return "redirect:/login";
        }

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!esAdmin) {
            return "redirect:/error/403";
        }

        try {
            var idcontribuyenteDTO = usuarioService.obtenerIdUsuario(authentication.getName());
            if (idcontribuyenteDTO == null) {
                return "redirect:/error/404";
            }

            var solicitud = solicitudesService.buscarSolicitudPorIdComoAdmin(solicitudId, idcontribuyenteDTO);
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
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {

        if (authentication.getName() == null) {
            return "redirect:/login";
        }

        try {
            var idcontribuyenteDTO = usuarioService.obtenerIdUsuario(authentication.getName());
            if (idcontribuyenteDTO == null) {
                return "redirect:/error/404";
            }

            HechoOutputDTO hecho = hechosService.obtenerHechoPorId(idHecho);
            if (hecho == null) {
                return "redirect:/error/404";
            }

            if (!hecho.getIdContribuyente().equals(idcontribuyenteDTO)) {
                return "redirect:/error/403";
            }

            if (!hecho.puedeSerEditado()) {
                return "redirect:/hechos/mis-hechos?error=tiempoExpirado";
            }

            hechoActualizado.setIdContribuyente(idcontribuyenteDTO);
            HechoInputDTO hechoActualizadoMergeado =  this.hechosService.actualizarHechosConCamposNuevos(hechoActualizado, hecho);

            CambioEstadoDinamica cambioEstadoDinamica = new CambioEstadoDinamica(EstadoModificacion.PENDIENTE, LocalDateTime.now());

            
            SolicitudDeModificacionDTO solicitudDTO = SolicitudDeModificacionDTO.builder()
                    .idHecho(hecho.getIdHechoExterno())
                    .solicitudDehecho(hechoActualizadoMergeado)
                    .cambioEstado(cambioEstadoDinamica)
                    .idContribuyente(idcontribuyenteDTO)
                    .build();



            solicitudesService.crearSolicitudDeModificacion(solicitudDTO);
            return "redirect:/hechos/mis-hechos?success=solicitudCreada";
        } catch (Exception error) {
            System.err.println("Error al procesar solicitud de modificación: " + error.getMessage());
            error.printStackTrace();
            redirectAttributes.addFlashAttribute("alertaTipo", "danger");
            redirectAttributes.addFlashAttribute("alertaMensaje", "Error, no se puede solicitar la nodificación de este hecho nás de una vez");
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
        if (authentication.getName() == null) {
            return "redirect:/login";
        }

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!esAdmin) {
            return "redirect:/error/403";
        }

        try {
            Long idContribuyente = usuarioService.obtenerIdUsuario(authentication.getName());
            if (idContribuyente == null) {
                return "redirect:/error/404";
            }

            var solicitudOriginal = solicitudesService.buscarSolicitudPorIdComoAdmin(solicitudId, idContribuyente);
            if (solicitudOriginal == null) {
                return "redirect:/error/404";
            }

            CambioEstadoDinamica cambioEstadoDinamica = new CambioEstadoDinamica(EstadoModificacion.ACEPTADO_CON_SUGERENCIA, LocalDateTime.now());

            hechoActualizado.setIdContribuyente(solicitudOriginal.getSolicitudDehecho().getIdContribuyente());

            SolicitudDeModificacionDTO solicitudConSugerencia = SolicitudDeModificacionDTO.builder()
                    .idHecho(solicitudOriginal.getIdHecho())
                    .idContribuyente(idContribuyente)
                    .solicitudDehecho(hechoActualizado)
                    .cambioEstado(cambioEstadoDinamica).build();
            
            solicitudesService.aceptarConSugerencia(1L, solicitudId, idContribuyente, solicitudConSugerencia);
            return "redirect:/solicitudes/modificacion/pendientes?success=aceptadoConSugerencia";
        } catch (Exception error) {
            System.err.println("Error al aceptar con sugerencia: " + error.getMessage());
            error.printStackTrace();
            return "redirect:/solicitudes/modificacion/pendientes?error=aceptarConSugerencia";
        }
    }
}


