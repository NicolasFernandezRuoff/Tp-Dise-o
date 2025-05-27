package unitarios;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import ar.edu.utn.frba.dds.MetaMapa.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.service.impl.clients.DinamicaClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

public class EstaticaClientTest {
    private MockWebServer mockWebServer;
    private DinamicaClient client;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        String baseUrl = mockWebServer.url("/").toString();

        client = new DinamicaClient(null, "api-key-fake", baseUrl);
        client.setPATH_API("/api/v1/estaticas/hechos");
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
                  "origen": "ESTATICA",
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
        mockWebServer.enqueue(new MockResponse()
                .setBody(hechoJson)
                .addHeader("Content-Type", "application/json"));

        List<Hecho> hechos = client.obtenerHechosDeApi().block();

        // Verificamos que se haya parseado correctamente
        Assertions.assertNotNull(hechos);
        Assertions.assertEquals(1, hechos.size());
        Assertions.assertEquals("Incendio en el bosque", hechos.get(0).getTitulo());

    }
}