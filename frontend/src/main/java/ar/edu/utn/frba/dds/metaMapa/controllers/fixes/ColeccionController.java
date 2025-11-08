package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.providers.BasicModelColeccionProvider;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequestMapping("/colecciones")
public class ColeccionController implements IColeccionController {
    private final IColeccionService coleccionService;
    private final BasicModelColeccionProvider basicModelColeccionProvider;

    public ColeccionController(IColeccionService coleccionService,
                               BasicModelColeccionProvider basicModelColeccionProvider) {
        this.coleccionService = coleccionService;
        this.basicModelColeccionProvider = basicModelColeccionProvider;
    }

    @GetMapping("/{id}")
    public Mono<String> verUnaColeccion(@PathVariable Long id,
                                        FiltroColeccionDTO filtros,
                                        Model model) {
        Mono<List<HechoInputDTO>> hechosMono = this.coleccionService.obtenerHechosDe(id, filtros.getModo()).collectList();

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
        return this.coleccionService.crearColeccion(nuevaColeccion)
                .thenReturn("redirect:/administrador?success=coleccionCreada");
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
