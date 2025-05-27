package ar.edu.utn.frba.dds.metaMapa.controller.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISolicitudService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import ar.edu.utn.frba.dds.metaMapa.controller.ISolicitudController;
import ar.edu.utn.frba.dds.MetaMapa.solicitud.SolicitudDeEliminacion;
import reactor.core.publisher.Mono;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import ar.edu.utn.frba.dds.MetaMapa.solicitud.EstadoSolicitud;

import java.util.List;

@Controller
@RequestMapping("/api/agregacion")
public class SolicitudController implements ISolicitudController {
    private final String PATH_SOLICITUDES = "/solicitudes";
    private final ISolicitudService solicitudService;

    public SolicitudController(ISolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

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
    public Mono<List<SolicitudDeEliminacionDTO>> findAll() {
        return null;
    }

}