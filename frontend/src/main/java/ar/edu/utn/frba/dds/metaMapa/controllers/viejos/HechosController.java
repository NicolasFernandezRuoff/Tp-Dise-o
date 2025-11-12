<<<<<<< HEAD:gestionUsuario/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/HechosController.java
package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.EstadoModificacion;
import ar.edu.utn.frba.dds.metaMapa.service.*;
import ar.edu.utn.frba.dds.metaMapa.utils.AuthenticationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
=======
package ar.edu.utn.frba.dds.metaMapa.controllers.viejos;
/*
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.IColeccionesService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
>>>>>>> Entrega_05:frontend/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/viejos/HechosController.java
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


@Controller
@RequestMapping("/hechos")
@RequiredArgsConstructor
public class HechosController {

    private final IColeccionesService coleccionesService;
    private final IHechoService hechosService;
    private final ICategoriaService categoriaService;
    private final IContribuyenteService contribuyenteService;
    private final ISolicitudesService solicitudesService;

    @GetMapping("/cargaDeHechos")
    public Mono<String> mostrarFormularioCarga(Model model) {
        System.out.println("=== [GESTIÓN USUARIO] Mostrar Formulario Carga de Hechos ===");
        
        return categoriaService.obtenerCategorias()
                .collectList() // juntamos todas las categorías
                .doOnNext(categorias -> {
                    System.out.println("Categorías obtenidas: " + categorias.size());
                    model.addAttribute("categorias", categorias);
                })
                .flatMap(categorias -> {
                    System.out.println("Obteniendo colecciones para el formulario...");
                    return coleccionesService.obtenerColecciones()
                            .collectList()
                            .doOnNext(colecciones -> {
                                System.out.println("Colecciones obtenidas: " + colecciones.size());
                                colecciones.forEach(c -> System.out.println("  - ID: " + c.getId() + ", Título: " + c.getTitulo()));
                                model.addAttribute("colecciones", colecciones);
                            })
                            .flatMap(colecciones -> {
                                System.out.println("✅ Formulario cargado con " + categorias.size() + " categorías y " + colecciones.size() + " colecciones");
                                return Mono.just("cargaDeHechos");
                            })
                            .onErrorResume(error -> {
                                System.err.println("❌ Error al cargar formulario: " + error.getMessage());
                                error.printStackTrace();
                                model.addAttribute("colecciones", java.util.Collections.emptyList());
                                return Mono.just("cargaDeHechos");
                            });
                });
    }

    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String  registrarNuevoHecho(
            @ModelAttribute HechoInputDTO hechoInputDTO,
<<<<<<< HEAD:gestionUsuario/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/HechosController.java
            @RequestParam("imagenes") List<MultipartFile> fotos,
            @RequestParam(value = "coleccion.nombre", required = false) String nombreColeccion,
            Authentication authentication
=======
            @RequestParam("imagenes") List<MultipartFile> fotos
>>>>>>> Entrega_05:frontend/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/viejos/HechosController.java
    ) {
        System.out.println("=== [GESTIÓN USUARIO] Registrar Nuevo Hecho ===");
        System.out.println("HechoInputDTO recibido: " + hechoInputDTO);
        System.out.println("Nombre de colección recibido: '" + nombreColeccion + "'");
        System.out.println("Cantidad de imágenes: " + (fotos != null ? fotos.size() : 0));
        
        Mono<Void> guardarHechoMono;
        try {
            String email = AuthenticationUtils.obtenerEmail(authentication);
            System.out.println("Email del usuario autenticado: " + email);
            
            if (email != null) {
                guardarHechoMono = contribuyenteService.obtenerContribuyentePorEmail(email)
                        .doOnNext(contribuyenteDTO -> {
                            System.out.println("Contribuyente encontrado: ID=" + contribuyenteDTO.getIdContribuyente() + ", Email=" + contribuyenteDTO.getEmail());
                        })
                        .flatMap(contribuyenteDTO -> {
                            System.out.println("Guardando hecho con idContribuyente: " + contribuyenteDTO.getIdContribuyente());
                            return hechosService.guardarHecho(hechoInputDTO, fotos, contribuyenteDTO.getIdContribuyente());
                        })
                        .then();
            } else {
                System.out.println("Usuario anónimo - guardando hecho sin contribuyente");
                guardarHechoMono = hechosService.guardarHecho(hechoInputDTO, fotos, null).then();
            }

            guardarHechoMono.block();
            System.out.println(" [GESTIÓN USUARIO] Hecho guardado exitosamente");
            
            // TODO: Aquí deberíamos asociar el hecho con la colección seleccionada
            // Por ahora solo logueamos que se recibió el nombre de la colección
            if (nombreColeccion != null && !nombreColeccion.trim().isEmpty()) {
                System.out.println("⚠️ [GESTIÓN USUARIO] ATENCIÓN: Se recibió colección '" + nombreColeccion + "' pero no se procesa aún");
            }
            
            return "redirect:/?hechoCreado=true"; // Redirige al inicio con mensaje de éxito

        } catch (Exception ex) {
            System.err.println(" [GESTIÓN USUARIO] Error al registrar hecho: " + ex.getMessage());
            ex.printStackTrace();
            return "redirect:/error/500";
        }
    }

    @PostMapping("/{idHecho}/solicitudes/modificacion")
    public Mono<String> crearUnaSolicitudModificacion(
            @PathVariable Long idHecho,
            @ModelAttribute SolicitudDeModificacionDTO solicitudDeModificacionDTO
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
            return contribuyenteService.obtenerContribuyentePorEmail(email)
                    .flatMap(contribuyenteDTO -> {
                        // Seteamos el id del contribuyente
                        solicitudDeModificacionDTO.getSolicitudDehecho()
                                .setIdContribuyente(contribuyenteDTO.getIdContribuyente());
                        return solicitudesService.crearSolicitudDeModificacion(solicitudDeModificacionDTO);
                    })
                    // Redirige al home al completar
                    .thenReturn("redirect:/");
        } else {
            // Si no hay usuario autenticado, igual intenta crear la solicitud (sin contribuyente)
            return Mono.just("redirect:/error/403");
        }
    }
<<<<<<< HEAD:gestionUsuario/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/HechosController.java

    /**
     * Vista "Mis Hechos" - Muestra los hechos del contribuyente con opción de editar dentro de 7 días
     */
    @GetMapping("/mis-hechos")
    public Mono<String> misHechos(Model model, Authentication authentication) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return Mono.just("redirect:/login");
        }

        return contribuyenteService.obtenerContribuyentePorEmail(email)
                .flatMap(contribuyenteDTO -> 
                        hechosService.obtenerHechosPorContribuyente(contribuyenteDTO.getIdContribuyente())
                                .collectList()
                                .flatMap(hechos -> {
                                    model.addAttribute("hechos", hechos);
                                    model.addAttribute("contribuyente", contribuyenteDTO);
                                    return Mono.just("misHechos");
                                })
                )
                .switchIfEmpty(Mono.defer(() -> {
                    System.err.println("⚠️  No se encontró contribuyente para el usuario: " + authentication.getName());
                    System.err.println("Esto puede deberse a que el usuario no está registrado en dinámicas");
                    // En lugar de error 403, mostramos la vista vacía
                    model.addAttribute("hechos", java.util.Collections.emptyList());
                    return Mono.just("misHechos");
                }))
                .onErrorResume(error -> {
                    System.err.println("Error al obtener hechos del contribuyente: " + error.getMessage());
                    error.printStackTrace();
                    model.addAttribute("hechos", java.util.Collections.emptyList());
                    return Mono.just("misHechos");
                });
    }

    /**
     * Vista de solicitud de modificación de un hecho propio (solo si tiene menos de 7 días)
     */
    @GetMapping("/{idHecho}/editar")
    public Mono<String> editarHecho(
            @PathVariable Long idHecho,
            Model model,
            Authentication authentication
    ) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return Mono.just("redirect:/login");
        }

        return contribuyenteService.obtenerContribuyentePorEmail(email)
                .flatMap(contribuyenteDTO -> {
                    return hechosService.obtenerHechoPorId(idHecho)
                            .flatMap(hecho -> {
                                // Verificar pertenencia y plazo
                                if (!hecho.getIdContribuyente().equals(contribuyenteDTO.getIdContribuyente())) {
                                    return Mono.just("redirect:/error/403");
                                }

                                if (!hecho.puedeSerEditado()) {
                                    model.addAttribute("error", "Este hecho ya no puede ser modificado. Han pasado más de 7 días desde su creación.");
                                    return Mono.just("redirect:/hechos/mis-hechos?error=tiempoExpirado");
                                }

                                // Cargar categorías
                                return categoriaService.obtenerCategorias()
                                        .collectList()
                                        .flatMap(categorias -> {
                                            // Formatear fecha para el input date (YYYY-MM-DD)
                                            String fechaFormateada = null;
                                            if (hecho.getFechaAcontecimiento() != null) {
                                                try {
                                                    LocalDateTime fecha = LocalDateTime.parse(hecho.getFechaAcontecimiento());
                                                    fechaFormateada = fecha.toLocalDate().toString();
                                                } catch (Exception e) {
                                                    String fechaStr = hecho.getFechaAcontecimiento();
                                                    if (fechaStr.length() >= 10) {
                                                        fechaFormateada = fechaStr.substring(0, 10);
                                                    }
                                                }
                                            }
                                            
                                            model.addAttribute("hecho", hecho);
                                            model.addAttribute("fechaFormateada", fechaFormateada);
                                            model.addAttribute("categorias", categorias);
                                            model.addAttribute("diasRestantes", hecho.diasRestantesParaEditar());
                                            return Mono.just("editarHecho");
                                        });
                            });
                })
                .switchIfEmpty(Mono.just("redirect:/error/404"));
    }

    /**
     * Vista para aceptar con modificaciones (solo administradores)
     */
    @GetMapping("/solicitudes/{solicitudId}/aceptar-con-modificaciones")
    public Mono<String> aceptarConModificaciones(
            @PathVariable Long solicitudId,
            Model model,
            Authentication authentication
    ) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return Mono.just("redirect:/login");
        }

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!esAdmin) {
            return Mono.just("redirect:/error/403");
        }

        return contribuyenteService.obtenerContribuyentePorEmail(email)
                .flatMap(contribuyenteDTO -> {
                    return solicitudesService.buscarSolicitudPorIdComoAdmin(solicitudId, contribuyenteDTO.getIdContribuyente())
                            .flatMap(solicitud -> {
                                // Usar los datos de la solicitud (cambios propuestos)
                                HechoInputDTO hechoConCambios = solicitud.getSolicitudDehecho();
                                
                                return categoriaService.obtenerCategorias()
                                        .collectList()
                                        .flatMap(categorias -> {
                                            // Formatear fecha para el input date (YYYY-MM-DD)
                                            String fechaFormateada = null;
                                            if (hechoConCambios.getFechaAcontecimiento() != null) {
                                                try {
                                                    LocalDateTime fecha = LocalDateTime.parse(hechoConCambios.getFechaAcontecimiento());
                                                    fechaFormateada = fecha.toLocalDate().toString();
                                                } catch (Exception e) {
                                                    String fechaStr = hechoConCambios.getFechaAcontecimiento();
                                                    if (fechaStr.length() >= 10) {
                                                        fechaFormateada = fechaStr.substring(0, 10);
                                                    }
                                                }
                                            }
                                            
                                            model.addAttribute("hecho", hechoConCambios);
                                            model.addAttribute("fechaFormateada", fechaFormateada);
                                            model.addAttribute("categorias", categorias);
                                            model.addAttribute("solicitudId", solicitudId);
                                            return Mono.just("aceptarConModificaciones");
                                        });
                            });
                })
                .switchIfEmpty(Mono.just("redirect:/error/404"));
    }

    /**
     * Crear solicitud de modificación de un hecho propio (solo si tiene menos de 7 días)
     */
    @PostMapping("/{idHecho}/actualizar")
    public Mono<String> actualizarHecho(
            @PathVariable Long idHecho,
            @ModelAttribute HechoInputDTO hechoActualizado,
            @RequestParam("imagenes") List<MultipartFile> fotos,
            Authentication authentication
    ) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return Mono.just("redirect:/login");
        }

        return contribuyenteService.obtenerContribuyentePorEmail(email)
                .flatMap(contribuyenteDTO ->
                        hechosService.obtenerHechoPorId(idHecho)
                                .flatMap(hecho -> {
                                    // Verificar pertenencia y plazo
                                    if (!hecho.getIdContribuyente().equals(contribuyenteDTO.getIdContribuyente())) {
                                        return Mono.just("redirect:/error/403");
                                    }

                                    if (!hecho.puedeSerEditado()) {
                                        return Mono.just("redirect:/hechos/mis-hechos?error=tiempoExpirado");
                                    }

                                    // Establecer el contribuyente
                                    hechoActualizado.setIdContribuyente(contribuyenteDTO.getIdContribuyente());
                                    
                                    SolicitudDeModificacionDTO solicitudDTO = SolicitudDeModificacionDTO.builder()
                                            .idHecho(idHecho)
                                            .solicitudDehecho(hechoActualizado)
                                            .estado(EstadoModificacion.PENDIENTE)
                                            .build();
                                    
                                    // Crear solicitud normal
                                    return solicitudesService.crearSolicitudDeModificacion(solicitudDTO)
                                            .thenReturn("redirect:/hechos/mis-hechos?success=solicitudCreada");
                                })
                )
                .switchIfEmpty(Mono.just("redirect:/error/404"))
                .onErrorResume(error -> {
                    System.err.println("Error al procesar solicitud de modificación: " + error.getMessage());
                    return Mono.just("redirect:/hechos/mis-hechos?error=solicitudModificacion");
                });
    }

    /**
     * Aceptar con modificaciones - endpoint para administradores
     */
    @PostMapping("/solicitudes/{solicitudId}/aceptar-con-sugerencia")
    public Mono<String> aceptarConSugerencia(
            @PathVariable Long solicitudId,
            @ModelAttribute HechoInputDTO hechoActualizado,
            @RequestParam("imagenes") List<MultipartFile> fotos,
            Authentication authentication
    ) {
        String email = AuthenticationUtils.obtenerEmail(authentication);
        if (email == null) {
            return Mono.just("redirect:/login");
        }

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!esAdmin) {
            return Mono.just("redirect:/error/403");
        }

        return contribuyenteService.obtenerContribuyentePorEmail(email)
                .flatMap(contribuyenteDTO -> {
                    return solicitudesService.buscarSolicitudPorIdComoAdmin(solicitudId, contribuyenteDTO.getIdContribuyente())
                            .flatMap(solicitudOriginal -> {
                                // Establecer el contribuyente original del hecho
                                hechoActualizado.setIdContribuyente(solicitudOriginal.getSolicitudDehecho().getIdContribuyente());
                                
                                SolicitudDeModificacionDTO solicitudConSugerencia = SolicitudDeModificacionDTO.builder()
                                        .idHecho(solicitudOriginal.getIdHecho())
                                        .solicitudDehecho(hechoActualizado)
                                        .estado(EstadoModificacion.ACEPTADO_CON_SUGERENCIA)
                                        .build();
                                
                                return solicitudesService.aceptarConSugerencia(1L, solicitudId, contribuyenteDTO.getIdContribuyente(), solicitudConSugerencia)
                                        .thenReturn("redirect:/solicitudes/pendientes?success=aceptadoConSugerencia");
                            });
                })
                .onErrorResume(error -> {
                    System.err.println("Error al aceptar con sugerencia: " + error.getMessage());
                    return Mono.just("redirect:/solicitudes/pendientes?error=aceptarConSugerencia");
                });
    }
}
=======
}

 */
>>>>>>> Entrega_05:frontend/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/viejos/HechosController.java
