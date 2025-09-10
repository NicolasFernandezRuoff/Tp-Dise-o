package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ubicacion.ProvinciaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.ProcesadorEstadisticasHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.filtros.FiltroProvinciaYCategoria;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.EstadisticaHechosPorProvinciaYCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ProvinciaRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EstadisticasHechoProvinciaCategoriaService {


    private EstadisticaHechosPorProvinciaYCategoriaRepository estadisticasHechoProvinciaCategoriaRepository;
    private CategoriaRepository categoriaRepository;
    private ProvinciaRepository provinciaRepository;

    public EstadisticasHechoProvinciaCategoriaService(EstadisticaHechosPorProvinciaYCategoriaRepository
                                                              estadisticasHechoProvinciaCategoriaRepository,
                                                      CategoriaRepository categoriaRepository,
                                                      ProvinciaRepository provinciaRepository
    ) {
        this.estadisticasHechoProvinciaCategoriaRepository = estadisticasHechoProvinciaCategoriaRepository;
        this.categoriaRepository = categoriaRepository;
        this.provinciaRepository = provinciaRepository;
    }

    @Cacheable("hechoPorProvinciaYCategoria") // La vista dura hasta que se muere el programa o que actualice el Scheduler
    public List<EstadisticasHechosProvinciaCategorias> getEstadisticasProvinciaYCategoria(List<CategoriaInputDTO> categorias,
                                                                                          List<ProvinciaInputDTO> provincias){
        List<String> nombresCategorias = this.nombresCategorias(categorias);
        // List<String> nombresProvincias = this.nombresProvincias(provincias);
        FiltroProvinciaYCategoria spec = new FiltroProvinciaYCategoria(nombresCategorias);
        return this.estadisticasHechoProvinciaCategoriaRepository.findAll(spec.toSpecification()); // Supuestamente cacheable guarda la data sino llama al repo
    }

    private List<String> nombresCategorias(List<CategoriaInputDTO> categorias) {
        List<Long> idsCategorias = categorias.stream()
                .map(CategoriaInputDTO::getId)
                .toList();

        return categoriaRepository.findAllById(idsCategorias).stream()
                .map(Categoria::getNombre)
                .toList();
    }

//    private List<String> nombresProvincias(List<ProvinciaInputDTO> provincias) {
//        List<Long> idsProvincias = provincias.stream()
//                .map(ProvinciaInputDTO::getId)
//                .toList();
//
//        return provinciaRepository.findAllById(idsProvincias).stream()
//                .map(Provincia::getNombre)
//                .toList();
//    }

}
