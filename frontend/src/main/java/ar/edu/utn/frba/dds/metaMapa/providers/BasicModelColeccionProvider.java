package ar.edu.utn.frba.dds.metaMapa.providers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IUbicacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BasicModelColeccionProvider {

    private final ICategoriaService categoriaService;
    private final IUbicacionService ubicacionService;

    public void poblarModelConFiltros(Model model) {

        // 1. Asumimos que los servicios ahora devuelven Listas (no Flux)
        //    (Ya que ambos llaman al WebApiCallerService bloqueante)
        List<CategoriaDTO> categorias = categoriaService.getAllCategorias();
        List<LocalidadDTO> localidades = ubicacionService.getLocalidades();
        List<MunicipioDTO> municipios = ubicacionService.getMunicipios();
        List<ProvinciaDTO> provincias = ubicacionService.getProvincias();

        // 2. No hay Mono.zip. Solo poblamos el modelo.
        model.addAttribute("categorias", categorias);
        model.addAttribute("localidades", localidades);
        model.addAttribute("municipios", municipios);
        model.addAttribute("provincias", provincias);
    }
}