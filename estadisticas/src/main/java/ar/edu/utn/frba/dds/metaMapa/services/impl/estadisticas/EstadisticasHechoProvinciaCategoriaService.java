
package ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion.ProvinciaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.filtros.FiltroProvinciaYCategoria;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorProvinciaYCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.EstadisticaMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EstadisticasHechoProvinciaCategoriaService {

    private final EstadisticaHechosPorProvinciaYCategoriaRepository estadisticasHechoProvinciaCategoriaRepository;
    private final CategoriaRepository categoriaRepository;

    public EstadisticasHechoProvinciaCategoriaService(EstadisticaHechosPorProvinciaYCategoriaRepository
                                                              estadisticasHechoProvinciaCategoriaRepository,
                                                      CategoriaRepository categoriaRepository
    ) {
        this.estadisticasHechoProvinciaCategoriaRepository = estadisticasHechoProvinciaCategoriaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Cacheable("hechoPorProvinciaYCategoria") // La vista dura hasta que se muere el programa o que actualice el Scheduler
    public List<IEstadisticaDTO> getEstadisticasProvinciaYCategoria(CategoriaInputDTO categoria) {
        if (categoria == null || categoria.getId() == null) {
            return this.estadisticasHechoProvinciaCategoriaRepository.findAll()
                    .stream()
                    .map(EstadisticaMapper::toDTO)
                    .collect(Collectors.toList());
        }
        FiltroProvinciaYCategoria spec = new FiltroProvinciaYCategoria(categoria.getNombre());
        return this.estadisticasHechoProvinciaCategoriaRepository.findAll(spec.toSpecification())
                .stream()
                .map(EstadisticaMapper::toDTO)
                .collect(Collectors.toList()); // Supuestamente cacheable guarda la data sino llama al repo
    }

    private List<String> nombresCategorias(List<CategoriaInputDTO> categorias) {
        List<Long> idsCategorias = categorias.stream()
                .map(CategoriaInputDTO::getId)
                .toList();

        return categoriaRepository.findAllById(idsCategorias).stream()
                .map(Categoria::getNombre)
                .toList();
    }


}
