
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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

    @Cacheable("hechoPorProvinciaYCategoria")
    public List<IEstadisticaDTO> getEstadisticasProvinciaYCategoria(Long categoria) {
        List<EstadisticasHechosProvinciaCategorias> resultados;

        // Caso 1: Sin filtro (Devolver TOP 10 más reciente)
        if (categoria == null) {
            Pageable top10 = PageRequest.of(0, 10);
            var loteReciente = this.estadisticasHechoProvinciaCategoriaRepository.findTop10Last(top10);

            return loteReciente.stream()
                    .map(EstadisticaMapper::toDTO)
                    .collect(Collectors.toList());
        }

        // Caso 2: Con filtro (Devolver la estadística más reciente para la categoría)
        resultados = this.estadisticasHechoProvinciaCategoriaRepository.findLastByCategoriaId(categoria);

        return resultados.stream()
                .map(EstadisticaMapper::toDTO)
                .collect(Collectors.toList());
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
