package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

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
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/dinamicas/fuentes")
public class DinamicaController implements IDinamicaController {

    @Autowired
    private IDinamicaService dinamicaService;

    @PreAuthorize("permitAll()")
    @Override
    @GetMapping("{idFuente}/hechos")
    public Flux<HechoDTO> obtenerHechos(
            @PathVariable Long idFuente,
            @RequestParam(name = "lastUpdate", required = false) String updateAt
    ){
        LocalDateTime fechaActualizacion = null;
        if (updateAt != null) {
            fechaActualizacion = LocalDateTime.parse(updateAt);
        }
        return this.dinamicaService.obtenerHechos(fechaActualizacion);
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
            @RequestPart(value = "file", required = false) Flux<FilePart> imagenes
    ) throws JsonProcessingException {
        System.out.println("=== [DINÁMICA CONTROLLER] Recibiendo hecho ===");
        System.out.println("ID Fuente: " + idFuente);
        System.out.println("Hecho JSON recibido: " + hechoJson);
        
        HechoInputDTO hecho = new ObjectMapper().readValue(hechoJson, HechoInputDTO.class);
        System.out.println("HechoInputDTO parseado: " + hecho);
        System.out.println("  - Título: " + hecho.getTitulo());
        System.out.println("  - Descripción: " + (hecho.getDescripcion() != null ? hecho.getDescripcion().substring(0, Math.min(50, hecho.getDescripcion().length())) + "..." : "null"));
        System.out.println("  - Categoría: " + (hecho.getCategoria() != null ? hecho.getCategoria().getCategoria() : "null"));
        System.out.println("  - ID Contribuyente: " + hecho.getIdContribuyente());
        System.out.println("  - Fecha Acontecimiento: " + hecho.getFechaAcontecimiento());
        
        if (imagenes == null) {
            System.out.println("No hay imágenes en el request");
            return this.dinamicaService.cargarHecho(hecho, null)
                    .doOnSuccess(hechoDTO -> System.out.println(" [DINÁMICA CONTROLLER] Hecho creado exitosamente (sin imágenes)"))
                    .doOnError(err -> System.err.println(" [DINÁMICA CONTROLLER] Error al crear hecho: " + err.getMessage()));
        }
        
        // Filtrar solo las partes que son realmente FilePart
        return imagenes
                .ofType(FilePart.class)
                .collectList()
                .flatMap(list -> {
                    System.out.println("Imágenes recibidas: " + list.size());
                    list.forEach(img -> System.out.println("  - Imagen: " + img.filename()));
                    return this.dinamicaService.cargarHecho(hecho, list.isEmpty() ? null : list);
                })
                .doOnSuccess(hechoDTO -> System.out.println(" [DINÁMICA CONTROLLER] Hecho creado exitosamente con " + (hechoDTO.getMultimedia() != null ? hechoDTO.getMultimedia().size() : 0) + " imagen(es)"))
                .doOnError(err -> System.err.println(" [DINÁMICA CONTROLLER] Error al crear hecho: " + err.getMessage()));
    }

    @Override
    @PutMapping(value = "{idFuente}/hechos/{idHecho}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<HechoDTO> actualizarHecho(
            @PathVariable Long idFuente,
            @PathVariable Long idHecho,
            @RequestPart("hecho") String hechoJson,
            @RequestPart(value = "file", required = false) Flux<FilePart> imagenes
    ) throws JsonProcessingException {
        System.out.println("=== [DINÁMICA CONTROLLER] Actualizando hecho ===");
        System.out.println("ID Fuente: " + idFuente);
        System.out.println("ID Hecho: " + idHecho);
        System.out.println("Hecho JSON recibido: " + hechoJson);
        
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
            @RequestBody SolicitudDeModificacionDTO solicitud
    ){
        System.out.println("Solicitud que llego " + solicitud);
        return this.dinamicaService.generarSolicitud(solicitud);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @GetMapping("{idFuente}/solicitudes")
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudes(
            @PathVariable Long idFuente,
            @RequestParam Long idAdministrador
    ){
        return this.dinamicaService.obtenerSolicitudes(idAdministrador);
    }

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
            @RequestParam Long idAdministrador
    ){
        return this.dinamicaService.aceptarSolicitudes(idAdministrador, idSolicitud);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @PostMapping("{idFuente}/solicitudes/{idSolicitud}/rechazo")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDeModificacionDTO> rechazarSolicitudes(
            @PathVariable Long idFuente,
            @PathVariable Long idSolicitud,
            @RequestParam Long idAdministrador
    ){
        return this.dinamicaService.rechazarSolicitudes(idAdministrador, idSolicitud);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @PostMapping("{idFuente}/solicitudes/{idSolicitud}/sugerencia")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDeModificacionDTO> aceptarSolicitudesConSugerencia(
            @PathVariable Long idFuente,
            @PathVariable Long idSolicitud,
            @RequestParam Long idAdministrador,
            @RequestBody SolicitudDeModificacionDTO solicitudSugerida
    ){
        return this.dinamicaService.aceptarSolicitudesConSugerencia(idAdministrador, idSolicitud, solicitudSugerida);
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
    public ContribuyenteDTO obtenerContribuyentePorId(
            @PathVariable Long idContribuyente
    ) {
        System.out.println("=== DINÁMICAS: Buscando contribuyente por ID: " + idContribuyente + " ===");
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
    }

    @PreAuthorize("permitAll()")
    @Override
    @GetMapping("contribuyentes/email/{email}")
    public ContribuyenteDTO obtenerContribuyentePorEmail(
            @PathVariable String email
    ) {
        // Decodificar el email de la URL y normalizar espacios
        String emailNormalizado = email.replace("+", " ").trim();
        System.out.println("=== DINÁMICAS: Buscando contribuyente por email: '" + email + "' (normalizado: '" + emailNormalizado + "') ===");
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
    }


}