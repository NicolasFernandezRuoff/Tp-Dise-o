package ar.edu.utn.frba.dds.metaMapa.services.impl.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.filtros.FiltroPorCategoriaHora;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorHoraYCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IEstadisticasHechoPorHoraYCategoriaService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.EstadisticaMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class EstadisticasHechoPorHoraYCategoriaService implements IEstadisticasHechoPorHoraYCategoriaService {

    private EstadisticaHechosPorHoraYCategoriaRepository estadisticaHechosPorHoraYCategoriaRepository;
    private CategoriaRepository categoriaRepository;

    public EstadisticasHechoPorHoraYCategoriaService(EstadisticaHechosPorHoraYCategoriaRepository estadisticaHechosPorHoraYCategoriaRepository,
                                                     CategoriaRepository categoriaRepository){
        this.estadisticaHechosPorHoraYCategoriaRepository = estadisticaHechosPorHoraYCategoriaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    @Cacheable
    public List<IEstadisticaDTO> getEstadisticasPorHoraYCategoria(CategoriaInputDTO categoria) {
        String nombreCategoria = Objects.requireNonNull(this.categoriaRepository.findById(categoria.getId()).orElse(null)).getNombre();

        FiltroPorCategoriaHora spec = new FiltroPorCategoriaHora(nombreCategoria);

        return this.estadisticaHechosPorHoraYCategoriaRepository.findAll(spec.toSpecification())
                .stream()
                .map(EstadisticaMapper::toDTO)
                .collect(Collectors.toList());
    }
}
