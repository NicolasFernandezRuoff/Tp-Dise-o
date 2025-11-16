/*package integracion;

import ar.edu.utn.frba.dds.metaMapa.aplicativo.AgregacionApplication;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.categorias.AdapterJpaCategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.NormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch.CategorySearchService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch.ElasticSearchConfig;
import net.bytebuddy.utility.dispatcher.JavaDispatcher;
import org.junit.Before;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@SpringBootTest(classes = {CategorySearchService.class, ElasticSearchConfig.class}, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class ElasticSemanticSearch {

    @Container
    static ElasticsearchContainer elasticContainer =
            new ElasticsearchContainer("docker.elastic.co/elasticsearch/elasticsearch:8.11.1")
                    .withExposedPorts(9200)
                    .waitingFor(Wait.forHttp("/").forStatusCode(200));

    //@Autowired
    //private NormalizacionService normalizacionService;

    @MockitoBean
    private AdapterJpaCategoriaRepository categoriaRepository;

    @Autowired
    private CategorySearchService categorySearchService;

    @DynamicPropertySource
    static void elasticProperties(DynamicPropertyRegistry registry) {
        String elasticUrl = "http://" + elasticContainer.getHost() + ":" + elasticContainer.getMappedPort(9200);
        registry.add("elasticsearch.api.url", () -> elasticUrl);
        registry.add("elasticsearch.api.key", () -> ""); // si no usás autenticación
    }

    @Test
    public void busquedaSemanticaEnElastic() {
        CategoriaOutputDTO category = CategoriaOutputDTO.builder()
                .id(1L)
                .categoria("Terremoto destructivo")
                .build();

        // categorySearchService.indexCategory(category).block();

        CategoriaInputDTO resultado = categorySearchService.searchCategory("Terremoto").block();
        // NO LO PUEDO HACER ANDAAAAAAAAAAAAAAAAR Y SOLO ES EL INICIO
        Assertions.assertNotNull(resultado);
        Assertions.assertEquals("Terremoto destructivo", resultado.getCategoria());
    }

}
*/