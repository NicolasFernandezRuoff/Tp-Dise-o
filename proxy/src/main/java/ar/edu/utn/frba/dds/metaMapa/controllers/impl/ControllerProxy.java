package ar.edu.utn.frba.dds.metaMapa.controllers.impl;


import ar.edu.utn.frba.dds.metaMapa.controllers.IControllerProxy;
import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.fuente.FuenteDTOInput;
import ar.edu.utn.frba.dds.metaMapa.services.IProxyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@RestController
@RequestMapping("/api/proxies/fuentes")
public class ControllerProxy implements IControllerProxy {

    @Autowired
    private IProxyService proxyService;

    @Override
    @GetMapping("/test")
    public String test() {
        return "OK!";
    }


    @Override
    @GetMapping("/{id}/hechos")
    public Flux<HechoDTO> obtenerHechosAPI(
            @PathVariable Long id,
            @ModelAttribute HechoFiltroDTO filtros) {
        filtros.setId(id);
        return this.proxyService.obtenerHechos(id, filtros);

    }

    @Override
    @PostMapping("")
    public Mono<Void> agregarFuente(@RequestBody FuenteDTOInput fuenteDTOInput) {
        return this.proxyService.agregarFuente(fuenteDTOInput);
    }

    @Override
    @GetMapping("/{idFuente}/hechos/{idHecho}")
    public Mono<HechoDTO> obtenerHechoPorId(
            @PathVariable Long idFuente,
            @PathVariable Long idHecho
    ){
        return this.proxyService.obtenerHechoPorId(idFuente,idHecho);
    }


    @Override
    @GetMapping("/{idFuente}/colecciones")
    public Flux<ColeccionesOutputDTO> obtenerColeccionesPorIdMetaMapa(
            @RequestParam Long idFuente
    ) {
        return proxyService.obtenerColeccionesPorIdMetaMapa(idFuente);
    }

    // GET /colecciones/:identificador/ hechos
    // Solicito los hechos asociados a un ID de una coleccion
    @Override
    @GetMapping("/{idFuente}/colecciones/{idColeccion}/hechos")
    public Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(
            @RequestParam Long idFuente,
            @RequestParam Long idColeccion
    ) {
        return proxyService.obtenerHechosPorIdMetaMapaYIdColeccion(idFuente, idColeccion);
    }

    // POST /solicitudes
    // Crea una solicitud de eliminacion con los datos que tenga en el JSON
    @Override
    @PostMapping("/{idFuente}/solicitudes")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Void> generarSolicitudDeEliminacion(
            @RequestParam Long idFuente,
            @RequestBody SolicitudDeEliminacionDTO solicitudEliminacionDTO
    ){
        return  proxyService.generarSolicitudDeEliminacion(idFuente, solicitudEliminacionDTO);
    }

}
