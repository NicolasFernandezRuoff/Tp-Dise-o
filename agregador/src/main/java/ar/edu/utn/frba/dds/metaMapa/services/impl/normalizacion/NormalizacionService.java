package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch.CategorySearchService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INormalizacionService;
import org.springframework.stereotype.Service;

@Service
public class NormalizacionService implements INormalizacionService {
    private final DateNormalizer dateNormalizer;
    private final CategorySearchService categorySearchService;
    // El de ubicacion

    public NormalizacionService(DateNormalizer dateNormalizer,
                                CategorySearchService categorySearchService) {
        this.dateNormalizer = dateNormalizer;
        this.categorySearchService = categorySearchService;
    }

    public Hecho normalizar(HechoInputDTO hecho) {
        // ToDo
        return null;
    }
}
