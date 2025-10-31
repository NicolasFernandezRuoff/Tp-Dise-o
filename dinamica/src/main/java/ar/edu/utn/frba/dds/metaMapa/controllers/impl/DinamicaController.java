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
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/dinamicas/fuentes")
public class DinamicaController implements IDinamicaController {

    @Autowired
    private IDinamicaService dinamicaService;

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

    @Override
    @GetMapping("{idFuente}/hechos/{idHechos}")
    public Mono<HechoDTO> obtenerHechosPorId(
            @PathVariable Long idFuente,
            @PathVariable Long idHechos
            ){
        return this.dinamicaService.obtenerHechosPorId(idHechos);
    }


    @Override
    @PostMapping(value = "{idFuente}/hechos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<HechoDTO> crearHecho(
            @PathVariable Long idFuente,
            @RequestPart("hecho") String hechoJson,
            @RequestPart(value = "file", required = false) Flux<FilePart> imagenes
    ) throws JsonProcessingException {
        System.out.println("=== DINÁMICA: Recibiendo hecho desde frontend ===");
        HechoInputDTO hecho = new ObjectMapper().readValue(hechoJson, HechoInputDTO.class);
        System.out.println("HechoInputDTO recibido: " + hecho);
        System.out.println("Categoría recibida: " + hecho.getCategoria());
        if (imagenes == null) {
            return this.dinamicaService.cargarHecho(hecho, null);
        }
        // Filtrar solo las partes que son realmente FilePart
        return imagenes
                .ofType(FilePart.class)
                .collectList()
                .flatMap(list -> {
                    System.out.println("Imágenes recibidas: " + list.size());
                    return this.dinamicaService.cargarHecho(hecho, list.isEmpty() ? null : list);
                });
    }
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

    @Override
    @GetMapping("{idFuente}/solicitudes")
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudes(
            @PathVariable Long idFuente,
            @RequestParam Long idAdministrador
    ){
        return this.dinamicaService.obtenerSolicitudes(idAdministrador);
    }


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
    @PostMapping("{idFuente}/solicitudes/{idSolicitud}/aceptacion")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<SolicitudDeModificacionDTO> aceptarSolicitudes(
            @PathVariable Long idFuente,
            @PathVariable Long idSolicitud,
            @RequestParam Long idAdministrador
    ){
        return this.dinamicaService.aceptarSolicitudes(idAdministrador, idSolicitud);
    }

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

    @Override
    @PatchMapping("{idFuente}/hechos/{idHecho}/eliminacion")
    public Mono<HechoDTO> eliminarHecho(
            @PathVariable Long idFuente,
            @PathVariable Long idHecho
    ){
        return this.dinamicaService.eliminarHecho(idHecho);
    }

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

    @Override
    @GetMapping("contribuyentes/email/{email}")
    public ContribuyenteDTO obtenerContribuyentePorEmail(
            @PathVariable String email
    ) {
        System.out.println("=== DINÁMICAS: Buscando contribuyente por email: " + email + " ===");
        Contribuyente contribuyente = this.dinamicaService.obtenerContribuyentePorEmail(email);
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