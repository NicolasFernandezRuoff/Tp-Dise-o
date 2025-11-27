package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.providers.BasicModelColeccionProvider;
import ar.edu.utn.frba.dds.metaMapa.service.impl.CategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.impl.FuenteService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IUsuarioService;

import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ubicacion.IUbicacionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Controller
@RequestMapping()
public class ColeccionController implements IColeccionController {

    private final IColeccionService coleccionService;
    private final BasicModelColeccionProvider basicModelColeccionProvider;
    private final FuenteService fuenteService;
    private final CategoriaService categoriaService;
    private final IHechoService hechoService;
    private final IUsuarioService usuarioService;
    private final IUbicacionService ubicacionService;

    public ColeccionController(IColeccionService coleccionService,
                               BasicModelColeccionProvider basicModelColeccionProvider,
                               FuenteService fuenteService,
                               CategoriaService categoriaService,
                               IUbicacionService ubicacionService,
                               IHechoService hechoService,
                               IUsuarioService usuarioService) {
        this.coleccionService = coleccionService;
        this.basicModelColeccionProvider = basicModelColeccionProvider;
        this.fuenteService = fuenteService;
        this.ubicacionService = ubicacionService;
        this.categoriaService = categoriaService;
        this.hechoService = hechoService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("colecciones/{id}")
    public String verUnaColeccion(@PathVariable Long id,
                                  FiltroColeccionDTO filtros,
                                  @RequestParam(required = false) Integer page,
                                  @RequestParam(required = false) Integer size,
                                  @RequestParam(required = false) Boolean modoCurado,
                                  Model model)
    {
        if (page == null) page = 0;
        if (size == null) size = 15;
        if (size > 20) {
            size = 20;
        }
        if (modoCurado == null) modoCurado = false;


        sanitizarFiltros(filtros);
        ColeccionSOLOPARAVIEWDTO coleccion = this.coleccionService.obtenerColeccionSOLOPARAVIEWPorId(id);

        // Pasamos page y size al servicio
        List<HechoOutputDTO> hechos = this.coleccionService.obtenerHechosDe(id, modoCurado, filtros, page, size);

        Long largoColeccion = this.coleccionService.cantidadDeHechosPorColeccion(id, filtros);
        int totalPages = (int) Math.ceil((double) largoColeccion / size);

        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("totalHechos", largoColeccion);
        model.addAttribute("totalPages", totalPages);

        model.addAttribute("hasPrevious", page > 0);
        model.addAttribute("hasNext", page < (totalPages - 1));

        basicModelColeccionProvider.poblarModelConFiltros(model);
        model.addAttribute("fuentes", fuenteService.obtenerFuentesPorColeccion(coleccion));
        model.addAttribute("categorias", categoriaService.getAllCategorias());
        model.addAttribute("provincias", ubicacionService.getProvincias());

        // Inicialización de listas vacías para evitar nulls
        model.addAttribute("municipios", new ArrayList<MunicipioDTO>());
        model.addAttribute("localidades", new ArrayList<LocalidadDTO>());

        model.addAttribute("coleccion", coleccion);
        model.addAttribute("hechos", hechos);
        model.addAttribute("filtros", filtros);

        return "coleccion";
    }

    private void sanitizarFiltros(FiltroColeccionDTO filtros) {
        if (filtros.getFechaInicio() != null && filtros.getFechaInicio().isEmpty()) {
            filtros.setFechaInicio(null);
        }
        if (filtros.getFechaFin() != null && filtros.getFechaFin().isEmpty()) {
            filtros.setFechaFin(null);
        }
        // Limpiar listas que puedan contener strings vacíos (pasa a veces con listas de inputs)
        if (filtros.getTitulos() != null) {
            filtros.getTitulos().removeIf(String::isEmpty);
        }
    }

    @PostMapping("colecciones/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public String crear(ColeccionDTO nuevaColeccion, // El RedirectAttributes es para manejar errores
                        @RequestParam(value = "fuentesSeleccionadas", required = false) List<Long> fuentesSeleccionadas,
                        RedirectAttributes redirectAttributes) {
        try {
            System.out.println("IDs de fuentes seleccionadas: " + fuentesSeleccionadas);

            List<FuenteOutputAgregador> fuentesSeleccionadasDTO = fuenteService.obtenerFuentesSeleccionadas(fuentesSeleccionadas);
            System.out.println("IDs de fuentes seleccionadas: " + fuentesSeleccionadasDTO);


            nuevaColeccion.setFuentes(fuentesSeleccionadasDTO);

            System.out.println("IDs de fuentes seleccionadas: " + nuevaColeccion);
            this.coleccionService.crearColeccion(nuevaColeccion);

            redirectAttributes.addFlashAttribute("alertaTipo", "success");
            redirectAttributes.addFlashAttribute("alertaMensaje", "Colección creada correctamente.");
            return "redirect:/administrador";
        } catch (Exception e) {
            System.err.println("Error al crear coleccion: " + e.getMessage());

            if (e.getMessage().contains("401") || e.getMessage().contains("403"))
                return "redirect:error/403";

            redirectAttributes.addFlashAttribute("alertaTipo", "danger");
            redirectAttributes.addFlashAttribute("alertaMensaje", "Error al crear la colección. Vuelve a intentarlo.");
            return "redirect:/colecciones/form-coleccion-nueva";
        }

    }


    @GetMapping("colecciones/form-coleccion-nueva")
    public String formCreacion(Model model) {
        try {
            List<AlgoritmoConsensoDTO> algoritmos = this.coleccionService.obtenerAlgoritmosConsenso();
            ColeccionDTO coleccion = new ColeccionDTO();
            coleccion.setCriterioDePertenencia(new ArrayList<>());
            coleccion.setFuentes(new ArrayList<>());
            List<FuenteOutputAgregador> fuentes = fuenteService.obtenerTodasLasFuentes();
            List<CategoriaDTO> categorias = categoriaService.getAllCategorias();

            // CORRECCIÓN: solo 1 try, limpio
            List<ColeccionDTO> colecciones;
            try {
                colecciones = coleccionService.buscarColeccionConHechoyCantidaFuentes();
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

            model.addAttribute("coleccion", new ColeccionDTO());
            model.addAttribute("algoritmosConsenso", new ArrayList<>());
            model.addAttribute("categorias", new ArrayList<>());
            model.addAttribute("fuentes", new ArrayList<>());
            model.addAttribute("colecciones", new ArrayList<>());
            model.addAttribute("error", "Error al cargar el formulario. Por favor, intenta nuevamente.");

            return "nuevaColeccion";
        }
    }

    @GetMapping("/hechos/{idHecho}")
    public String verHecho(
            @PathVariable Long idHecho,
            Model model,
            Authentication authentication
    ){
        System.out.println("=== [COLECCION CONTROLLER] Ver Hecho en Colección ===");
        System.out.println("ID Hecho: " + idHecho);

        try {
            // Obtener el hecho (público para todos)
            HechoOutputDTO hecho = hechoService.obtenerHechoPorId(idHecho);
            System.out.println("Hecho por coleccion " + hecho);
            if (hecho == null) {
                System.err.println("Hecho no encontrado: " + idHecho);
                return "redirect:/error/404";
            }

            // Obtener el ID del contribuyente actual solo si está autenticado
            // (para mostrar/ocultar botones de edición en la vista)
            Long idContribuyenteActual = null;

            if (authentication != null) {
                if (authentication.getName() != null) {
                    try {
                        idContribuyenteActual = usuarioService.obtenerIdUsuario(authentication.getName());
                    } catch (Exception e) {
                        System.err.println("Error al obtener contribuyente: " + e.getMessage());
                    }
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

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("colecciones/{id}/modificar")
    public String modificarColeccion(
            @PathVariable Long id,
            Model model
    ) {
        ColeccionSOLOPARAVIEWDTO coleccion = coleccionService.obtenerColeccionBuenaFuente(id);
        List<AlgoritmoConsensoDTO> algoritmos = this.coleccionService.obtenerAlgoritmosConsenso();
        List<FuenteOutputAgregador> fuentes = this.fuenteService.obtenerTodasLasFuentes();

        System.out.println("Fuente de la coleccion" + coleccion.getFuentes());
        System.out.println("Fuentes" + fuentes);

        List<FuenteOutputAgregador> fuentesNoPertenecientes =
                fuentes.stream()
                        .filter(f -> coleccion.getFuentes().stream()
                                .noneMatch(fc ->  Objects.equals(fc.getPath(), f.getPath()) && Objects.equals(fc.getIdExterno(), f.getIdExterno()))
                        )
                        .collect(Collectors.toList());

        System.out.println("fuentesNoPertenecientesc" + fuentesNoPertenecientes);
        System.out.println("Coleccion antes de modificar" + coleccion);

        List<CategoriaDTO> categoriaDTOS = this.categoriaService.getAllCategorias();

        model.addAttribute("coleccion", coleccion);
        model.addAttribute("algoritmosConsenso", algoritmos);
        model.addAttribute("fuentes", fuentesNoPertenecientes);
        model.addAttribute("categorias", categoriaDTOS);

        return "modificarColeccion";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/colecciones/{id}/actualizar")
    public String actualizarColeccion(
            @PathVariable Long id,
            @ModelAttribute("coleccion") ColeccionDTO coleccionNueva,
            @RequestParam(value = "fuentesSeleccionadas", required = false) List<Long> fuentesSeleccionadas,
            RedirectAttributes redirectAttributes
    ) {
        List<FiltrosDTO> filtrosSeparados = new ArrayList<>();

        // Recorremos filtros mezclados que vienen del form
        if (coleccionNueva.getCriterioDePertenencia() != null) {
            for (FiltrosDTO filtro : coleccionNueva.getCriterioDePertenencia()) {


                if (filtro.getCategoria() != null && !filtro.getCategoria().isBlank()) {
                    FiltrosDTO filtroCategoria = new FiltrosDTO();
                    filtroCategoria.setCategoria(filtro.getCategoria());
                    filtroCategoria.setEliminado(filtro.getEliminado());
                    filtrosSeparados.add(filtroCategoria);
                }

                // ----------------------------------------------------
                // 2) FILTRO POR TÍTULO
                // ----------------------------------------------------
                if (filtro.getTitulo() != null && !filtro.getTitulo().isBlank()) {
                    FiltrosDTO filtroTitulo = new FiltrosDTO();
                    filtroTitulo.setTitulo(filtro.getTitulo());
                    filtroTitulo.setEliminado(filtro.getEliminado());
                    filtrosSeparados.add(filtroTitulo);
                }

                // ----------------------------------------------------
                // 3) FILTRO POR FECHAS (rango completo)
                // ----------------------------------------------------
                if (filtro.getFechaInicio() != null || filtro.getFechaFin() != null) {
                    FiltrosDTO filtroFechas = new FiltrosDTO();
                    filtroFechas.setFechaInicio(filtro.getFechaInicio());
                    filtroFechas.setFechaFin(filtro.getFechaFin());
                    filtroFechas.setEliminado(filtro.getEliminado());
                    filtrosSeparados.add(filtroFechas);
                }
            }
        }


        // Reemplazamos los mezclados por los separados
        coleccionNueva.setCriterioDePertenencia(filtrosSeparados);


        try {
            System.out.println("coleccionActualuzada" + coleccionNueva);
            System.out.println("Fuente sleccionadas" + fuentesSeleccionadas);

            coleccionNueva.setId(id);
            List<FuenteOutputAgregador> fuentesSeleccionadasDTO = new ArrayList<>();
            System.out.println("Antes del if de fuenetesSeleccionadas is empty");
            if (fuentesSeleccionadas != null && !fuentesSeleccionadas.isEmpty()) {
                System.out.println("Antes de la solicitud de fuentes");
                fuentesSeleccionadasDTO = fuenteService.obtenerFuentesSeleccionadas(fuentesSeleccionadas);
                System.out.println("Despues de la solicitud de fuentes");
                coleccionNueva.setFuentes(fuentesSeleccionadasDTO);
                System.out.println("fuentesSeleccionadas" + fuentesSeleccionadasDTO);
            } else {
                System.out.println("No se seleccionaron fuentes");
                coleccionNueva.setFuentes(new ArrayList<>());
            }

            System.out.println("Despues del if de fuenetesSeleccionadas is empty");

            System.out.println("Antes del obtenerCOleccion por id");
            ColeccionSOLOPARAVIEWDTO coleccionBase = this.coleccionService.obtenerColeccionSOLOPARAVIEWPorId(id);
            System.out.println("ColeccionBase" + coleccionBase);


            System.out.println("Antes del modificar coleccion");
            ColeccionSOLOPARAVIEWDTO coleccionAcatualizada = this.coleccionService.modificarColeccion(coleccionNueva, coleccionBase);
            System.out.println("Antes del modificar coleccionAcatualizada" + coleccionAcatualizada);

            redirectAttributes.addFlashAttribute("alertaTipo", "success");
            redirectAttributes.addFlashAttribute("alertaMensaje", "Colección modificada correctamente.");
            return "redirect:/administrador";

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute("alertaTipo", "danger");
            redirectAttributes.addFlashAttribute("alertaMensaje", "Error al modificar la colección.");
            return "redirect:/colecciones/" + id + "/modificar";
        }
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("colecciones/{idColeccion}/eliminar")
    public String eliminarColeccion(
            @PathVariable Long idColeccion,
            RedirectAttributes redirectAttributes
    ) {
        try {
            this.coleccionService.eliminarColeccion(idColeccion);
            redirectAttributes.addFlashAttribute("alertaTipo", "success");
            redirectAttributes.addFlashAttribute("alertaMensaje", "Se pudo eliminar correctamente");

            return "redirect:/administrador";

        } catch (Exception e) {
            System.err.println("Error al crear coleccion: " + e.getMessage());

            if (e.getMessage().contains("401") || e.getMessage().contains("403"))
                return "redirect:error/403";

            redirectAttributes.addFlashAttribute("alertaTipo", "danger");
            redirectAttributes.addFlashAttribute("alertaMensaje", "Error al eliminar la colección. Vuelve a intentarlo.");
            return "redirect:/colecciones/form-coleccion-nueva";
        }
    }
}