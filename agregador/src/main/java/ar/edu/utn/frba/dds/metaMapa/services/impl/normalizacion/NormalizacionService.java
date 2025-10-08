package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch.CategorySearchService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NormalizacionService implements INormalizacionService {
    private final DateNormalizer dateNormalizer;
    private final CategorySearchService categorySearchService;
    private final GeorefAdapter georefAdapter;
    // El de ubicacion

    public NormalizacionService(DateNormalizer dateNormalizer,
                                CategorySearchService categorySearchService,
                                GeorefAdapter georefAdapter) {
        this.dateNormalizer = dateNormalizer;
        this.categorySearchService = categorySearchService;
        this.georefAdapter = georefAdapter;
    }

    public Hecho normalizar(HechoInputDTO hechoInput) {

//        Fuente fuente = new Fuente();
//
//        Categoria categoria = categorySearchService.searchCategory(hechoInput.getCategoria());
//
//        Hecho hecho = HechoMapper.toDomain(hechoInput, fuente, hechoInput.getCategoria());
//
//        LocalDateTime fechaNormalizada = this.dateNormalizer.normalizeDateTime(hecho.getFechaAcontecimiento().toString());
//        hecho.setFechaAcontecimiento(fechaNormalizada);
//
//
//
//        return hecho;
        return null;
    }
}
