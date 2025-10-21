import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import ar.edu.utn.frba.dds.metaMapa.aplicativo.AgregacionApplication;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.FuenteOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.services.impl.ConsensoService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.RefrescoService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.CategoriaMapper;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@SpringBootTest(classes = AgregacionApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(SpringExtension.class)
@Testcontainers

public class ColeccionIT {

    public ColeccionIT() {
        // Default public constructor
    }

    @Container
    static MySQLContainer<?> mysqlContainer = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    @DynamicPropertySource
    static void setDatasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysqlContainer::getJdbcUrl);
        registry.add("spring.datasource.username", mysqlContainer::getUsername);
        registry.add("spring.datasource.password", mysqlContainer::getPassword);
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RefrescoService refrescoService;

    @Autowired
    private ConsensoService consensoService;


    private List<CategoriaOutputDTO> categorias;
    private FuenteOutputDTO fuenteResponse1;
    private FuenteOutputDTO fuenteResponse2;
    private FuenteOutputDTO fuenteResponse3;
    private ColeccionInputDTO coleccionInput;
    private ColeccionOutputDTO coleccionResponse;

    @BeforeEach
    public void setupCategorias() {

        FuenteInputDTO fuente1 = FuenteInputDTO.builder()
                .idExterno(1L)
                .tipoFuente(OrigenHecho.ESTATICA)
                .path("/api/estaticas/fuentes")
                .build();


        FuenteInputDTO fuente2 = FuenteInputDTO.builder()
                .idExterno(2L)
                .tipoFuente(OrigenHecho.ESTATICA)
                .path("/api/estaticas/fuentes")
                .build();

        FuenteInputDTO fuente3 = FuenteInputDTO.builder()
                .idExterno(3L)
                .tipoFuente(OrigenHecho.ESTATICA)
                .path("/api/estaticas/fuentes")
                .build();

        fuenteResponse1 = restTemplate.postForObject(
                "http://localhost:" + port + "/api/agregacion/fuentes",
                fuente1,
                FuenteOutputDTO.class);

        fuenteResponse2 = restTemplate.postForObject(
                "http://localhost:" + port + "/api/agregacion/fuentes",
                fuente2,
                FuenteOutputDTO.class);

        fuenteResponse3 = restTemplate.postForObject(
                "http://localhost:" + port + "/api/agregacion/fuentes",
                fuente3,
                FuenteOutputDTO.class);

        CriterioDTO criterio = CriterioDTO.builder()
                .categoria("INCENDIOO")
                .build();


        coleccionInput = ColeccionInputDTO.builder()
                .titulo("Coleccion con muchos hechos")
                .descripcion("Descripción de la coleccion con muchos hechos")
                .criterioDePertenencia(List.of(criterio))
                .algoritmoConsenso(AlgoritmoConsenso.MAYORIA_SIMPLE)
                .fuentes(List.of(fuente2, fuente3, fuente1))
                .build();

        coleccionResponse = restTemplate.postForObject(
                "http://localhost:" + port + "/api/agregacion/colecciones",
                coleccionInput,
                ColeccionOutputDTO.class);

    restTemplate.delete("http://localhost:" + port + "/api/agregacion/categorias/many");

    ResponseEntity<List<CategoriaOutputDTO>> response = restTemplate.exchange(
        "http://localhost:" + port + "/api/agregacion/categorias/many",
        HttpMethod.POST,
        new HttpEntity<>(List.of(
            CategoriaInputDTO.builder().categoria("INCENDIO").build(),
            CategoriaInputDTO.builder().categoria("ACCIDENTE").build(),
            CategoriaInputDTO.builder().categoria("INUNDACION").build(),
            CategoriaInputDTO.builder().categoria("NATURAL").build(),
            CategoriaInputDTO.builder().categoria("Muerte Vial").build(),
            CategoriaInputDTO.builder().categoria("Desastre Natural").build(),
            CategoriaInputDTO.builder().categoria("Asesinato").build(),
            CategoriaInputDTO.builder().categoria("Humanitario").build(),
            CategoriaInputDTO.builder().categoria("Suicidio").build(),
            CategoriaInputDTO.builder().categoria("Derrumbe en obra en construcción").build(),
            CategoriaInputDTO.builder().categoria("Accidente con maquinaria industrial").build(),
            CategoriaInputDTO.builder().categoria("Caída de aeronave").build()
        )),
        new ParameterizedTypeReference<List<CategoriaOutputDTO>>() {}
    );

    categorias = response.getBody();
    }

    @Test
    public void navegarHechosIrrestrictos() {
    
        assert fuenteResponse1 != null : "Error: fuente1 guardada es null";
        assert fuenteResponse2 != null : "Error: fuente2 guardada es null";
        assert fuenteResponse3 != null : "Error: fuente3 guardada es null";
        assert coleccionResponse != null : "Error: coleccion guardada es null";
        
         // ======= Vamos a buscar la coleccion creada =======
         ColeccionOutputDTO coleccionOutPut = restTemplate.getForObject(
             "http://localhost:" + port + "/api/agregacion/colecciones" + "/" + 1, 
             ColeccionOutputDTO.class);
        
        assert coleccionOutPut != null : "Error: coleccion obtenida es null";
            
             
        System.out.println("Coleccion obtenida: " + coleccionOutPut);
        refrescoService.refreshAllHechos().block();
             
        List<HechoOutputDTO> hechosDeLaColeccion = restTemplate.exchange(
            "http://localhost:" + port + "/api/agregacion/navegacion/colecciones/" + coleccionResponse.getId() + "/hechos/irrestrictos",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<HechoOutputDTO>>() {}
            ).getBody();

        assert hechosDeLaColeccion != null : "Error: hechos de la coleccion es null";
        assert hechosDeLaColeccion.size() == 65 : "Error: la cantidad de hechos es incorrecta, se esperaba 65 pero se obtuvo " + hechosDeLaColeccion.size();
    }


    @Test
    public void navegarHechosConsensuadosConsensoAbsoluto(){

        ColeccionOutputDTO coleccionOutPut = restTemplate.getForObject(
             "http://localhost:" + port + "/api/agregacion/colecciones" + "/" + 1, 
             ColeccionOutputDTO.class);

        AlgoritmoConsensoInputDTO algoritmoInput = AlgoritmoConsensoInputDTO.builder()
            .algoritmoConsenso(AlgoritmoConsenso.CONSENSO_ABSOLUTO)
            .build();

        restTemplate.patchForObject(
            "http://localhost:" + port + "/api/agregacion/colecciones/" + coleccionOutPut.getId() + "/algoritmo", 
            algoritmoInput, 
            ColeccionOutputDTO.class);

        ColeccionOutputDTO coleccionOutPut2 = restTemplate.getForObject(
                "http://localhost:" + port + "/api/agregacion/colecciones" + "/" + 1,
                ColeccionOutputDTO.class);

        assert coleccionOutPut2.getAlgoritmoConsenso().name().equals("CONSENSO_ABSOLUTO");


        refrescoService.refreshAllHechos().block();

        // Simulamoms que se refrescan los hechos por consenso
        consensoService.ejecutarConsensoParaTodasLasColecciones().block();

        List<HechoOutputDTO> hechosDeLaColeccion = restTemplate.exchange(
            "http://localhost:" + port + "/api/agregacion/navegacion/colecciones/" + coleccionResponse.getId() + "/hechos/consensuados",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<HechoOutputDTO>>() {}
            ).getBody();

        assert hechosDeLaColeccion != null : "Error: hechos de la coleccion es null";
        assert hechosDeLaColeccion.size() == 1 : "Error: la cantidad de hechos es incorrecta, se esperaba 1 pero se obtuvo " + hechosDeLaColeccion.size();
            
    }


    // @Test
    // public void crearColeccion(){

    //     FiltrosDTO filtros = FiltrosDTO.builder()
    //         .categoria("INCENDIO")
    //         .build();
            
    //     FuenteInputDTO fuenteInput = FuenteInputDTO.builder()
    //     .idExterno(1L)
    //     .tipoFuente(OrigenHecho.ESTATICA)
    //     .path("/api/estaticas/fuentes")
    //     .build();
            
    //     // ======= Guardamos la fuente =======
    //     FuenteOutputDTO fuenteResponse = restTemplate.postForObject(
    //         "http://localhost:" + port + "/api/agregacion/fuentes", 
    //         fuenteInput, 
    //         FuenteOutputDTO.class);

    //     assert fuenteResponse != null : "Error: fuente guardada es null";

    //     ColeccionInputDTO coleccionInput = ColeccionInputDTO.builder()
    //         .titulo("Colección de Prueba")
    //         .descripcion("Descripción de la colección de prueba")
    //         .criterioDePertenencia(filtros)
    //         .algoritmoConsenso(AlgoritmoConsenso.MAYORIA_SIMPLE)
    //         .fuentes(List.of(fuenteInput))
    //         .build();


    //     // ======= Creamos la coleccion =======
    //     ColeccionOutputDTO coleccionResponse = restTemplate.postForObject(
    //         "http://localhost:" + port + "/api/agregacion/colecciones", 
    //         coleccionInput, 
    //         ColeccionOutputDTO.class);

    //     // ======= Vamos a buscar la coleccion creada =======
    //     ColeccionOutputDTO coleccionOutPut = restTemplate.getForObject(
    //         "http://localhost:" + port + "/api/agregacion/colecciones" + "/" + 1, 
    //         ColeccionOutputDTO.class);

    //     if (coleccionResponse == null) {
    //         System.err.println("Error: coleccionResponse is null");
    //         System.err.println("URL called: http://localhost:" + port + "/api/agregacion/colecciones");
    //         System.err.println("ColeccionInput: " + coleccionInput);
    //         throw new AssertionError("Failed to create collection - response is null");
    //     }
        
    //     // System.err.println("Colección creada exitosamente: " + coleccionOutPut);
    //     // System.err.println("Colección creada con Algoritmo: " + coleccionOutPut.getNombreAlgoritmoConsenso());


    //     assert coleccionOutPut.getNombreAlgoritmoConsenso().equals("MAYORIA_SIMPLE");

    //     // ======= Agregamos una fuente =======
    //     ColeccionOutputDTO coleccionFinalResponse = restTemplate.postForObject(
    //         "http://localhost:" + port + "/api/agregacion/colecciones/" + 1 + "/fuentes", 
    //         fuenteInput, 
    //         ColeccionOutputDTO.class);

    //     if (coleccionFinalResponse == null) {
    //         System.err.println("Error: coleccionFinalResponse is null");
    //         System.err.println("URL called: http://localhost:" + port + "/api/agregacion/colecciones/" + coleccionResponse.getId() + "/fuentes");
    //         System.err.println("FuenteInput: " + fuenteInput);
    //         throw new AssertionError("Error al agregar fuente a la colección - la colección final es null");
    //     }
        
    //     if (coleccionFinalResponse.getFuentes() == null) {
    //         System.err.println("Error: coleccionFinalResponse.getFuentes() is null");
    //         System.err.println("ColeccionFinalResponse: " + coleccionFinalResponse);
    //         throw new AssertionError("Error al agregar fuente: La lista de fuentes de la colección es null");
    //     }
        
    //     if (coleccionFinalResponse.getFuentes().isEmpty()) {
    //         System.err.println("Error: coleccionFinalResponse.getFuentes() is empty");
    //         System.err.println("Expected at least one source, but got: " + coleccionFinalResponse.getFuentes().size());
    //         throw new AssertionError("Error al agregar fuente: La lista de fuentes de la colección está vacía");
    //     }

    //     System.out.println("Test passed! Collection created with " + coleccionFinalResponse.getFuentes());
    //     System.out.println("Test passed! Collection created with " + coleccionFinalResponse.getFuentes().size() + " sources");

    // }


}

