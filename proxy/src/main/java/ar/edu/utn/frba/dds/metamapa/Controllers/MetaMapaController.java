package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudEliminacion;
import ar.edu.utn.frba.dds.metaMapa.services.IMetaMapaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/proxies/metamapa") // Exponemos nosotros a las agregador
public class MetaMapaController {

    @Autowired
    private IMetaMapaService metaMapaService;


    @GetMapping("/hechos")
    public Flux<HechoOutputDTO> obtenerTodosLosHechosMetamapa(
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
    @GetMapping("/{idFuente}/hechos") //Despues nos daran una ruta mejor
    public Flux<HechoOutputDTO> obtenerHechosOtroMetaMapa(
            @PathVariable Integer idFuente,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false, name = "fecha_reporte_desde") String fechaReporteDesde,
            @RequestParam(required = false, name = "fecha_reporte_hasta") String fechaReporteHasta,
            @RequestParam(required = false, name = "fecha_acontecimiento_desde") String fechaAcontecimientoDesde,
            @RequestParam(required = false, name = "fecha_acontecimiento_hasta") String fechaAcontecimientoHasta,
            @RequestParam(required = false) String ubicacion
    ){
        return metaMapaService.obtenerHechosOtroMetaMapa(
                idFuente, categoria,
                fechaReporteDesde, fechaReporteHasta,
                fechaAcontecimientoDesde, fechaAcontecimientoHasta,
                ubicacion);
    }

    @PostMapping("/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Integer> guardarPath(
            @RequestParam String baseUrl
    ){
        return this.metaMapaService.agregarPath(baseUrl);
    }

    // GET /colecciones
    // Solicita todas las colecciones del otro metamapa independientemente de la fuente
    @GetMapping("/{idFuente}/colecciones")
    public Flux<ColeccionesOutputDTO> obtenerColeccionesOtorMetaMapa(
            @RequestParam Integer idFuente
    ) {
        return metaMapaService.obtenerColeccionesOtorMetaMapa(idFuente);
    }

    // GET /colecciones/:identificador/ hechos
    // Solicito los hechos asociados a un ID de una coleccion
    @GetMapping("/{idFuente}/colecciones/{idColeccion}/hechos")
    public Flux<HechoOutputDTO> obtenerHechoOtroMetaMapa(
            @RequestParam Integer idFuente,
            @RequestParam Integer idColeccion
    ) {
        return metaMapaService.obtenerHechosPorIdDeColeccion(idFuente, idColeccion);
    }

    // POST /solicitudes
    // Crea una solicitud de eliminacion con los datos que tenga en el JSON
    @PostMapping("/{idFuente}/solicitudes")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Void> obtenerHechoOtroMetaMapa(
            @RequestParam Integer idFuente,
            @RequestBody SolicitudEliminacion solicitud
    ){
        return  metaMapaService.generarSolicitudDeEliminacion(idFuente, solicitud);
    }

    @GetMapping("/test")
    public String test() {
        System.out.println("Entró al controller TEST");
        return "OK!";
    }
}
