package unitarios;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.service.impl.clients.AbstractClient;
import ar.edu.utn.frba.dds.metaMapa.service.impl.clients.DinamicaClient;
import org.junit.jupiter.api.*;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;

import java.io.IOException;
import java.util.List;

public class DinamicaClientTest {

    private MockWebServer mockWebServer;
    private DinamicaClient client;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        String baseUrl = mockWebServer.url("/").toString(); // Básicamente, agrega la url donde corre el mockWebServer

        client = new DinamicaClient(null, "api-key-fake", baseUrl);
        client.setPATH_API("/api/v1/dinamicas/hechos");
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void testObtenerHechos() {
        String hechoJson = """
                [{
                  "titulo": "Incendio en el bosque",
                  "descripcion": "Se detectó un incendio forestal en la zona norte.",
                  "categoria": "DESASTRE_NATURAL",
                  "ubicacion": {
                    "latitud": -34.6037,
                    "longitud": -58.3816
                  },
                  "fechaAcontecimiento": "2025-05-22",
                  "fechaAlta": "2025-05-23T10:15:30",
                  "origen": "DINAMICA",
                  "idFuente": 12345,
                  "id": 67890,
                  "eliminado": false,
                  "multimedia": [
                    "https://example.com/foto1.jpg",
                    "https://example.com/video1.mp4"
                  ],
                  "etiquetas": [
                    "Amplio",
                    "Hermoso"
                  ]
                }]
                """;
        mockWebServer.enqueue(new MockResponse() // Simulamos una respuesta del servidor
                .setBody(hechoJson) // Dicha rta es el json de hecho
                .addHeader("Content-Type", "application/json"));

        List<Hecho> hechos = client.obtenerHechosDeApi().block(); // El block es meramente para no hacerlo asincrónico, ya que no tiene sentido

        // Verificamos que se haya parseado correctamente
        Assertions.assertNotNull(hechos);
        Assertions.assertEquals(1, hechos.size());
        Assertions.assertEquals("Incendio en el bosque", hechos.get(0).getTitulo());

    }
}