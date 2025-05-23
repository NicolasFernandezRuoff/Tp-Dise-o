package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudEliminacion;
import ar.edu.utn.frba.dds.metaMapa.services.Impl.APIService;
import ar.edu.utn.frba.dds.metaMapa.services.Impl.MetaMapaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/MetaMapa/proxy") // Exponemos nosotros a las agregador
public class MetaMapaController {
    @Autowired
    private MetaMapaService metaMapaService;

    @Autowired
    private APIService apiService;

    // Por URL nueva se genera un nueva instancia de fuente


    //Para Otros TPs
    // GET/hechos
    //GET http://localhost:8081/proxy/MeteMapa/hechos?baseUrl=http://api.catedra.com&categoria=Derrumbe%20de%20cerro&fecha_reporte_desde=2025-05-01&fecha_reporte_hasta=2025-05-10&ubicacion=Cosquín
    @GetMapping("/{idFuente}/hechos") //Despues nos daran una ruta mejor
    public Mono<List<HechoOutputDTO>> obtenerHechosOtroMetaMapa(
            @PathVariable Integer idFuente,
            @RequestParam String baseUrl,
            //TODO ver como expone agregacion
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false, name = "fecha_reporte_desde") String fechaReporteDesde,
            @RequestParam(required = false, name = "fecha_reporte_hasta") String fechaReporteHasta,
            @RequestParam(required = false, name = "fecha_acontecimiento_desde") String fechaAcontecimientoDesde,
            @RequestParam(required = false, name = "fecha_acontecimiento_hasta") String fechaAcontecimientoHasta,
            @RequestParam(required = false) String ubicacion
    ){
        return metaMapaService.obtenerHechosOtroMetaMapa(
                idFuente,
                baseUrl, categoria,
                fechaReporteDesde, fechaReporteHasta,
                fechaAcontecimientoDesde, fechaAcontecimientoHasta,
                ubicacion );
    }

    // GET /colecciones
    // Solicita todas las colecciones del otro metamapa independientemente de la fuente
    @GetMapping("/Metamapa/Otros/colecciones")
    public Mono<List<ColeccionesOutputDTO>> obtenerColeccionesOtorMetaMapa(
            @RequestParam String baseUrl
    ) {
        return metaMapaService.obtenerColeccionesOtorMetaMapa(baseUrl);
    }

    // GET /colecciones/:identificador/ hechos
    // Solicito los hechos asociados a un ID de una coleccion
    @GetMapping("/MetaMapa/Otros/{id}/hechos")
    public Mono<List<HechoOutputDTO>> obtenerHechoOtroMetaMapa(
            @RequestParam String id,
            @RequestParam String baseUrl
    ) {
        return metaMapaService.obtenerHechosPorIdDeColeccion(baseUrl, id);
    }

    // POST /solicitudes
    // Crea una solicitud de eliminacion con los datos que tenga en el JSON
    @PostMapping("/Metamapa/Otros/solicitudes")
    public Mono<Void> obtenerHechoOtroMetaMapa(
            @RequestParam String baseUrl,
            @RequestBody SolicitudEliminacion solicitud
    ){
        return  metaMapaService.generarSolicitudDeEliminacion(baseUrl, solicitud);
    }




    //No hace falta pero para probar viene de 10
    //Para Exponer Nuestreo Tp
    @GetMapping("/MeteMapa/hechos")
    public Mono<List<HechoOutputDTO>> obtenerHechosMetaMapa(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false, name = "fecha_reporte_desde") String fechaReporteDesde,
            @RequestParam(required = false, name = "fecha_reporte_hasta") String fechaReporteHasta,
            @RequestParam(required = false, name = "fecha_acontecimiento_desde") String fechaAcontecimientoDesde,
            @RequestParam(required = false, name = "fecha_acontecimiento_hasta") String fechaAcontecimientoHasta,
            @RequestParam(required = false) String ubicacion
    ){
        System.out.println("Hola entre a MetaMapa/hechos");
        return Mono.empty();
    }






    @GetMapping("/MeteMapa/test")
    public String test() {
        System.out.println("Entró al controller TEST");
        return "OK!";
    }

}
