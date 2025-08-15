package ar.edu.utn.frba.dds.metaMapa.controller.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISolicitudService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import ar.edu.utn.frba.dds.metaMapa.controller.ISolicitudController;
import reactor.core.publisher.Mono;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/agregacion")
public class SolicitudController implements ISolicitudController {
    private final String PATH_SOLICITUDES = "/solicitudes";
    private final ISolicitudService solicitudService;

    public SolicitudController(ISolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    //TODO al momento que se cree una nueva solicitud habría que considerar que un mismo usuario no pueda solicitar
    // la eliminacion de un mismo hecho
    @Override
    @PostMapping(PATH_SOLICITUDES)
    public Mono<SolicitudDeEliminacionDTO> create(@Valid @RequestBody SolicitudDeEliminacionDTO solicitud) {
        return solicitudService.create(solicitud);
    }

    @Override
    @PatchMapping(PATH_SOLICITUDES + "/{id}/aceptacion")
    public Mono<SolicitudDeEliminacionDTO> accept(@PathVariable Long id) {
        return solicitudService.accept(id);
    }

    @Override
    @PatchMapping(PATH_SOLICITUDES + "/{id}/cancelacion")
        public Mono<SolicitudDeEliminacionDTO> decline(@PathVariable Long id){
        return solicitudService.decline(id);
    }

    @Override
    public Mono<SolicitudDeEliminacionDTO> findById(@PathVariable Long id) {
        return null;
    }

    @Override
    @GetMapping(PATH_SOLICITUDES)
    public Mono<List<SolicitudDeEliminacionDTO>> findAll() {
        return solicitudService.findAll();
    }

}