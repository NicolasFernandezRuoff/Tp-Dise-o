import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import ar.edu.utn.frba.dds.metaMapa.aplicativo.AgregacionApplication;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.FuenteOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;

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


    @Test
    public void crearColeccion(){

        FiltrosDTO filtros = FiltrosDTO.builder()
            .categoria("INCENDIO")
            .build();
            
        FuenteInputDTO fuenteInput = FuenteInputDTO.builder()
                .idExterno(1L)
                .tipoFuente(OrigenHecho.ESTATICA)
                .path("/api/data")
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

