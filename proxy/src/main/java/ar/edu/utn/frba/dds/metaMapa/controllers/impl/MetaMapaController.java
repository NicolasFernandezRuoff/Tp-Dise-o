package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.IMetaMapaController;
import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.services.IMetaMapaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/proxies/metamapa/fuentes") // Exponemos nosotros a las agregador
public class MetaMapaController implements IMetaMapaController {

    @Autowired
    private IMetaMapaService metaMapaService;

    @Override
    @GetMapping("/hechos")
    public Flux<HechoDTO> obtenerHechosMetaMapa(
            @RequestParam(name = "lastUpdate", required = false) String updatedAt
    ){
        LocalDateTime fechaActualizacion = null;
        if (updatedAt != null) {
            fechaActualizacion = LocalDateTime.parse(updatedAt);
        }
        return metaMapaService.obtenerTodosHechosOtroMetaMapa(fechaActualizacion);
    }
    //Para Otros TPs
    // GET/hechos
    //GET http://localhost:8081/proxy/MeteMapa/hechos?baseUrl=http://api.catedra.com&categoria=Derrumbe%20de%20cerro&fecha_reporte_desde=2025-05-01&fecha_reporte_hasta=2025-05-10&ubicacion=Cosquín
    @Override
    @GetMapping("/{idFuente}/hechos") //Despues nos daran una ruta mejor
    public Flux<HechoDTO> obtenerHechosPorIdMetaMapa(
            @PathVariable Long idFuente,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false, name = "fecha_reporte_desde") String fechaReporteDesde,
            @RequestParam(required = false, name = "fecha_reporte_hasta") String fechaReporteHasta,
            @RequestParam(required = false, name = "fecha_acontecimiento_desde") String fechaAcontecimientoDesde,
            @RequestParam(required = false, name = "fecha_acontecimiento_hasta") String fechaAcontecimientoHasta,
            @RequestParam(required = false) String ubicacion
    ){
        System.out.println("Entre a Obtener hechos por id de meteamapata");

        return metaMapaService.obtenerHechosPorIdMetaMapa(
                idFuente, categoria,
                fechaReporteDesde, fechaReporteHasta,
                fechaAcontecimientoDesde, fechaAcontecimientoHasta,
                ubicacion);
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    @Override
    public Mono<Long> agregarPath(
            @RequestParam String baseUrl
    ) {
        return this.metaMapaService.agregarPath(baseUrl);

    }

    // GET /colecciones
    // Solicita todas las colecciones del otro metamapa independientemente de la fuente
    @GetMapping("/{idFuente}/colecciones")
    @Override
    public Flux<ColeccionesOutputDTO> obtenerColeccionesPorIdMetaMapa(
            @RequestParam Long idFuente
    ) {
        return metaMapaService.obtenerColeccionesPorIdMetaMapa(idFuente);
    }

    // GET /colecciones/:identificador/ hechos
    // Solicito los hechos asociados a un ID de una coleccion
    @GetMapping("/{idFuente}/colecciones/{idColeccion}/hechos")
    @Override
    public Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(
            @RequestParam Long idFuente,
            @RequestParam Long idColeccion
    ) {
        return metaMapaService.obtenerHechosPorIdMetaMapaYIdColeccion(idFuente, idColeccion);
    }

    // POST /solicitudes
    // Crea una solicitud de eliminacion con los datos que tenga en el JSON
    @PostMapping("/{idFuente}/solicitudes")
    @ResponseStatus(HttpStatus.CREATED)
    @Override
    public Mono<Void> generarSolicitudDeEliminacion(
            @RequestParam Long idFuente,
            @RequestBody SolicitudDeEliminacionDTO solicitudEliminacionDTO
    ){
        return  metaMapaService.generarSolicitudDeEliminacion(idFuente, solicitudEliminacionDTO);
    }

    @GetMapping("/test")
    @Override
    public String test() {
        return "OK!";
    }
}
