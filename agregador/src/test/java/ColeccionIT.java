import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import ar.edu.utn.frba.dds.metaMapa.aplicativo.AgregacionApplication;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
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
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.RefrescoService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.CategoriaMapper;
import reactor.core.publisher.Flux;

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
            .withPassword("testpass")
            .withReuse(true);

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

    public List<FuenteOutputDTO> crearFuentes(){
        FuenteInputDTO fuente = FuenteInputDTO.builder()
            .idExterno(1L)
            .tipoFuente(OrigenHecho.ESTATICA)
            .path("/api/data")
            .build();

        FuenteOutputDTO fuenteResponse = restTemplate.postForObject(
            "http://localhost:" + port + "/api/agregacion/fuentes", 
            fuente, 
            FuenteOutputDTO.class);
        
        return List.of(fuenteResponse);
    }

    //  @PostMapping("/many")
    // public Flux<CategoriaOutputDTO> createAll(@RequestBody List<CategoriaInputDTO> data) {
    //     return this.categoriaRepository
    //             .saveAll(data.stream().map(CategoriaMapper::toDomain).toList())
    //             .map(CategoriaMapper::toDTO);
    // }


    private List<CategoriaOutputDTO> categorias; // campo de la clase

    @BeforeEach
    public void setupCategorias() {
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
    public void crearFuente() {
        // FuenteInputDTO fuente = FuenteInputDTO.builder()
        //     .idExterno(1L)
        //     .tipoFuente(OrigenHecho.ESTATICA)
        //     .path("/api/estaticas/fuentes")
        //     .build();
        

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
        
        FuenteInputDTO fuente4 = FuenteInputDTO.builder()
            .idExterno(4L)
            .tipoFuente(OrigenHecho.ESTATICA)
            .path("/api/estaticas/fuentes")
            .build();
        

        // FuenteOutputDTO fuenteResponse = restTemplate.postForObject(
        //     "http://localhost:" + port + "/api/agregacion/fuentes", 
        //     fuente, 
        //     FuenteOutputDTO.class);


        FuenteOutputDTO fuenteResponse2 = restTemplate.postForObject(
            "http://localhost:" + port + "/api/agregacion/fuentes", 
            fuente2, 
            FuenteOutputDTO.class);

        FuenteOutputDTO fuenteResponse3 = restTemplate.postForObject(
            "http://localhost:" + port + "/api/agregacion/fuentes", 
            fuente3, 
            FuenteOutputDTO.class);

        FuenteOutputDTO fuenteResponse4 = restTemplate.postForObject(
            "http://localhost:" + port + "/api/agregacion/fuentes", 
            fuente4, 
            FuenteOutputDTO.class);

        
        // List<HechoInputDTO> hechos = restTemplate.exchange(
        //     "http://localhost:" + port + "/api/agregacion/fuentes" + "/" + fuenteResponse.getId(), 
        //     HttpMethod.GET,
        //     null,
        //     new ParameterizedTypeReference<List<HechoInputDTO>>(){}).getBody();


        FiltrosDTO filtros = FiltrosDTO.builder()
            .categoria("INCENDIOO")
            .build();
            

        ColeccionInputDTO coleccionInput = ColeccionInputDTO.builder()
            .titulo("Coleccion con muchos hechos")
            .descripcion("Descripción de la coleccion con muchos hechos")
            .criterioDePertenencia(filtros)
            .algoritmoConsenso(AlgoritmoConsenso.MAYORIA_SIMPLE)
            .fuentes(List.of(fuente2, fuente3, fuente4))
            .build();


        System.out.println("Las fuentes de la coleccion son: " + coleccionInput.getFuentes());
        
        // ======= Creamos la coleccion =======
        ColeccionOutputDTO coleccionResponse = restTemplate.postForObject(
            "http://localhost:" + port + "/api/agregacion/colecciones", 
            coleccionInput, 
            ColeccionOutputDTO.class);

        
         // ======= Vamos a buscar la coleccion creada =======
         ColeccionOutputDTO coleccionOutPut = restTemplate.getForObject(
             "http://localhost:" + port + "/api/agregacion/colecciones" + "/" + 1, 
             ColeccionOutputDTO.class);
            
             
        System.out.println("Coleccion obtenida: " + coleccionOutPut);
        refrescoService.refreshAllHechos().block();
             
        List<HechoOutputDTO> hechosDeLaColeccion = restTemplate.exchange(
            "http://localhost:" + port + "/api/agregacion/navegacion/colecciones/" + coleccionResponse.getId() + "/hechos/irrestrictos",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<HechoOutputDTO>>() {}
            ).getBody();

        System.out.println("Hechos obtenidos: " + hechosDeLaColeccion);
        // System.out.println("Fuente guardada: " + fuenteResponse);
        System.out.println("Fuente guardada: " + fuenteResponse2);
        System.out.println("Fuente guardada: " + fuenteResponse3);
        System.out.println("Fuente guardada: " + fuenteResponse4);
        System.out.println("Cantidad de hechos de la coleccion: " + hechosDeLaColeccion.size());

        // assert fuenteResponse != null : "Error: fuente guardada es null";

        // assert fuenteResponse.getIdExterno().equals(fuente.getIdExterno());
        // assert fuenteResponse.getTipoFuente().equals(fuente.getTipoFuente());
        // assert fuenteResponse.getPath().equals(fuente.getPath());

    }


    @Test
    public void crearColeccion(){

        FiltrosDTO filtros = FiltrosDTO.builder()
            .categoria("INCENDIO")
            .build();
            
        FuenteInputDTO fuenteInput = FuenteInputDTO.builder()
        .idExterno(1L)
        .tipoFuente(OrigenHecho.ESTATICA)
        .path("/api/estaticas/fuentes")
        .build();
            
        // ======= Guardamos la fuente =======
        FuenteOutputDTO fuenteResponse = restTemplate.postForObject(
            "http://localhost:" + port + "/api/agregacion/fuentes", 
            fuenteInput, 
            FuenteOutputDTO.class);

        assert fuenteResponse != null : "Error: fuente guardada es null";

        ColeccionInputDTO coleccionInput = ColeccionInputDTO.builder()
            .titulo("Colección de Prueba")
            .descripcion("Descripción de la colección de prueba")
            .criterioDePertenencia(filtros)
            .algoritmoConsenso(AlgoritmoConsenso.MAYORIA_SIMPLE)
            .fuentes(List.of(fuenteInput))
            .build();


        // ======= Creamos la coleccion =======
        ColeccionOutputDTO coleccionResponse = restTemplate.postForObject(
            "http://localhost:" + port + "/api/agregacion/colecciones", 
            coleccionInput, 
            ColeccionOutputDTO.class);

        // ======= Vamos a buscar la coleccion creada =======
        ColeccionOutputDTO coleccionOutPut = restTemplate.getForObject(
            "http://localhost:" + port + "/api/agregacion/colecciones" + "/" + 1, 
            ColeccionOutputDTO.class);

        if (coleccionResponse == null) {
            System.err.println("Error: coleccionResponse is null");
            System.err.println("URL called: http://localhost:" + port + "/api/agregacion/colecciones");
            System.err.println("ColeccionInput: " + coleccionInput);
            throw new AssertionError("Failed to create collection - response is null");
        }
        
        // System.err.println("Colección creada exitosamente: " + coleccionOutPut);
        // System.err.println("Colección creada con Algoritmo: " + coleccionOutPut.getNombreAlgoritmoConsenso());


        assert coleccionOutPut.getNombreAlgoritmoConsenso().equals("MAYORIA_SIMPLE");

        // ======= Agregamos una fuente =======
        ColeccionOutputDTO coleccionFinalResponse = restTemplate.postForObject(
            "http://localhost:" + port + "/api/agregacion/colecciones/" + 1 + "/fuentes", 
            fuenteInput, 
            ColeccionOutputDTO.class);

        if (coleccionFinalResponse == null) {
            System.err.println("Error: coleccionFinalResponse is null");
            System.err.println("URL called: http://localhost:" + port + "/api/agregacion/colecciones/" + coleccionResponse.getId() + "/fuentes");
            System.err.println("FuenteInput: " + fuenteInput);
            throw new AssertionError("Error al agregar fuente a la colección - la colección final es null");
        }
        
        if (coleccionFinalResponse.getFuentes() == null) {
            System.err.println("Error: coleccionFinalResponse.getFuentes() is null");
            System.err.println("ColeccionFinalResponse: " + coleccionFinalResponse);
            throw new AssertionError("Error al agregar fuente: La lista de fuentes de la colección es null");
        }
        
        if (coleccionFinalResponse.getFuentes().isEmpty()) {
            System.err.println("Error: coleccionFinalResponse.getFuentes() is empty");
            System.err.println("Expected at least one source, but got: " + coleccionFinalResponse.getFuentes().size());
            throw new AssertionError("Error al agregar fuente: La lista de fuentes de la colección está vacía");
        }

        System.out.println("Test passed! Collection created with " + coleccionFinalResponse.getFuentes());
        System.out.println("Test passed! Collection created with " + coleccionFinalResponse.getFuentes().size() + " sources");

    }


}

