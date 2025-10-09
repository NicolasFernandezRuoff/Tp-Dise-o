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

    // Usar Bulk!!!

    public Mono<IndexResponse> indexMunicipality(MunicipioOutputDTO munDTO) {
        return Mono.fromCallable(() -> {
            IndexResponse response = esClient.index(i -> i
                    .index("municipalities")
                    .id(munDTO.getId().toString())
                    .document(munDTO)
            );
            System.out.println("Municipality indexed: " + response.id());
            return response;
        });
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
