package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IEstadisticaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorHoraYCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoPorProvinciaYColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas.EstadisticasHechoProvinciaCategoriaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/estadisticas")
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

    @PreAuthorize("permitAll()")
    @GetMapping("/hora-categoria")
    public List<EstadisticasHechosHoraCategorias> getEstadisticasPorHoraYCategoria(@RequestBody CategoriaInputDTO categoria) {
        return estadisticasHechoPorHoraYCategoriaService.getEstadisticasPorHoraYCategoria(categoria);
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/categoria")
    public List<EstadisticasHechosCategorias> getEstadisticasPorCategoria(@RequestBody CategoriaInputDTO categoria) {
        return this.estadisticasHechoPorCategoriaService.getEstadisticasPorCategoria(categoria);
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/prov-categoria")
    public List<EstadisticasHechosProvinciaCategorias> getEstadisticas(@RequestBody List<CategoriaInputDTO> categorias) {
        return this.estadisticasHechoProvinciaCategoriaService.getEstadisticasProvinciaYCategoria(categorias);
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/prov-colec")
    public List<EstadisticasHechosProvinciasColecciones> getEstadisticasPorProvinciaPorColeccion(@RequestBody ColeccionInputDTO coleccion) {
        return this.estadisticasHechoPorProvinciaYColeccionService.getEstadisticasPorProvinciaPorColeccion(coleccion);
    }

}
