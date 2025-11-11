/*package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.UbicacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IUbicacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/mapa")
@RequiredArgsConstructor
public class MapaController {
    private final ICategoriaService categoriaService;
    private final IColeccionService coleccionService;
    private final IUbicacionService ubicacionService;

    @GetMapping("")
    public String mapaPrincipal(Model model) {
        List<CategoriaDTO> categorias = categoriaService.getAllCategorias();
        List<ProvinciaDTO> provincias = ubicacionService.getProvincias();
        List<MunicipioDTO> municipios = ubicacionService.getMunicipios();
        List<LocalidadDTO> localidades = ubicacionService.getLocalidades();
        List<ColeccionDTO> colecciones = coleccionService.buscarTodas(new FiltroColeccionDTO());

        model.addAttribute("categorias", categorias);
        model.addAttribute("provincias", provs);
        model.addAttribute("municipios", munis);
        model.addAttribute("localidades", locs);
        model.addAttribute("colecciones", colecciones);
        model.addAttribute("idColeccion", null);

        return categoriaService.obtenerCategorias()
                .collectList()
                .flatMap(categorias ->
                        ubicacionService.obtenerTodasLasProvincias().collectList()
                                .flatMap(provs ->
                                        ubicacionService.obtenerTodosLosMunicipios().collectList()
                                                .flatMap(munis ->
                                                        ubicacionService.obtenerTodasLasLocalidades().collectList()
                                                                .flatMap(locs ->
                                                                        coleccionService.obtenerColecciones()
                                                                                .collectList()
                                                                                .flatMap(colecciones -> {
                                                                                    model.addAttribute("categorias", categorias);
                                                                                    model.addAttribute("provincias", provs);
                                                                                    model.addAttribute("municipios", munis);
                                                                                    model.addAttribute("localidades", locs);
                                                                                    model.addAttribute("colecciones", colecciones);
                                                                                    model.addAttribute("idColeccion", null);

                                                                                    List<Map<String, Object>> todasLasUbicaciones = colecciones.stream()
                                                                                            .filter(c -> c.getHechosPorColeccion() != null)
                                                                                            .flatMap(c ->
                                                                                                    c.getHechosPorColeccion().stream()
                                                                                                            .filter(h -> h.getUbicacion() != null)
                                                                                                            .map(h -> {
                                                                                                                Map<String, Object> mapa = new HashMap<>();
                                                                                                                mapa.put("idColeccion", c.getId());
                                                                                                                mapa.put("idHecho", h.getId());
                                                                                                                mapa.put("latitud", h.getUbicacion().getLatitud());
                                                                                                                mapa.put("longitud", h.getUbicacion().getLongitud());
                                                                                                                mapa.put("titulo", h.getTitulo());
                                                                                                                mapa.put("descripcion", h.getDescripcion());
                                                                                                                mapa.put("imagen", (h.getMultimedia() != null && !h.getMultimedia().isEmpty())
                                                                                                                        ? h.getMultimedia().get(0)
                                                                                                                        : null);
                                                                                                                return mapa;
                                                                                                            })
                                                                                            )
                                                                                            .toList();

                                                                                    try {
                                                                                        ObjectMapper mapper = new ObjectMapper();
                                                                                        String todasLasUbicacionesJson = mapper.writeValueAsString(todasLasUbicaciones);
                                                                                        model.addAttribute("todasLasUbicacionesJson", todasLasUbicacionesJson);
                                                                                    } catch (Exception e) {
                                                                                        e.printStackTrace();
                                                                                        model.addAttribute("todasLasUbicacionesJson", "[]");
                                                                                    }

                                                                                    return Mono.just("mapa");
                                                                                })
                                                                )
                                                )
                                )
                );
    }

    @GetMapping("/filtrado")
    public Mono<String> filtrarMapa(
            @RequestParam Long idColeccion,
            @RequestParam(required = false) List<String> categorias,
            @RequestParam(required = false) List<String> titulos,
            @RequestParam(required = false) List<String> provincias,
            @RequestParam(required = false) List<String> municipios,
            @RequestParam(required = false) List<String> localidades,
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
                .fechaInicio(fechaInicioOpt)
                .fechaFin(fechaFinOpt)
                .build();


        return categoriaService.obtenerCategorias()
                .collectList()
                .flatMap(cats ->
                        ubicacionService.obtenerTodasLasProvincias().collectList()
                                .flatMap(provs ->
                                        ubicacionService.obtenerTodosLosMunicipios().collectList()
                                                .flatMap(munis ->
                                                        ubicacionService.obtenerTodasLasLocalidades().collectList()
                                                                .flatMap(locs -> {
                                                                    // Agrego datos base
                                                                    model.addAttribute("categorias", cats);
                                                                    model.addAttribute("provincias", provs);
                                                                    model.addAttribute("municipios", munis);
                                                                    model.addAttribute("localidades", locs);
                                                                    model.addAttribute("param", filtros);

                                                                    // Busco la colección filtrada
                                                                    return coleccionService.obtenerColeccionPorIdConFiltro(idColeccion, filtros)
                                                                            .flatMap(coleccion -> {
                                                                                model.addAttribute("colecciones", List.of(coleccion));

                                                                                // Armar lista de ubicaciones
                                                                                List<Map<String, Object>> ubicaciones = coleccion.getHechosPorColeccion().stream()
                                                                                        .filter(h -> h.getUbicacion() != null)
                                                                                        .map(h -> {
                                                                                            Map<String, Object> mapa = new HashMap<>();
                                                                                            mapa.put("idColeccion", coleccion.getId());
                                                                                            mapa.put("idHecho", h.getId());
                                                                                            mapa.put("latitud", h.getUbicacion().getLatitud());
                                                                                            mapa.put("longitud", h.getUbicacion().getLongitud());
                                                                                            mapa.put("titulo", h.getTitulo());
                                                                                            mapa.put("descripcion", h.getDescripcion());
                                                                                            mapa.put("imagen", (h.getMultimedia() != null && !h.getMultimedia().isEmpty())
                                                                                                    ? h.getMultimedia().get(0)
                                                                                                    : null);
                                                                                            return mapa;
                                                                                        })
                                                                                        .toList();

                                                                                // Convertir a JSON
                                                                                try {
                                                                                    ObjectMapper mapper = new ObjectMapper();
                                                                                    String ubicacionesJson = mapper.writeValueAsString(ubicaciones);
                                                                                    model.addAttribute("todasLasUbicacionesJson", ubicacionesJson);
                                                                                } catch (Exception e) {
                                                                                    e.printStackTrace();
                                                                                    model.addAttribute("todasLasUbicacionesJson", "[]");
                                                                                }

                                                                                return Mono.just("mapa");
                                                                            });
                                                                })
                                                )
                                )
                );

    }
}
}*/
