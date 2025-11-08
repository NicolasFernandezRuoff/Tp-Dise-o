package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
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

    public ColeccionController(IColeccionService coleccionService,
                               IUbicacionService ubicacionService,
                               ICategoriaService categoriaService) {
        this.coleccionService = coleccionService;
        this.ubicacionService = ubicacionService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/{id}")
    public Mono<String> verUnaColeccion(@PathVariable Long id,
                                        FiltroColeccionDTO filtros,
                                        Model model) {
        Mono<List<HechoInputDTO>> hechosMono = this.coleccionService.obtenerHechosDe(id).collectList();
        Mono<List<CategoriaDTO>> categoriasMono = this.categoriaService.obtenerCategorias().collectList();
        Mono<List<LocalidadDTO>> localidadesMono = this.ubicacionService.getLocalidades().collectList();
        Mono<List<MunicipioDTO>> municipiosMono = this.ubicacionService.getMunicipios().collectList();
        Mono<List<ProvinciaDTO>> provinciasMono = this.ubicacionService.getProvincias().collectList();

        // Mono zip para evitar haduken code
        return Mono.zip(hechosMono,
                        categoriasMono,
                        localidadesMono,
                        municipiosMono,
                        provinciasMono)
                .flatMap(tupla -> {
                    model.addAttribute("hechos", tupla.getT1());
                    model.addAttribute("categorias", tupla.getT2());
                    model.addAttribute("localidades", tupla.getT3());
                    model.addAttribute("municipios", tupla.getT4());
                    model.addAttribute("provincias", tupla.getT5());
                    model.addAttribute("param", filtros); // Solo son para que no se borre lo elegido en cada busqueda

                    return Mono.just("coleccion");
                });
    }

    @PostMapping("/crear")
    public Mono<String> crear(ColeccionDTO nuevaColeccion) {
        return null;
    }

    @PostMapping("/form-coleccion-nueva")
    public Mono<String> formCreacion() {
        return null;
    }
}
