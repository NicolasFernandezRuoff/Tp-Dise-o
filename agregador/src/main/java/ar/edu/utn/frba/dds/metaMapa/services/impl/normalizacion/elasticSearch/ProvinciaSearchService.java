package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ProvinciaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.categorias.AdapterJpaCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.ubicaciones.AdapterJpaProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IProvinciaRepository;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class ProvinciaSearchService {
    private final ElasticsearchClient esClient;
    private final IProvinciaRepository provinciaRepository;
    private static final Logger logger = LoggerFactory.getLogger(ProvinciaSearchService.class);

    public ProvinciaSearchService(ElasticsearchClient esClient,
                                  IProvinciaRepository provinciaRepository) {
        this.esClient = esClient;
        this.provinciaRepository = provinciaRepository;
    }

    public Mono<Void> indexAllProvinces(List<ProvinciaOutputDTO> provOutputDTOs) {
        if(provOutputDTOs.isEmpty()) {
            logger.error("Provincias no encontradas");
            return Mono.empty();
        }
        return Mono.fromCallable(() ->
                        esClient.bulk(b -> {
                            provOutputDTOs.forEach(p -> b.operations(o -> o
                                    .index(i -> i
                                            .index("provincies")
                                            .id(p.getId().toString())
                                            .document(p)
                                    )
                            ));
                            return b;
                        })
        )
                .doOnSuccess(response ->
                        logger.info("{} provincias indexadas", response.items().size()))
                .doOnError(error ->
                        logger.error("Error al indexar provincias", error))
                .then();
    }

    public Mono<ProvinciaOutputDTO> searchProvince(String provName) {
        return Mono.fromCallable(() ->
                        esClient.search(s -> s
                                        .index("provinces")
                                        .query(q -> q
                                                .match(m -> m
                                                        .field("nombre")
                                                        .query(provName)
                                                )
                                        ),
                                ProvinciaOutputDTO.class
                        )
                )
                .flatMapMany(resp -> Flux.fromIterable(resp.hits().hits())) // hits.hits devuelve todas las categorias
                .map(Hit::source) // El source es el campo que contiene la categoria
                .next(); // Agarra el primero, que por Elasticsearch, el primero es el que más score o más parecido sea
    }
}
