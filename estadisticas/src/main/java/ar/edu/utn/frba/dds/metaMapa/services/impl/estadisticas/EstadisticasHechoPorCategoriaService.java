package ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.filtros.FiltroPorCategoria;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IEstadisticasHechoPorCategoriaService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EstadisticasHechoPorCategoriaService implements IEstadisticasHechoPorCategoriaService {

    private EstadisticaHechosPorCategoriaRepository estadisticaHechosPorCategoriaRepository;
    private CategoriaRepository categoriaRepository;

    public EstadisticasHechoPorCategoriaService(EstadisticaHechosPorCategoriaRepository estadisticaHechosPorCategoriaRepository,
                                                CategoriaRepository categoriaRepository) {
        this.estadisticaHechosPorCategoriaRepository = estadisticaHechosPorCategoriaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    @Cacheable
    public List<EstadisticasHechosCategorias> getEstadisticasPorCategoria(CategoriaInputDTO categoria) {

        String nombreCategoria = this.categoriaRepository.findById(categoria.getId()).get().getNombre();

        FiltroPorCategoria spec = new FiltroPorCategoria(nombreCategoria);

        return this.estadisticaHechosPorCategoriaRepository.findAll(spec.toSpecification());
    }
}
