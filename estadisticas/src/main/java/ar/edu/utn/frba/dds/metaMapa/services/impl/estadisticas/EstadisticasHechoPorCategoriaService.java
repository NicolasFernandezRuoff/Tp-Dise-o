package ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IEstadisticasHechoPorCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.EstadisticaMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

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
    @Cacheable("EstadisticasPorCategoria")
    public List<IEstadisticaDTO> getEstadisticasPorCategoria(Long categoria) {

        // CASO 1: Sin ID de categoría -> Obtener el TOP 10 MÁS RECIENTE
        if (categoria == null) {
            Pageable topTen = PageRequest.of(0, 10);
            List<EstadisticasHechosCategorias> top10Resultados = this.estadisticaHechosPorCategoriaRepository.findTop10Last(topTen);

            return top10Resultados.stream()
                    .map(EstadisticaMapper::toDTO)
                    .collect(Collectors.toList());
        }

        // CASO 2: Con ID de categoría -> Obtener la última estadística para esa categoría
        List<EstadisticasHechosCategorias> resultados = this.estadisticaHechosPorCategoriaRepository.findLastByCategoriaId(categoria);

        return resultados.stream()
                .map(EstadisticaMapper::toDTO)
                .collect(Collectors.toList());
    }
}
