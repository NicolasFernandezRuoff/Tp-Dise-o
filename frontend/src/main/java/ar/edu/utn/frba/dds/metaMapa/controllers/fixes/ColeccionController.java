package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.providers.BasicModelColeccionProvider;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.CategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.FuenteService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/colecciones")
public class ColeccionController implements IColeccionController {

    private final IColeccionService coleccionService;
    private final BasicModelColeccionProvider basicModelColeccionProvider;
    private final FuenteService fuenteService;
    private final CategoriaService categoriaService;

    public ColeccionController(IColeccionService coleccionService,
                               BasicModelColeccionProvider basicModelColeccionProvider, FuenteService fuenteService, CategoriaService categoriaService) {
        this.coleccionService = coleccionService;
        this.basicModelColeccionProvider = basicModelColeccionProvider;
        this.fuenteService = fuenteService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/{id}")
    public String verUnaColeccion(@PathVariable Long id,
                                  FiltroColeccionDTO filtros,
                                  Model model) {
        ColeccionDTO coleccion = this.coleccionService.obtenerColeccionPorId(id);
        List<HechoOutputDTO> hechos = this.coleccionService.obtenerHechosDe(id, filtros.getModo());
        basicModelColeccionProvider.poblarModelConFiltros(model);
        model.addAttribute("coleccion", coleccion);
        model.addAttribute("hechos", hechos);
        model.addAttribute("param", filtros);

        return "coleccion";
    }

    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String crear(ColeccionDTO nuevaColeccion, // El RedirectAttributes es para manejar errores
                        @RequestParam(value = "fuentesSeleccionadas", required = false) List<Long> fuentesSeleccionadas,
                        RedirectAttributes redirectAttributes) {
        try {
            System.out.println("IDs de fuentes seleccionadas: " + fuentesSeleccionadas);

            List<FuenteOutputAgregador> fuentesSeleccionadasDTO = fuenteService.obtenerFuentesSeleccionadas(fuentesSeleccionadas);
            nuevaColeccion.setFuentes(fuentesSeleccionadasDTO);

            System.out.println("IDs de fuentes seleccionadas: " + nuevaColeccion);
            this.coleccionService.crearColeccion(nuevaColeccion);

            redirectAttributes.addAttribute("alertaTipo", "success");
            redirectAttributes.addAttribute("alertaMensaje", "Colección creada correctamente.");
            return "redirect:/administrador?success=coleccionCreada";
        } catch (Exception e) {
            System.err.println("Error al crear coleccion: " + e.getMessage());

            if(e.getMessage().contains("401") || e.getMessage().contains("403"))
                return "redirect:error/403";

            redirectAttributes.addFlashAttribute("alertaTipo", "danger");
            redirectAttributes.addFlashAttribute("alertaMensaje", "Error al crear la colección. Vuelve a intentarlo.");
            return "redirect:/colecciones/form-coleccion-nueva";
        }

    }


    @GetMapping("/form-coleccion-nueva")
    public String formCreacion(Model model) {
        List<AlgoritmoConsensoDTO> algoritmos = this.coleccionService.obtenerAlgoritmosConsenso();
        ColeccionDTO coleccion = new ColeccionDTO();
        coleccion.setCriterioDePertenencia(new ArrayList<>());
        coleccion.setFuentes(new ArrayList<>());
        List<FuenteOutputAgregador> fuentes = fuenteService.obtenerTodasLasFuentes();
        List<CategoriaDTO> categorias = categoriaService.getAllCategorias();
        List<ColeccionDTO> colecciones = this.coleccionService.buscarTodas(null);

        basicModelColeccionProvider.poblarModelConFiltros(model);
        model.addAttribute("coleccion", coleccion);
        model.addAttribute("algoritmosConsenso", algoritmos);
        model.addAttribute("categorias", categorias);
        model.addAttribute("fuentes", fuentes);
        model.addAttribute("colecciones", colecciones);

        return "nuevaColeccion";
    }


}