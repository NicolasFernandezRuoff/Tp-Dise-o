package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ElasticSearchConfig {
    @Value("${elasticsearch.api.url}")
    private String serverUrl;

    @Value("${elasticsearch.api.key}")
    private String apiKey;

    // El Bean crea como un Componente único al ElasticsearchClient
    @Bean
    public ElasticsearchClient elasticsearchClient() {
        return ElasticsearchClient.of(builder -> builder
                .host(serverUrl)
                .apiKey(apiKey)
        );
    }
}
