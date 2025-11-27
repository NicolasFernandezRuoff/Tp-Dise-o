package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CategoryESException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.categorias.AdapterJpaCategoriaRepository;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategorySearchService {
    private final ElasticsearchClient esClient;
    private final AdapterJpaCategoriaRepository categoryRepository;
    private LocalDateTime lastSync = LocalDateTime.of(2000, 1, 1, 0, 0);
    private static final Logger logger = LoggerFactory.getLogger(CategorySearchService.class);

    public CategorySearchService(ElasticsearchClient esClient,
                                 AdapterJpaCategoriaRepository categoryRepository) {
        this.esClient = esClient;
        this.categoryRepository = categoryRepository;
    }

    public Mono<Void> indexAllCategories(List<CategoriaOutputDTO> categories) {
        if(categories.isEmpty())
            return Mono.empty();

        return Mono.fromCallable(() ->
                        esClient.bulk(b -> {
                            categories.forEach(category -> b.operations(op -> op
                                    .index(idx -> idx
                                            .index("categories")
                                            .id(category.getId().toString())
                                            .document(category)
                                    )
                            ));
                            return b;
                        })
                )
                .doOnSuccess(response ->
                        logger.info("{} categorías indexadas en ElasticSearch", response.items().size()))
                .then();
    }

    public Mono<Void> syncCategories() {
        System.out.println(lastSync);
        return this.categoryRepository.findByCreatedAtAfter(lastSync)
                .map(c -> CategoriaOutputDTO.builder()
                        .categoria(c.getDescripcion())
                        .id(c.getId())
                        .build())
                .collectList()
                .flatMap(this::indexAllCategories)
                .doOnSuccess(v -> {
                    lastSync = LocalDateTime.now();
                })
                .onErrorMap(e -> new CategoryESException("Categoria Search falló al querer sincronizar ES"))
                .then();
    }

    public Mono<CategoriaInputDTO> searchCategory(String categoryName) {
        return Mono.fromCallable(() ->
                        esClient.search(s -> s
                                        .index("categories")
                                        .query(q -> q
                                                .match(m -> m
                                                        .field("categoria")
                                                        .query(categoryName)
                                                )
                                        ),
                                CategoriaOutputDTO.class
                        )
                )
                .flatMapMany(resp -> Flux.fromIterable(resp.hits().hits()))
                .map(Hit::source)
                .map(c -> CategoriaInputDTO.builder()
                        .id(c.getId())
                        .categoria(c.getCategoria())
                        .build())
                .next();
    }

    public Mono<Categoria> findByDescripcionInDB(String desc) {
        return this.categoryRepository.findByDescripcion(desc);
    }
}
