package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.categorias.AdapterJpaCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.categorias.CategoriaRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ElasticSyncService {
    private final AdapterJpaCategoriaRepository categoryRepository;
    private final CategorySearchService categorySearchService;

    public ElasticSyncService(AdapterJpaCategoriaRepository categoryRepository,
                              CategorySearchService categorySearchService) {
        this.categoryRepository = categoryRepository;
        this.categorySearchService = categorySearchService;
    }

    public Mono<Void> syncCategories() {
        return this.categoryRepository.findAll()
                .flatMapMany(Flux::fromIterable)
                .map(c -> CategoriaOutputDTO.builder()
                        .categoria(c.getNombre())
                        .id(c.getId())
                        .build())
                .flatMap(this.categorySearchService::indexCategory)
                .then();
    }
}
