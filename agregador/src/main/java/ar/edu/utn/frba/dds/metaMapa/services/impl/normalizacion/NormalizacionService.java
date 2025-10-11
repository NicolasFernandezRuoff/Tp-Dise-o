package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.DateCannotBeNullException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.UbicacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch.CategorySearchService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.CategoriaMapper;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
public class NormalizacionService implements INormalizacionService {
    private final DateNormalizer dateNormalizer;
    private final CategorySearchService categorySearchService;
    private final UbicacionNormalizer ubicacionNormalizer;

    public NormalizacionService(DateNormalizer dateNormalizer,
                                CategorySearchService categorySearchService,
                                UbicacionNormalizer ubicacionNormalizer) {
        this.dateNormalizer = dateNormalizer;
        this.categorySearchService = categorySearchService;
        this.ubicacionNormalizer = ubicacionNormalizer;
    }

    @Override
    public Mono<Hecho> normalizarUbiYFecha(HechoInputDTO hechoInput, Fuente fuente, Categoria categoria) {
        System.out.println("Nombre post normalizar" + categoria.getDescripcion());
        Hecho hechoInicial = Hecho.builder()
                .categoria(categoria)
                .fuente(fuente)
                .build();

        // Normalizamos fecha
        if(hechoInput.getFechaAcontecimiento() == null)
            return Mono.error(new DateCannotBeNullException(hechoInput.getIdHechoExterno()));
        hechoInicial.setFechaAcontecimiento((LocalDateTime) dateNormalizer.normalizeFactDate(hechoInput.getFechaAcontecimiento()));



        return null;

    }

    @Override
    public Mono<Categoria> normalizarCategoria(String nombreCategoria) {
        System.out.println("Nombre pre normalizar" + nombreCategoria);
        return this.categorySearchService.searchCategory(nombreCategoria)
                .map(CategoriaMapper::toDomain);
    }

}
