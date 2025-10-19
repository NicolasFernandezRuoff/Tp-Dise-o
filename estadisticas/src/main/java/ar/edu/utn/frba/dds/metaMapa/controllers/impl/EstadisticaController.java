package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IEstadisticaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorHoraYCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorProvinciaYColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoProvinciaCategoriaService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/estadisticas")
@org.springframework.stereotype.Component("estadisticaRestController")
public class EstadisticaController implements IEstadisticaController {
    private final EstadisticasHechoProvinciaCategoriaService estadisticasHechoProvinciaCategoriaService;
    private final EstadisticasHechoPorCategoriaService estadisticasHechoPorCategoriaService;
    private final EstadisticasHechoPorHoraYCategoriaService estadisticasHechoPorHoraYCategoriaService;
    private final EstadisticasHechoPorProvinciaYColeccionService estadisticasHechoPorProvinciaYColeccionService;

    public EstadisticaController(EstadisticasHechoProvinciaCategoriaService estadisticasHechoProvinciaCategoriaService,
                                 EstadisticasHechoPorCategoriaService estadisticasHechoPorCategoriaService,
                                 EstadisticasHechoPorHoraYCategoriaService estadisticasHechoPorHoraYCategoriaService,
                                 EstadisticasHechoPorProvinciaYColeccionService estadisticasHechoPorProvinciaYColeccionService) {
        this.estadisticasHechoPorCategoriaService = estadisticasHechoPorCategoriaService;
        this.estadisticasHechoPorProvinciaYColeccionService = estadisticasHechoPorProvinciaYColeccionService;
        this.estadisticasHechoProvinciaCategoriaService = estadisticasHechoProvinciaCategoriaService;
        this.estadisticasHechoPorHoraYCategoriaService = estadisticasHechoPorHoraYCategoriaService;
    }

    @PostMapping("/hora-categoria")
    public List<IEstadisticaDTO> getEstadisticasPorHoraYCategoria(@RequestBody CategoriaInputDTO categoria) {
        return estadisticasHechoPorHoraYCategoriaService.getEstadisticasPorHoraYCategoria(categoria);
    }

    @PostMapping("/categoria")
    public List<IEstadisticaDTO> getEstadisticasPorCategoria(@RequestBody CategoriaInputDTO categoria) {
        return this.estadisticasHechoPorCategoriaService.getEstadisticasPorCategoria(categoria);
    }

    @PostMapping("/prov-categoria")
    public List<IEstadisticaDTO> getEstadisticas(@RequestBody List<CategoriaInputDTO> categorias) {
        return this.estadisticasHechoProvinciaCategoriaService.getEstadisticasProvinciaYCategoria(categorias);
    }

    @PostMapping("/prov-colec")
    public List<IEstadisticaDTO> getEstadisticasPorProvinciaPorColeccion(@RequestBody ColeccionInputDTO coleccion) {
        return this.estadisticasHechoPorProvinciaYColeccionService.getEstadisticasPorProvinciaPorColeccion(coleccion);
    }

}
