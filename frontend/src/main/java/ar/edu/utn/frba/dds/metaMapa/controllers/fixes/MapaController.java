package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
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
import org.springframework.web.bind.annotation.RequestParam;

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
        model.addAttribute("provincias", provincias);
        model.addAttribute("municipios", municipios);
        model.addAttribute("localidades", localidades);
        model.addAttribute("colecciones", colecciones);
        model.addAttribute("idColeccion", null);

        String ubicacionesJson = ubicacionService.mapearUbicacionesAJson(colecciones);
        model.addAttribute("todasLasUbicacionesJson", ubicacionesJson);

        return "mapa";
    }

    @GetMapping("/filtrado")
    public String filtrarMapa(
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
        FiltroColeccionDTO filtros = FiltroColeccionDTO.builder()
                .categorias(categorias)
                .titulos(titulos)
                .provincias(provincias)
                .municipios(municipios)
                .localidades(localidades)
                .fechaInicio(fechaInicio)
                .fechaFin(fechaFin)
                .build();

        List<CategoriaDTO> categoriasDTO = categoriaService.getAllCategorias();
        List<ProvinciaDTO> provinciasDTO = ubicacionService.getProvincias();
        List<MunicipioDTO> municipiosDTO = ubicacionService.getMunicipios();
        List<LocalidadDTO> localidadesDTO = ubicacionService.getLocalidades();

        // Filtrás la colección seleccionada
        List<ColeccionDTO> coleccionFiltrada =
                coleccionService.buscarTodas(filtros)
                        .stream()
                        .filter(c -> c.getId().equals(idColeccion))
                        .toList();

        model.addAttribute("categorias", categoriasDTO);
        model.addAttribute("provincias", provinciasDTO);
        model.addAttribute("municipios", municipiosDTO);
        model.addAttribute("localidades", localidadesDTO);
        model.addAttribute("colecciones", coleccionFiltrada);
        model.addAttribute("idColeccion", idColeccion);

        String ubicacionesJson = ubicacionService.mapearUbicacionesAJson(coleccionFiltrada);
        model.addAttribute("todasLasUbicacionesJson", ubicacionesJson);

        return "mapa";
    }
}
