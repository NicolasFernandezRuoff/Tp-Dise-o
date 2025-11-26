package ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.filtros.FiltroPorCategoria;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IEstadisticasHechoPorCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.EstadisticaMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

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
    public List<IEstadisticaDTO> getEstadisticasPorCategoria(CategoriaInputDTO categoria) {
        if (categoria == null || categoria.getId() == null) {
            return this.estadisticaHechosPorCategoriaRepository.findAll()
                    .stream()
                    .map(EstadisticaMapper::toDTO)
                    .collect(Collectors.toList());
        }
        System.out.println("[EstadisticasHechoPorCategoriaService] DEBUG - Buscando estadísticas para categoría: " + categoria.getNombre() + " (ID: " + categoria.getId() + ")");

        String nombreCategoria = this.categoriaRepository.findById(categoria.getId()).get().getNombre();
        System.out.println("[EstadisticasHechoPorCategoriaService] DEBUG - Nombre de categoría encontrado: " + nombreCategoria);

        FiltroPorCategoria spec = new FiltroPorCategoria(nombreCategoria);

        var resultados = this.estadisticaHechosPorCategoriaRepository.findAll(spec.toSpecification());
        System.out.println("[EstadisticasHechoPorCategoriaService] DEBUG - Estadísticas encontradas en BD: " + resultados.size());

        // DEBUG: Mostrar detalles de cada estadística encontrada
        resultados.forEach(est -> {
            System.out.println("   - Estadística BD: Categoría: " + est.getCategoria().getNombre() + " (ID: " + est.getCategoria().getId() + ") - Cantidad: " + est.getCantidadHechos() + " - Fecha: " + est.getFechaElaboracion());
        });

        var dtoResultados = resultados.stream()
                .map(EstadisticaMapper::toDTO)
                .collect(Collectors.toList());

        System.out.println("[EstadisticasHechoPorCategoriaService] DEBUG - DTOs generados: " + dtoResultados.size());
        return dtoResultados;
    }
}
