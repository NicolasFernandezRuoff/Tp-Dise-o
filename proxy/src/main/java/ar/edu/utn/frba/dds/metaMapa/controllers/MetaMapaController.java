package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.Impl.APIService;
import ar.edu.utn.frba.dds.metaMapa.services.Impl.MetaMapaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/proxy") // Exponemos nosotros a las agregador
public class MetaMapaController {
    @Autowired
    private MetaMapaService metaMapaService;
    @Autowired
    private APIService apiService;

    //Para Otros TPs
    //GET http://localhost:8081/proxy/MeteMapa/hechos?baseUrl=http://api.catedra.com&categoria=Derrumbe%20de%20cerro&fecha_reporte_desde=2025-05-01&fecha_reporte_hasta=2025-05-10&ubicacion=Cosquín
    @GetMapping("/MeteMapa/Otros/hechos") //Despues nos daran una ruta mejor
    //TODO mejorar ruta
    public Mono<List<HechoOutputDTO>> obtenerHechosOtroMetaMapa(
            @RequestParam String baseUrl,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false, name = "fecha_reporte_desde") String fechaReporteDesde,
            @RequestParam(required = false, name = "fecha_reporte_hasta") String fechaReporteHasta,
            @RequestParam(required = false, name = "fecha_acontecimiento_desde") String fechaAcontecimientoDesde,
            @RequestParam(required = false, name = "fecha_acontecimiento_hasta") String fechaAcontecimientoHasta,
            @RequestParam(required = false) String ubicacion
    ){
        System.out.println("Hola entre a /MeteMapa/Otros/hechos");
        return metaMapaService.obtenerHechosOtroMetaMapa(
                baseUrl, categoria,
                fechaReporteDesde, fechaReporteHasta,
                fechaAcontecimientoDesde, fechaAcontecimientoHasta,
                ubicacion );
    }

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
        return apiService.buscarTodos(1,10);
    }




    @GetMapping("/MeteMapa/test")
    public String test() {
        System.out.println("Entró al controller TEST");
        return "OK!";
    }

}
