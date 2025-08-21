package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ISolicitudService;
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

    @Override
    @PostMapping(PATH_SOLICITUDES)
    public Mono<SolicitudDeEliminacionOutputDTO> create(@Valid @RequestBody SolicitudDeEliminacionInputDTO solicitud) {
        return solicitudService.create(solicitud); }

    @Override
    @PatchMapping(PATH_SOLICITUDES + "/{id}/aceptacion")
    public Mono<SolicitudDeEliminacionOutputDTO> accept(@PathVariable Long id) {
        return solicitudService.accept(id);
    }

    @Override
    @PatchMapping(PATH_SOLICITUDES + "/{id}/cancelacion")
        public Mono<SolicitudDeEliminacionOutputDTO> decline(@PathVariable Long id){
        return solicitudService.decline(id);
    }

    @Override
    public Mono<SolicitudDeEliminacionOutputDTO> findById(@PathVariable Long id) {
        return null;
    }

    @Override
    @GetMapping(PATH_SOLICITUDES)
    public Mono<List<SolicitudDeEliminacionOutputDTO>> findAll() {
        return solicitudService.findAll();
    }
}