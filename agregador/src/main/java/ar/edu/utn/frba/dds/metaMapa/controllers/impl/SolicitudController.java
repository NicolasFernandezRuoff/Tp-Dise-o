package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ISolicitudController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ICambioDeEstadoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ISolicitudService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/agregacion")
public class SolicitudController implements ISolicitudController {
    private final String PATH_SOLICITUDES = "/solicitudes";
    private final ISolicitudService solicitudService;
    private final ICambioDeEstadoService cambioEstadoService;

    public SolicitudController(ISolicitudService solicitudService, ICambioDeEstadoService cambioEstadoService) {
        this.solicitudService = solicitudService;
        this.cambioEstadoService = cambioEstadoService;
    }

    // No necesita autenticación
    @Override
    @PostMapping(PATH_SOLICITUDES)
    public Mono<SolicitudDeEliminacionOutputDTO> create(@Valid @RequestBody SolicitudDeEliminacionInputDTO solicitud) {
        return solicitudService.create(solicitud);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @PatchMapping(PATH_SOLICITUDES + "/{id}/aceptacion")
    public Mono<SolicitudDeEliminacionOutputDTO> accept(@PathVariable Long id) {
        return cambioEstadoService.accept(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @PatchMapping(PATH_SOLICITUDES + "/{id}/cancelacion")
        public Mono<SolicitudDeEliminacionOutputDTO> decline(@PathVariable Long id){
        return cambioEstadoService.decline(id);
    }

    // TODO: Tengo duda si esto no nos serviría para que un usuario pueda ver su solicitudes en "Pendiente"
    @PreAuthorize("permitAll()")
    @Override
    @GetMapping(PATH_SOLICITUDES + "/{id}")
    public Mono<SolicitudDeEliminacionOutputDTO> findById(@PathVariable Long id) {
        return solicitudService.findById(id);
    }

    // TODO: Tengo duda si esto no nos serviría para que un usuario pueda ver su solicitudes activas
    @PreAuthorize("permitAll()")
    @Override
    @GetMapping(PATH_SOLICITUDES)
    public Mono<List<SolicitudDeEliminacionOutputDTO>> findAll() {
        return solicitudService.findAll();
    }
}