package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.MunicipioOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IMunicipioRepository;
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
public class MunicipioSearchService {
    private final ElasticsearchClient esClient;
    private final IMunicipioRepository municipioRepository;
    private static final Logger logger = LoggerFactory.getLogger(MunicipioSearchService.class);

    public MunicipioSearchService(ElasticsearchClient esClient,
                                  IMunicipioRepository municipioRepository) {
        this.municipioRepository = municipioRepository;
        this.esClient = esClient;
    }

    public Mono<Void> indexAllMunicipalities(List<MunicipioOutputDTO> municipalities) {
        if (municipalities.isEmpty()) {
            logger.info("No municipalities to index");
            return Mono.empty();
        }

        return Mono.fromCallable(() ->
                        esClient.bulk(b -> {
                            municipalities.forEach(mun -> b.operations(op -> op
                                    .index(idx -> idx
                                            .index("municipalities")
                                            .id(mun.getId().toString())
                                            .document(mun)
                                    )
                            ));
                            return b;
                        })
                )
                .doOnSuccess(response ->
                        logger.info("{} municipalidades indexadas", response.items().size()))
                .doOnError(error ->
                        logger.error("Error al indexar municipalidades", error))
                .then();
    }

    public Mono<MunicipioOutputDTO> searchMunicipality(String munName) {
        return Mono.fromCallable(() ->
                        esClient.search(s -> s
                                        .index("municipalities")
                                        .query(q -> q
                                                .match(m -> m
                                                        .field("nombre")
                                                        .query(munName)
                                                )
                                        ),
                                MunicipioOutputDTO.class
                        )
                )
                .flatMapMany(resp -> Flux.fromIterable(resp.hits().hits())) // hits.hits devuelve todas las categorias
                .map(Hit::source) // El source es el campo que contiene la categoria
                .next(); // Agarra el primero, que por Elasticsearch, el primero es el que más score o más parecido sea
    }

}
