package ar.edu.utn.frba.dds.metaMapa.controllers.impl;


import ar.edu.utn.frba.dds.metaMapa.controllers.IControllerProxy;
import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Fuente.FuenteDTOInput;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.IProxyService;
import jakarta.validation.Valid;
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
    public Mono<Long> agregarFuente(@RequestBody FuenteDTOInput fuenteDTOInput) {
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
    public Flux<ColeccionOutputDTO> obtenerColeccionesPorIdMetaMapa(
            @PathVariable Long idFuente
    ) {
        return proxyService.obtenerColeccionesPorIdMetaMapa(idFuente);
    }

    @Override
    @GetMapping("/{idFuente}/colecciones/{idColeccion}/hechos")
    public Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(
            @PathVariable Long idFuente,
            @PathVariable Long idColeccion
    ) {
        System.out.println("Entre al controller");
        return proxyService.obtenerHechosPorIdMetaMapaYIdColeccion(idFuente, idColeccion);
    }


    @Override
    @PostMapping("/{idFuente}/solicitudes")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Void> generarSolicitudDeEliminacion1(
            @PathVariable Long idFuente,
            @Valid @RequestBody SolicitudDeEliminacionDTO solicitudEliminacionDTO
    ){
        return proxyService.generarSolicitudDeEliminacion(idFuente, solicitudEliminacionDTO);
    }

}
