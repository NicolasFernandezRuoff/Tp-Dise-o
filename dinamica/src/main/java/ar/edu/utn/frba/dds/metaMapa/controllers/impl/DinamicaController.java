package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.controllers.IDinamicaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.contribuyentes.Contribuyente;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.ContribuyenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.services.IDinamicaService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/dinamicas/fuentes")
public class DinamicaController implements IDinamicaController {

    private final IDinamicaService dinamicaService;

    public DinamicaController(IDinamicaService dinamicaService) {
        this.dinamicaService = dinamicaService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @GetMapping("{idFuente}/usuarios/{idAdmin}/solicitudes-gestionadas")
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudesModificacionGestionadasPor(@PathVariable Long idAdmin,
                                                                                         @PathVariable String idFuente) {
        return this.dinamicaService.obtenerSolicitudesModificacionGestionadasPor(idAdmin);
    }

    @PreAuthorize("permitAll()")
    @Override
    @GetMapping("{idFuente}/hechos")
    public Flux<HechoDTO> obtenerHechos(
            @PathVariable Long idFuente,
            @RequestParam(name = "lastUpdate", required = false) String updateAt,
            Authentication authentication
    ){
        LocalDateTime fechaActualizacion = null;
        if (updateAt != null) {
            fechaActualizacion = LocalDateTime.parse(updateAt);
        }
        
        // Si hay autenticación, filtrar por contribuyente del usuario autenticado
        if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
            Jwt jwt = (Jwt) authentication.getPrincipal();
            String email = jwt.getClaimAsString("email");
            System.out.println("=== [DINÁMICA CONTROLLER] Usuario autenticado detectado. Email: " + email);
            
            if (email != null) {
                try {
                    // Obtener ID del usuario desde auth-sso
                    UserRegisterOutputDTO usuarioAuthSSO = 
                        this.dinamicaService.obtenerUsuarioDesdeAuthSSO(email);
                    
                    if (usuarioAuthSSO != null && usuarioAuthSSO.getId() != null) {
                        System.out.println("=== [DINÁMICA CONTROLLER] Usuario encontrado en auth-sso. ID: " + usuarioAuthSSO.getId());
                        // Buscar hechos por ID del usuario de auth-sso
                        return this.dinamicaService.obtenerHechosPorContribuyente(usuarioAuthSSO.getId(), fechaActualizacion);
                    } else {
                        System.out.println("=== [DINÁMICA CONTROLLER] No se pudo obtener ID del usuario desde auth-sso. Retornando lista vacía.");
                        return Flux.empty();
                    }
                } catch (Exception e) {
                    System.out.println("=== [DINÁMICA CONTROLLER] Error al obtener usuario desde auth-sso con email: " + email + ". Retornando lista vacía.");
                    System.out.println("  - Error: " + e.getMessage());
                    // Si no se encuentra el usuario, retornar lista vacía (para "Mis Hechos" no debe mostrar nada)
                    return Flux.empty();
                }
            } else {
                System.out.println("=== [DINÁMICA CONTROLLER] No se pudo obtener email del token JWT. Retornando lista vacía.");
                // Si no se puede obtener el email del token, retornar lista vacía
                return Flux.empty();
            }
        }
        
        return dinamicaService.obtenerHechos(fechaActualizacion);
    }

    @PreAuthorize("permitAll()")
    @Override
    @GetMapping("{idFuente}/hechos/{idHechos}")
    public Mono<HechoDTO> obtenerHechosPorId(
            @PathVariable Long idFuente,
            @PathVariable Long idHechos
            ){
        return this.dinamicaService.obtenerHechosPorId(idHechos);
    }


    @PreAuthorize("permitAll()")
    @Override
    @PostMapping(value = "{idFuente}/hechos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<HechoDTO> crearHecho(
            @PathVariable Long idFuente,
            @RequestPart("hecho") String hechoJson,
            @RequestPart(value = "file", required = false) Flux<FilePart> imagenes,
            Authentication authentication
    ) throws JsonProcessingException {
        System.out.println("=== [DINÁMICA CONTROLLER] Recibiendo hecho ===");
        System.out.println("ID Fuente: " + idFuente);
        System.out.println("Hecho JSON recibido: " + hechoJson);
        
        HechoInputDTO hecho = new ObjectMapper().readValue(hechoJson, HechoInputDTO.class);
        System.out.println("HechoInputDTO parseado: " + hecho);
        System.out.println("  - Título: " + hecho.getTitulo());
        System.out.println("  - Descripción: " + (hecho.getDescripcion() != null ? hecho.getDescripcion().substring(0, Math.min(50, hecho.getDescripcion().length())) + "..." : "null"));
        System.out.println("  - Categoría: " + (hecho.getCategoria() != null ? hecho.getCategoria() : "null"));
        System.out.println("  - ID Contribuyente recibido: " + hecho.getIdContribuyente());
        System.out.println("  - Fecha Acontecimiento: " + hecho.getFechaAcontecimiento());
        
        // Si hay autenticación, extraer email del token y buscar contribuyente
        Mono<HechoInputDTO> hechoConContribuyenteMono;
        if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
            Jwt jwt = (Jwt) authentication.getPrincipal();
            String email = jwt.getClaimAsString("email");
            System.out.println("  - Usuario autenticado detectado. Email del token: " + email);
            
            // Si el JWT tiene email, obtener ID del usuario desde auth-sso
            if (email != null && !email.trim().isEmpty()) {
                hechoConContribuyenteMono = Mono.fromCallable(() -> {
                    try {
                        // Obtener ID del usuario desde auth-sso
                        ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.UserRegisterOutputDTO usuarioAuthSSO = 
                            this.dinamicaService.obtenerUsuarioDesdeAuthSSO(email);
                        
                        if (usuarioAuthSSO != null && usuarioAuthSSO.getId() != null) {
                            hecho.setIdContribuyente(usuarioAuthSSO.getId()); // ID del usuario de auth-sso
                            hecho.setEmailContribuyente(email); // Email del JWT (igual que usa para buscar)
                            System.out.println("  - ID Usuario (auth-sso) asignado desde token: " + usuarioAuthSSO.getId());
                            System.out.println("  - Email: " + email);
                        } else {
                            System.out.println("  - No se pudo obtener usuario desde auth-sso, guardando como anónimo");
                            hecho.setIdContribuyente(null);
                            hecho.setEmailContribuyente(null);
                        }
                        return hecho;
                    } catch (Exception e) {
                        System.out.println("  - Error al obtener usuario desde auth-sso: " + e.getMessage());
                        System.out.println("  - Guardando hecho como anónimo (sin contribuyente)");
                        hecho.setIdContribuyente(null); // Asegurar que sea null para hecho anónimo
                        return hecho;
                    }
                }).subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic());
            } else {
                // JWT sin email - hecho anónimo
                System.out.println("  - JWT sin email, guardando hecho como anónimo");
                hecho.setIdContribuyente(null);
                hechoConContribuyenteMono = Mono.just(hecho);
            }
        } else {
            System.out.println("  - Usuario no autenticado, guardando hecho como anónimo");
            hecho.setIdContribuyente(null);
            hechoConContribuyenteMono = Mono.just(hecho);
        }
        
        Mono<List<FilePart>> imagenesListMono = (imagenes == null) 
            ? Mono.just(java.util.Collections.emptyList())
            : imagenes.ofType(FilePart.class).collectList();
        
        return hechoConContribuyenteMono
                .flatMap(hechoFinal -> imagenesListMono.flatMap(list -> {
                    if (list.isEmpty()) {
                        System.out.println("No hay imágenes en el request");
                        return this.dinamicaService.cargarHecho(hechoFinal, null)
                                .doOnSuccess(hechoDTO -> System.out.println(" [DINÁMICA CONTROLLER] Hecho creado exitosamente (sin imágenes)"))
                                .doOnError(err -> System.err.println(" [DINÁMICA CONTROLLER] Error al crear hecho: " + err.getMessage()));
                    } else {
                        System.out.println("Imágenes recibidas: " + list.size());
                        list.forEach(img -> System.out.println("  - Imagen: " + img.filename()));
                        return this.dinamicaService.cargarHecho(hechoFinal, list)
                                .doOnSuccess(hechoDTO -> System.out.println(" [DINÁMICA CONTROLLER] Hecho creado exitosamente con " + (hechoDTO.getMultimedia() != null ? hechoDTO.getMultimedia().size() : 0) + " imagen(es)"))
                                .doOnError(err -> System.err.println(" [DINÁMICA CONTROLLER] Error al crear hecho: " + err.getMessage()));
                    }
                }));
    }

    @Override
    @PutMapping(value = "{idFuente}/hechos/{idHecho}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<HechoDTO> actualizarHecho(
            @PathVariable Long idFuente,
            @PathVariable Long idHecho,
            @RequestPart("hecho") String hechoJson,
            @RequestPart(value = "file", required = false) Flux<FilePart> imagenes
    ) throws JsonProcessingException {
        
        HechoInputDTO hecho = new ObjectMapper().readValue(hechoJson, HechoInputDTO.class);
        System.out.println("HechoInputDTO parseado: " + hecho);
        
        if (imagenes == null) {
            System.out.println("No hay imágenes en el request");
            return this.dinamicaService.actualizarHecho(idHecho, hecho, null)
                    .doOnSuccess(hechoDTO -> System.out.println(" [DINÁMICA CONTROLLER] Hecho actualizado exitosamente (sin imágenes)"))
                    .doOnError(err -> {
                        System.err.println(" [DINÁMICA CONTROLLER] Error al actualizar hecho: " + err.getMessage());
                        err.printStackTrace();
                    });
        }
        
        return imagenes
                .ofType(FilePart.class)
                .collectList()
                .flatMap(list -> {
                    System.out.println("Imágenes recibidas: " + list.size());
                    return this.dinamicaService.actualizarHecho(idHecho, hecho, list.isEmpty() ? null : list);
                })
                .doOnSuccess(hechoDTO -> System.out.println(" [DINÁMICA CONTROLLER] Hecho actualizado exitosamente"))
                .doOnError(err -> {
                    System.err.println(" [DINÁMICA CONTROLLER] Error al actualizar hecho: " + err.getMessage());
                    err.printStackTrace();
                });
    }


    @PreAuthorize("permitAll()")
    @Override
    @PostMapping( "{idFuente}/solicitudes") //TODO comvertirlo a patch cuando haya base de datos (poder pasarlke parametro esfecificos)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDeModificacionDTO> crearSolicitud(
            @PathVariable Long idFuente,
            @RequestBody SolicitudDeModificacionDTO solicitud,
            Authentication authentication
    ){
        System.out.println("Solicitud que llego " + solicitud);
        return this.dinamicaService.generarSolicitud(solicitud, obtenerIdDeUsuario(authentication));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CONTRIBUYENTE')")
    @Override
    @GetMapping("{idFuente}/solicitudes")
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudes(
            @PathVariable Long idFuente
    ){
        return this.dinamicaService.obtenerSolicitudes();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CONTRIBUYENTE')")
    @Override
    @GetMapping("{idFuente}/solicitudes/contribuyente/{idContribuyente}")
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudesPorContribuyente(
            @PathVariable Long idFuente,
            @PathVariable Long idContribuyente
    ){
        return this.dinamicaService.obtenerSolicitudesPorContribuyente(idContribuyente);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @GetMapping("{idFuente}/solicitudes/{idsolicitud}")
    public Mono<SolicitudDeModificacionDTO> obtenerSolicitudPorId(
            @PathVariable Long idFuente,
            @PathVariable Long idsolicitud,
            @RequestParam Long idAdministrador
    ){
        return this.dinamicaService.obtenerSolicitudesPorId(idAdministrador, idsolicitud);
    }

    @Override
    @GetMapping("{idFuente}/solicitudes/{idsolicitud}/contribuyente/{idContribuyente}")
    public Mono<SolicitudDeModificacionDTO> obtenerSolicitudPorIdParaContribuyente(
            @PathVariable Long idFuente,
            @PathVariable Long idsolicitud,
            @PathVariable Long idContribuyente
    ){
        return this.dinamicaService.obtenerSolicitudesPorIdParaContribuyente(idContribuyente, idsolicitud);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @PostMapping("{idFuente}/solicitudes/{idSolicitud}/aceptacion")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDeModificacionDTO> aceptarSolicitudes(
            @PathVariable Long idFuente,
            @PathVariable Long idSolicitud,
            Authentication authentication
    ){
        return this.dinamicaService.aceptarSolicitudes(obtenerIdDeUsuario(authentication), idSolicitud);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @PostMapping("{idFuente}/solicitudes/{idSolicitud}/rechazo")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDeModificacionDTO> rechazarSolicitudes(
            @PathVariable Long idFuente,
            @PathVariable Long idSolicitud,
            Authentication authentication
    ){
        return this.dinamicaService.rechazarSolicitudes(obtenerIdDeUsuario(authentication), idSolicitud);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @PostMapping("{idFuente}/solicitudes/{idSolicitud}/sugerencia")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDeModificacionDTO> aceptarSolicitudesConSugerencia(
            @PathVariable Long idFuente,
            @PathVariable Long idSolicitud,
            @RequestBody SolicitudDeModificacionDTO solicitudSugerida,
            Authentication authentication
    ){
        return this.dinamicaService.aceptarSolicitudesConSugerencia(obtenerIdDeUsuario(authentication), idSolicitud, solicitudSugerida);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @PatchMapping("{idFuente}/hechos/{idHecho}/eliminacion")
    public Mono<HechoDTO> eliminarHecho(
            @PathVariable Long idFuente,
            @PathVariable Long idHecho
    ){
        return this.dinamicaService.eliminarHecho(idHecho);
    }

    @PreAuthorize("permitAll()")
    @Override
    @PostMapping("contribuyentes")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ContribuyenteDTO> crearUsuario(
            @RequestBody ContribuyenteDTO contribuyenteDTO
    ){
        System.out.println("=== DINÁMICAS: Recibiendo petición para crear contribuyente ===");
        System.out.println("DTO recibido: " + contribuyenteDTO);
        return this.dinamicaService.crearContribuyente(contribuyenteDTO)
                .map(contribuyente -> {
                    System.out.println("Contribuyente creado con ID: " + contribuyente.getIdContribuyente());
                    // Convertir Contribuyente a DTO para retornar
                    ContribuyenteDTO dto = new ContribuyenteDTO();
                    dto.setIdContribuyente(contribuyente.getIdContribuyente());
                    dto.setNombre(contribuyente.getNombre());
                    dto.setApellido(contribuyente.getApellido());
                    dto.setEmail(contribuyente.getEmail());
                    dto.setContraseña(contribuyente.getContraseña());
                    dto.setRol(contribuyente.getRol());
                    dto.setPermisos(contribuyente.getPermisos());
                    System.out.println("Retornando DTO: " + dto);
                    return dto;
                });
    }

    @PreAuthorize("permitAll()")
    @Override
    @GetMapping("contribuyentes/id/{idContribuyente}")
    public Mono<ContribuyenteDTO> obtenerContribuyentePorId(
            @PathVariable Long idContribuyente
    ) {
        System.out.println("=== DINÁMICAS: Buscando contribuyente por ID: " + idContribuyente + " ===");
        return Mono.fromCallable(() -> {
            Contribuyente contribuyente = this.dinamicaService.obtenerContribuyentePorId(idContribuyente);
            // Convertir a DTO
            ContribuyenteDTO dto = new ContribuyenteDTO();
            dto.setIdContribuyente(contribuyente.getIdContribuyente());
            dto.setNombre(contribuyente.getNombre());
            dto.setApellido(contribuyente.getApellido());
            dto.setEmail(contribuyente.getEmail());
            dto.setContraseña(contribuyente.getContraseña());
            dto.setRol(contribuyente.getRol());
            dto.setPermisos(contribuyente.getPermisos());
            System.out.println("Contribuyente encontrado: " + dto);
            return dto;
        }).subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic());
    }

    /**
     * @deprecated Este endpoint debería usar el token JWT para obtener el email del usuario autenticado.
     * En su lugar, use el token JWT en el header Authorization y el sistema extraerá automáticamente
     * el email del token. Este endpoint se mantiene solo para compatibilidad hacia atrás.
     */
    @Deprecated
    @PreAuthorize("permitAll()")
    @Override
    @GetMapping("contribuyentes/email/{email}")
    public Mono<ContribuyenteDTO> obtenerContribuyentePorEmail(
            @PathVariable String email
    ) {
        // Decodificar el email de la URL y normalizar espacios
        String emailNormalizado = email.replace("+", " ").trim();
        System.out.println("=== DINÁMICAS: [DEPRECATED] Buscando contribuyente por email: '" + email + "' (normalizado: '" + emailNormalizado + "') ===");
        System.out.println("ADVERTENCIA: Este endpoint está deprecado. Use el token JWT en su lugar.");
        return Mono.fromCallable(() -> {
            Contribuyente contribuyente = this.dinamicaService.obtenerContribuyentePorEmail(emailNormalizado);
            // Convertir a DTO
            ContribuyenteDTO dto = new ContribuyenteDTO();
            dto.setIdContribuyente(contribuyente.getIdContribuyente());
            dto.setNombre(contribuyente.getNombre());
            dto.setApellido(contribuyente.getApellido());
            dto.setEmail(contribuyente.getEmail());
            dto.setContraseña(contribuyente.getContraseña());
            dto.setRol(contribuyente.getRol());
            dto.setPermisos(contribuyente.getPermisos());
            System.out.println("Contribuyente encontrado: " + dto);
            return dto;
        }).subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic());
    }

    private Long obtenerIdDeUsuario(Authentication authentication) {
        JwtAuthenticationToken token = (JwtAuthenticationToken) authentication;
        return (Long) token.getTokenAttributes().get("id");
    }

}