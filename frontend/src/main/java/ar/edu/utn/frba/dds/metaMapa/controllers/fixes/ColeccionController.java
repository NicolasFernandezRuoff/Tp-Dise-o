package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

// ... (imports)
import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.providers.BasicModelColeccionProvider;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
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
    public String verUnaColeccion(@PathVariable Long id,
                                  FiltroColeccionDTO filtros,
                                  Model model) {
        ColeccionDTO coleccion = this.coleccionService.obtenerColeccionPorId(id);
        List<HechoInputDTO> hechos = this.coleccionService.obtenerHechosDe(id, filtros.getModo());
        basicModelColeccionProvider.poblarModelConFiltros(model);
        model.addAttribute("coleccion", coleccion);
        model.addAttribute("hechos", hechos);
        model.addAttribute("param", filtros);

        return "coleccion";
    }

    @PostMapping("/crear")
    public String crear(ColeccionDTO nuevaColeccion) {
        this.coleccionService.crearColeccion(nuevaColeccion);
        return "redirect:/administrador?success=coleccionCreada";
    }

    @GetMapping("/form-coleccion-nueva")
    public String formCreacion(Model model) {
        List<AlgoritmoConsensoDTO> algoritmos = this.coleccionService.obtenerAlgoritmosConsenso();
        ColeccionDTO coleccion = new ColeccionDTO();
        coleccion.setCriterioDePertenencia(new ArrayList<>());
        coleccion.setFuentes(new ArrayList<>());

        basicModelColeccionProvider.poblarModelConFiltros(model);
        model.addAttribute("coleccion", coleccion);
        model.addAttribute("algoritmosConsenso", algoritmos);

        return "nuevaColeccion";
    }
}