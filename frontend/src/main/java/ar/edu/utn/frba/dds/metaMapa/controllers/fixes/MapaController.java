package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IUbicacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/mapa")
@RequiredArgsConstructor
public class MapaController {

    private final ICategoriaService categoriaService;
    private final IColeccionService coleccionService;
    private final IUbicacionService ubicacionService;

    @GetMapping("")
    public String mapaPrincipal(Model model) {
        // 1. Datos básicos
        List<CategoriaDTO> categorias = categoriaService.getAllCategorias();
        List<ProvinciaDTO> provincias = ubicacionService.getProvincias(); // Solo Provincias
        List<ColeccionDTO> colecciones = coleccionService.buscarTodas(new FiltrosAgregadorDTO());

        // 2. Inyectar al modelo
        model.addAttribute("categorias", categorias);
        model.addAttribute("provincias", provincias);
        model.addAttribute("colecciones", colecciones);

        // 3. Ubicaciones para el mapa
        String ubicacionesJson = ubicacionService.mapearUbicacionesAJson(colecciones, new FiltrosAgregadorDTO());
        System.out.println("ubicaciones de los hehcos" + ubicacionesJson);

        model.addAttribute("todasLasUbicacionesJson", ubicacionesJson);

        return "mapa";
    }

    @GetMapping("/filtrado")
    public String filtrarMapa(
            @RequestParam(required = false) Long idColeccion, // Ojo: puede ser null si no filtran por colección
            @RequestParam(required = false) List<String> categorias,
            @RequestParam(required = false) List<String> titulos,
            @RequestParam(required = false) List<String> provincias, // Viene del select multiple
            @RequestParam(required = false) List<String> municipios,
            @RequestParam(required = false) List<String> localidades,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            Model model
    ) {
        // 1. Construir filtro
        FiltrosAgregadorDTO filtros = FiltrosAgregadorDTO.builder()
                .categorias(categorias)
                .titulos(titulos)
                .provincias(provincias)
                .municipios(municipios)
                .localidades(localidades)
                .fechaInicio(Optional.ofNullable(fechaInicio))
                .fechaFin(Optional.ofNullable(fechaFin))
                .build();

        // 2. Datos para repoblar filtros
        List<CategoriaDTO> categoriasDTO = categoriaService.getAllCategorias();
        List<ProvinciaDTO> provinciasDTO = ubicacionService.getProvincias();
        List<ColeccionDTO> todasLasColecciones = coleccionService.buscarTodas(new FiltrosAgregadorDTO()); // Para el combo

        // 3. Buscar resultados filtrados
        List<ColeccionDTO> resultados = coleccionService.buscarTodas(filtros);

        // Si filtraron por ID específico, reducimos la lista
        if (idColeccion != null) {
            resultados = resultados.stream()
                    .filter(c -> c.getId().equals(idColeccion))
                    .toList();
        }

        model.addAttribute("categorias", categoriasDTO);
        model.addAttribute("provincias", provinciasDTO);
        model.addAttribute("colecciones", todasLasColecciones); // Mantenemos todas en el combo

        // 4. JSON de puntos filtrados
        String ubicacionesJson = ubicacionService.mapearUbicacionesAJson(resultados, filtros);
        model.addAttribute("todasLasUbicacionesJson", ubicacionesJson);

        // IMPORTANTE: Pasar los valores seleccionados al HTML para que el JS los recupere
        model.addAttribute("filtroMunicipiosSeleccionados", municipios);
        model.addAttribute("filtroLocalidadesSeleccionadas", localidades);

        return "mapa";
    }
}