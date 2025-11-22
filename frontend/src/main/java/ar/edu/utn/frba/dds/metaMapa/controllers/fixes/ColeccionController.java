package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.providers.BasicModelColeccionProvider;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.CategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.impl.FuenteService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IContribuyenteService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.utils.AuthenticationUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
    private final IHechoService hechoService;
    private final IContribuyenteService contribuyenteService;

    public ColeccionController(IColeccionService coleccionService,
                               BasicModelColeccionProvider basicModelColeccionProvider, 
                               FuenteService fuenteService, 
                               CategoriaService categoriaService,
                               IHechoService hechoService,
                               IContribuyenteService contribuyenteService) {
        this.coleccionService = coleccionService;
        this.basicModelColeccionProvider = basicModelColeccionProvider;
        this.fuenteService = fuenteService;
        this.categoriaService = categoriaService;
        this.hechoService = hechoService;
        this.contribuyenteService = contribuyenteService;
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
        try {
            List<AlgoritmoConsensoDTO> algoritmos = this.coleccionService.obtenerAlgoritmosConsenso();
            ColeccionDTO coleccion = new ColeccionDTO();
            coleccion.setCriterioDePertenencia(new ArrayList<>());
            coleccion.setFuentes(new ArrayList<>());
            List<FuenteOutputAgregador> fuentes = fuenteService.obtenerTodasLasFuentes();
            List<CategoriaDTO> categorias = categoriaService.getAllCategorias();
            
            // Manejar posibles errores al obtener colecciones
            List<ColeccionDTO> colecciones = new ArrayList<>();
            try {
                colecciones = this.coleccionService.buscarTodas(null);
                if (colecciones == null) {
                    colecciones = new ArrayList<>();
                }
            } catch (Exception e) {
                System.err.println("Error al obtener colecciones: " + e.getMessage());
                e.printStackTrace();
                colecciones = new ArrayList<>();
            }

            basicModelColeccionProvider.poblarModelConFiltros(model);
            model.addAttribute("coleccion", coleccion);
            model.addAttribute("algoritmosConsenso", algoritmos != null ? algoritmos : new ArrayList<>());
            model.addAttribute("categorias", categorias != null ? categorias : new ArrayList<>());
            model.addAttribute("fuentes", fuentes != null ? fuentes : new ArrayList<>());
            model.addAttribute("colecciones", colecciones);

            return "nuevaColeccion";
        } catch (Exception e) {
            System.err.println("Error en formCreacion: " + e.getMessage());
            e.printStackTrace();
            // Retornar página con valores por defecto en caso de error
            model.addAttribute("coleccion", new ColeccionDTO());
            model.addAttribute("algoritmosConsenso", new ArrayList<>());
            model.addAttribute("categorias", new ArrayList<>());
            model.addAttribute("fuentes", new ArrayList<>());
            model.addAttribute("colecciones", new ArrayList<>());
            model.addAttribute("error", "Error al cargar el formulario. Por favor, intenta nuevamente.");
            return "nuevaColeccion";
        }
    }

    @GetMapping("/{idColeccion}/hecho/{idHecho}")
    public String verHecho(
            @PathVariable Long idColeccion,
            @PathVariable Long idHecho,
            Model model,
            Authentication authentication
    ) {
        System.out.println("=== [COLECCION CONTROLLER] Ver Hecho en Colección ===");
        System.out.println("ID Colección: " + idColeccion);
        System.out.println("ID Hecho: " + idHecho);

        try {
            // Obtener el hecho (público para todos)
            HechoOutputDTO hecho = hechoService.obtenerHechoPorId(idHecho);
            if (hecho == null) {
                System.err.println("Hecho no encontrado: " + idHecho);
                return "redirect:/error/404";
            }
            
            // Obtener el ID del contribuyente actual solo si está autenticado
            // (para mostrar/ocultar botones de edición en la vista)
            Long idContribuyenteActual = null;
            String email = AuthenticationUtils.obtenerEmail(authentication);
            
            if (email != null) {
                try {
                    var contribuyenteDTO = contribuyenteService.obtenerContribuyentePorEmail(email).block();
                    if (contribuyenteDTO != null) {
                        idContribuyenteActual = contribuyenteDTO.getIdContribuyente();
                    }
                } catch (Exception e) {
                    System.err.println("Error al obtener contribuyente: " + e.getMessage());
                }
            }
            
            model.addAttribute("hecho", hecho);
            model.addAttribute("idContribuyenteActual", idContribuyenteActual);
            
            return "hechoPorColeccion";
        } catch (Exception e) {
            System.err.println("Error al obtener hecho: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/error/404";
        }
    }

}