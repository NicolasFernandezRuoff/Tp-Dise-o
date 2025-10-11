package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.LocalidadOutputDTO;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.search.Hit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class LocalidadSearchService {
    private final ElasticsearchClient esClient;
    private static final Logger logger = LoggerFactory.getLogger(LocalidadSearchService.class);

    public LocalidadSearchService(ElasticsearchClient esClient) {
        this.esClient = esClient;
    }

    public Mono<Void> indexAllLocalities(List<LocalidadOutputDTO> localities) {
        if (localities.isEmpty()) {
            logger.info("No localities to index");
            return Mono.empty();
        }

        return Mono.fromCallable(() ->
                        esClient.bulk(b -> {
                            localities.forEach(loc -> b.operations(op -> op
                                    .index(idx -> idx
                                            .index("localities")
                                            .id(loc.getId().toString())
                                            .document(loc)
                                    )
                            ));
                            return b;
                        })
                )
                .doOnSuccess(response ->
                        logger.info("{} localidades indexadas", response.items().size()))
                .doOnError(error ->
                        logger.error("Error al indexar localidades", error))
                .then();
    }

    public Mono<LocalidadOutputDTO> searchLocalidad(String locName) {
        return Mono.fromCallable(() ->
                        esClient.search(s -> s
                                        .index("localities")
                                        .query(q -> q
                                                .match(m -> m
                                                        .field("nombre")
                                                        .query(locName)
                                                )
                                        ),
                                LocalidadOutputDTO.class
                        )
                )
                .flatMapMany(resp -> Flux.fromIterable(resp.hits().hits()))
                .map(Hit::source)
                .next();
    }

}
