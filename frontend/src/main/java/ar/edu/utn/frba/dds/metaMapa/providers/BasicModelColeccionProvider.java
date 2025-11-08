package ar.edu.utn.frba.dds.metaMapa.providers;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.LocalidadDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.MunicipioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.ProvinciaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ICategoriaService;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces.ubicacion.IUbicacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BasicModelColeccionProvider {
    private final ICategoriaService categoriaService;
    private final IUbicacionService ubicacionService;

    public Mono<Model> poblarModelConFiltros(Model model) {
        Mono<List<CategoriaDTO>> categoriasMono = categoriaService.getAllCategorias().collectList();
        Mono<List<LocalidadDTO>> localidadesMono = ubicacionService.getLocalidades().collectList();
        Mono<List<MunicipioDTO>> municipiosMono = ubicacionService.getMunicipios().collectList();
        Mono<List<ProvinciaDTO>> provinciasMono = ubicacionService.getProvincias().collectList();

        return Mono.zip(
                        categoriasMono,
                        localidadesMono,
                        municipiosMono,
                        provinciasMono
                )
                .map(tupla -> {
                    model.addAttribute("categorias", tupla.getT1());
                    model.addAttribute("localidades", tupla.getT2());
                    model.addAttribute("municipios", tupla.getT3());
                    model.addAttribute("provincias", tupla.getT4());

                    return model;
                });
    }
}

