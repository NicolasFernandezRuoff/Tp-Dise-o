package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.providers.BasicModelColeccionProvider;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IUbicacionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ICategoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.ui.Model;

import java.util.List;

@Controller
@RequestMapping("/colecciones")
public class ColeccionController implements IColeccionController {
    private final IColeccionService coleccionService;
    private final IUbicacionService ubicacionService;
    private final ICategoriaService categoriaService;
    private final BasicModelColeccionProvider basicModelColeccionProvider;

    public ColeccionController(IColeccionService coleccionService,
                               IUbicacionService ubicacionService,
                               ICategoriaService categoriaService,
                               BasicModelColeccionProvider basicModelColeccionProvider) {
        this.coleccionService = coleccionService;
        this.ubicacionService = ubicacionService;
        this.categoriaService = categoriaService;
        this.basicModelColeccionProvider = basicModelColeccionProvider;
    }

    @GetMapping("/{id}")
    public Mono<String> verUnaColeccion(@PathVariable Long id,
                                        FiltroColeccionDTO filtros,
                                        Model model) {
        Mono<List<HechoInputDTO>> hechosMono = this.coleccionService.obtenerHechosDe(id).collectList();

        // Mono zip para evitar haduken code
        return Mono.zip(hechosMono, basicModelColeccionProvider.poblarModelConFiltros(model))
                .flatMap(tuple -> {
                    model.addAttribute("hechos", tuple.getT1());
                    model.addAttribute("param", filtros); // Solo son para que no se borre lo elegido en cada busqueda
                    return Mono.just("coleccion");
                });
    }

    @PostMapping("/crear")
    public Mono<String> crear(ColeccionDTO nuevaColeccion) {
        return null;
    }

    @GetMapping("/form-coleccion-nueva")
    public Mono<String> formCreacion(Model model) {
        Mono<List<AlgoritmoConsensoDTO>> algoritmosMono = this.coleccionService.obtenerAlgoritmosConsenso().collectList();

        // Mono zip para evitar haduken code
        return Mono.zip(algoritmosMono, basicModelColeccionProvider.poblarModelConFiltros(model))
                .flatMap(tupla -> {
                    model.addAttribute("algoritmosConsenso", tupla.getT1());
                    return Mono.just("coleccion");
                });
    }
}
