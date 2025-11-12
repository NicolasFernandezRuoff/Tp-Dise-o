<<<<<<< HEAD:gestionUsuario/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/ColeccionController.java
package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.*;
import ar.edu.utn.frba.dds.metaMapa.service.*;
import ar.edu.utn.frba.dds.metaMapa.utils.AuthenticationUtils;
=======
package ar.edu.utn.frba.dds.metaMapa.controllers.viejos;
/*
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.IColeccionesService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.*;
>>>>>>> Entrega_05:frontend/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/viejos/ColeccionController.java
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/colecciones")
@RequiredArgsConstructor
public class ColeccionController {

    private final IColeccionesService coleccionesService;
    private final ICategoriaService categoriaService;
    private final IAlgoritmoDeConsensoService algoritmoDeConsensoService;
    private final IFuenteService fuenteService;
    private final IContribuyenteService contribuyenteService;
    private final IHechoService hechoService;
    private final IUbicacionService ubicacionService;


    @GetMapping("/{id}")
    public Mono<String> verColeccion(
            @PathVariable Long id,
            @RequestParam(required = false) List<String> categorias,
            @RequestParam(required = false) List<String> titulos,
            @RequestParam(required = false) List<String> provincias,
            @RequestParam(required = false) List<String> municipios,
            @RequestParam(required = false) List<String> localidades,
            @RequestParam(required = false) List<Long> fuentes,
            @RequestParam(required = false, defaultValue = "false") Boolean modoCurado,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            Model model
    ) {
        Optional<String> fechaInicioOpt = (fechaInicio == null || fechaInicio.isBlank())
                ? Optional.empty()
                : Optional.of(fechaInicio);

        Optional<String> fechaFinOpt = (fechaFin == null || fechaFin.isBlank())
                ? Optional.empty()
                : Optional.of(fechaFin);

        FiltrosAgregadorDTO filtros = FiltrosAgregadorDTO.builder()
                .categorias(categorias)
                .titulos(titulos)
                .provincias(provincias)
                .municipios(municipios)
                .localidades(localidades)
                .fuentes(fuentes)
                .modoCurado(modoCurado)
                .fechaInicio(fechaInicioOpt)
                .fechaFin(fechaFinOpt)
                .build();

        System.out.println("Filtros" + filtros);

        // Flujo reactivo encadenado
        return categoriaService.obtenerCategorias()
                .collectList()
                .flatMap(cats ->
                        ubicacionService.obtenerTodasLasProvincias().collectList()
                                .flatMap(provs ->
                                        ubicacionService.obtenerTodosLosMunicipios().collectList()
                                                .flatMap(munis ->
                                                        ubicacionService.obtenerTodasLasLocalidades().collectList()
                                                                .flatMap(locs ->
                                                                        fuenteService.obtenerTodasLasFuentes().collectList()
                                                                                .flatMap(fuentesList ->
                                                                                        coleccionesService.obtenerColeccionPorIdConFiltro(id, filtros)
                                                                                                .flatMap(coleccion -> {
                                                                                                    model.addAttribute("coleccion", coleccion);
                                                                                                    model.addAttribute("categorias", cats);
                                                                                                    model.addAttribute("provincias", provs);
                                                                                                    model.addAttribute("municipios", munis);
                                                                                                    model.addAttribute("localidades", locs);
                                                                                                    model.addAttribute("fuentes", fuentesList);
                                                                                                    model.addAttribute("param", filtros);
                                                                                                    return Mono.just("coleccion");
                                                                                                })
                                                                                )
                                                                )
                                                )
                                )
                );
    }

    @GetMapping("/{idColeccion}/hecho/{idHecho}")
    public Mono<String> verHecho(
            @PathVariable Long idColeccion,
            @PathVariable Long idHecho,
            Model model,
            Authentication authentication
    ) {
        model.addAttribute("idColeccion", idColeccion);
        model.addAttribute("idHecho", idHecho);

        // Obtener el ID del usuario actual si está autenticado
        String email = AuthenticationUtils.obtenerEmail(authentication);
        Mono<Long> idContribuyenteMono = email != null ?
                contribuyenteService.obtenerContribuyentePorEmail(email)
                        .map(ContribuyenteDTO::getIdContribuyente)
                        .switchIfEmpty(Mono.just(-1L)) :
                Mono.just(-1L);

        return Mono.zip(
                this.hechoService.conseguirHechoPorColeccion(idHecho),
                idContribuyenteMono
        )
        .flatMap(tuple -> {
            var hecho = tuple.getT1();
            var idContribuyenteActual = tuple.getT2();
            
            System.out.println(hecho);
            System.out.println("ID Contribuyente Actual: " + idContribuyenteActual);
            System.out.println("ID Contribuyente del Hecho: " + hecho.getIdContribuyente());
            
            // Convertir -1L a null para la vista
            Long idContribuyenteParaVista = (idContribuyenteActual != null && idContribuyenteActual == -1L) ? null : idContribuyenteActual;
            
            model.addAttribute("hecho", hecho);
            model.addAttribute("idContribuyenteActual", idContribuyenteParaVista);
            
            return Mono.just("hechoPorColeccion");
        })
        .switchIfEmpty(Mono.defer(() -> {
            return Mono.just("error/403");
        }));
    }

    @GetMapping("/nuevaColeccion")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<String> nuevaColeccion(Model model) {
        System.out.println("=== [COLECCION CONTROLLER] Nueva Colección / Gestión ===");
        
        // Crear colección vacía para formulario de nueva colección
        ColeccionDTO coleccion = new ColeccionDTO();
        coleccion.setCriterioDePertenencia(new ArrayList<>());
        coleccion.setFuentes(new ArrayList<>());

        // Agregamos un criterio vacío para que aparezca un bloque de entrada
        coleccion.getCriterioDePertenencia().add(new FiltrosDTO());

        // Asegurar que cada Mono siempre retorne una lista, incluso si está vacío o falla
        Mono<List<CategoriaDTO>> categoriasMono = categoriaService.obtenerCategorias()
                .collectList()
<<<<<<< HEAD:gestionUsuario/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/ColeccionController.java
                .defaultIfEmpty(new ArrayList<>())
                .onErrorReturn(new ArrayList<>());
        
        Mono<List<FuenteOutputAgregador>> fuentesMono = fuenteService.obtenerTodasLasFuentes()
                .collectList()
                .defaultIfEmpty(new ArrayList<>())
                .onErrorReturn(new ArrayList<>());
        
        Mono<List<AlgoritmoConsensoInputDTO>> algoritmosMono = algoritmoDeConsensoService.obtenerAlgorimoDeConsenso()
                .collectList()
                .defaultIfEmpty(new ArrayList<>())
                .onErrorReturn(new ArrayList<>());
        
        Mono<List<ColeccionDTO>> coleccionesMono = coleccionesService.obtenerColecciones()
                .collectList()
                .defaultIfEmpty(new ArrayList<>())
                .onErrorReturn(new ArrayList<>());
        
        return Mono.zip(categoriasMono, fuentesMono, algoritmosMono, coleccionesMono)
                .doOnNext(tuple -> {
                    List<CategoriaDTO> categorias = tuple.getT1();
                    List<FuenteOutputAgregador> fuentes = tuple.getT2();
                    List<AlgoritmoConsensoInputDTO> algoritmos = tuple.getT3();
                    List<ColeccionDTO> colecciones = tuple.getT4();
                    
                    System.out.println("Categorías obtenidas: " + categorias.size());
                    System.out.println("Fuentes obtenidas: " + fuentes.size());
                    System.out.println("Algoritmos obtenidos: " + algoritmos.size());
                    System.out.println("Colecciones existentes: " + colecciones.size());
                    
                    model.addAttribute("coleccion", coleccion);
                    model.addAttribute("fuentes", fuentes);
                    model.addAttribute("algoritmosConsenso", algoritmos);
                    model.addAttribute("categorias", categorias);
                    model.addAttribute("colecciones", colecciones);
                })
                .thenReturn("nuevaColeccion")
                .onErrorResume(error -> {
                    System.err.println("❌ Error al cargar página de gestión de colecciones: " + error.getMessage());
                    error.printStackTrace();
                    // Aún así retornar la página con datos vacíos
                    model.addAttribute("coleccion", coleccion);
                    model.addAttribute("colecciones", new ArrayList<>());
                    model.addAttribute("fuentes", new ArrayList<>());
                    model.addAttribute("algoritmosConsenso", new ArrayList<>());
                    model.addAttribute("categorias", new ArrayList<>());
                    return Mono.just("nuevaColeccion");
                });
=======
                .block();
        List<FuenteOutputAgregador> fuentes = fuenteService.obtenerTodasLasFuentes().collectList().block();
        System.out.println(fuentes);

        model.addAttribute("coleccion", coleccion);
        model.addAttribute("fuentes", fuentes);
        model.addAttribute("algoritmosConsenso", algoritmoDeConsensoService.obtenerAlgorimoDeConsenso().collectList().block());
        model.addAttribute("categorias", categorias);

        return "nuevaColeccion";
>>>>>>> Entrega_05:frontend/src/main/java/ar/edu/utn/frba/dds/metaMapa/controllers/viejos/ColeccionController.java
    }


    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<String> crearColeccion(
            @ModelAttribute ColeccionDTO coleccionDTO,
            @RequestParam(value = "fuentesSeleccionadas", required = false) List<Long> fuentesSeleccionadas
    ) {
        System.out.println("IDs de fuentes seleccionadas: " + fuentesSeleccionadas);

        return fuenteService.obtenerTodasLasFuentes()
                .collectList()
                .flatMap(fuentes -> {
                    List<FuenteOutputAgregador> fuentesSeleccionadasDTO = fuentes.stream()
                            .filter(f -> fuentesSeleccionadas != null && fuentesSeleccionadas.contains(f.getIdExterno()))
                            .toList();

                    coleccionDTO.setFuentes(fuentesSeleccionadasDTO);

                    System.out.println("Colección creada: " + coleccionDTO);

                    return null;
                    /* coleccionesService.crearColeccion(coleccionDTO)
                            .thenReturn("redirect:/administrador?success=coleccionCreada");


                });
    }

    /**
     * Vista "Mis Colecciones" - Muestra todas las colecciones del administrador
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/mis-colecciones")
    public Mono<String> misColecciones(Model model, Authentication authentication) {
        return coleccionesService.obtenerColecciones()
                .collectList()
                .flatMap(colecciones -> {
                    model.addAttribute("colecciones", colecciones);
                    
                    // Calcular estadísticas
                    int totalHechos = colecciones.stream()
                            .mapToInt(c -> c.getCantidadHechos() != null ? c.getCantidadHechos() : 0)
                            .sum();
                    
                    int totalFuentes = colecciones.stream()
                            .mapToInt(c -> c.getCantidadFuentes() != null ? c.getCantidadFuentes() : 0)
                            .sum();
                    
                    int totalCriterios = colecciones.stream()
                            .mapToInt(c -> c.getCantidadCriterios() != null ? c.getCantidadCriterios() : 0)
                            .sum();
                    
                    model.addAttribute("totalHechos", totalHechos);
                    model.addAttribute("totalFuentes", totalFuentes);
                    model.addAttribute("totalCriterios", totalCriterios);
                    
                    return Mono.just("misColecciones");
                })
                .switchIfEmpty(Mono.defer(() -> {
                    model.addAttribute("colecciones", new ArrayList<>());
                    model.addAttribute("totalHechos", 0);
                    model.addAttribute("totalFuentes", 0);
                    model.addAttribute("totalCriterios", 0);
                    return Mono.just("misColecciones");
                }));
    }

    /**
     * Vista para modificar una colección existente
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/modificar")
    public Mono<String> modificarColeccion(
            @PathVariable Long id,
            Model model
    ) {
        return coleccionesService.obtenerColeccionPorId(id)
                .flatMap(coleccion -> {
                    model.addAttribute("coleccion", coleccion);
                    
                    // Obtener categorías disponibles
                    Mono<List<CategoriaDTO>> categorias = categoriaService.obtenerCategorias().collectList();
                    
                    // Obtener fuentes disponibles
                    Mono<List<FuenteOutputAgregador>> fuentes = fuenteService.obtenerTodasLasFuentes().collectList();
                    
                    // Obtener algoritmos de consenso
                    Mono<List<AlgoritmoConsensoInputDTO>> algoritmos = algoritmoDeConsensoService
                            .obtenerAlgorimoDeConsenso().collectList();
                    
                    return Mono.zip(categorias, fuentes, algoritmos)
                            .flatMap(tuple -> {
                                model.addAttribute("categorias", tuple.getT1());
                                model.addAttribute("fuentes", tuple.getT2());
                                model.addAttribute("algoritmosConsenso", tuple.getT3());
                                return Mono.just("modificarColeccion");
                            });
                })
                .switchIfEmpty(Mono.just("redirect:/colecciones/mis-colecciones?error=noEncontrada"));
    }

    /**
     * Actualizar una colección existente
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/actualizar")
    public Mono<String> actualizarColeccion(
            @PathVariable Long id,
            @ModelAttribute ColeccionDTO coleccionDTO,
            @RequestParam(value = "fuentesSeleccionadas", required = false) List<Long> fuentesSeleccionadas
    ) {
        System.out.println("Actualizando colección ID: " + id);
        System.out.println("Fuentes seleccionadas: " + fuentesSeleccionadas);

        return fuenteService.obtenerTodasLasFuentes()
                .collectList()
                .flatMap(fuentes -> {
                    List<FuenteOutputAgregador> fuentesSeleccionadasDTO = fuentes.stream()
                            .filter(f -> fuentesSeleccionadas != null && fuentesSeleccionadas.contains(f.getIdExterno()))
                            .toList();

                    coleccionDTO.setId(id);
                    coleccionDTO.setFuentes(fuentesSeleccionadasDTO);

                    System.out.println("Colección actualizada: " + coleccionDTO);

                    return coleccionesService.actualizarColeccion(id, coleccionDTO)
                            .thenReturn("redirect:/colecciones/mis-colecciones?success=actualizada");
                })
                .onErrorResume(error -> {
                    System.err.println("Error actualizando colección: " + error.getMessage());
                    return Mono.just("redirect:/colecciones/" + id + "/modificar?error=actualizacion");
                });
    }

    /**
     * Eliminar una colección
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/eliminar")
    public Mono<String> eliminarColeccion(@PathVariable Long id) {
        return coleccionesService.eliminarColeccion(id)
                .thenReturn("redirect:/colecciones/mis-colecciones?success=eliminada")
                .onErrorResume(error -> {
                    System.err.println("Error eliminando colección: " + error.getMessage());
                    return Mono.just("redirect:/colecciones/mis-colecciones?error=eliminacion");
                });
    }
}
*/
