package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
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

@Service
public class CategorySearchService {
    private final ElasticsearchClient esClient;
    private final AdapterJpaCategoriaRepository categoryRepository;
    private static final Logger logger = LoggerFactory.getLogger(CategorySearchService.class);

    public CategorySearchService(ElasticsearchClient esClient,
                                 AdapterJpaCategoriaRepository categoryRepository) {
        this.esClient = esClient;
        this.categoryRepository = categoryRepository;
    }

    public Mono<IndexResponse> indexCategory(CategoriaOutputDTO category) throws ElasticsearchException {
        return Mono.fromCallable(() -> {
            IndexResponse response = esClient.index(i -> i
                    .index("categories")
                    .id(category.getId().toString())
                    .document(category)
            );
            System.out.println("Category indexed: " + response.id());
            return response;
        });
    }

    public Mono<Void> syncCategories() {
        return this.categoryRepository.findAll()
                .flatMapMany(Flux::fromIterable)
                .map(c -> CategoriaOutputDTO.builder()
                        .categoria(c.getNombre())
                        .id(c.getId())
                        .build())
                .flatMap(this::indexCategory)
                .then();
    }

    public Mono<CategoriaOutputDTO> searchCategory(String categoryName) {
        return Mono.fromCallable(() ->
                        esClient.search(s -> s
                                        .index("categories")
                                        .query(q -> q
                                                .match(m -> m
                                                        .field("nombre")
                                                        .query(categoryName)
                                                )
                                        ),
                                CategoriaOutputDTO.class
                        )
                )
                .flatMapMany(resp -> Flux.fromIterable(resp.hits().hits())) // hits.hits devuelve todas las categorias
                .map(Hit::source) // El source es el campo que contiene la categoria
                .next(); // Agarra el primero, que por Elasticsearch, el primero es el que más score o más parecido sea
    }
}
