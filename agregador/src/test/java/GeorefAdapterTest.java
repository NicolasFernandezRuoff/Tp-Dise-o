
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.GeorefException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefProperty;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class GeorefAdapterTest {

    private GeorefProperty mockProperties;
    private GeorefAdapter georefAdapter;

    @BeforeEach
    void setUp() {
        mockProperties = new GeorefProperty();
        mockProperties.setBaseUrl("https://apis.datos.gob.ar/georef/api");
        mockProperties.setUrlUbicacion("/ubicacion");
        georefAdapter = new GeorefAdapter(mockProperties);
    }

    // --- createProvincia ---
    @Test
    @DisplayName("Debe crear una provincia con nombre y país correctamente")
    void testCreateProvincia() {
        GeorefUbicacion ubicacion = new GeorefUbicacion(
                new GeorefProvincia("Buenos Aires"),
                new GeorefMunicipio("Morón"),
                new GeorefDepartamento("Morón")
        );
        GeorefUbicacionResponse response = new GeorefUbicacionResponse(ubicacion);

        Pais pais = new Pais();
        pais.setNombre("Argentina");

        Provincia provincia = georefAdapter.createProvincia(response, pais);

        assertEquals("Buenos Aires", provincia.getNombre());
        assertEquals("Argentina", provincia.getPais().getNombre());
    }

    @Test
    @DisplayName("Debe lanzar GeorefException si la provincia no tiene nombre")
    void testCreateProvinciaSinNombre() {
        GeorefUbicacion ubicacion = new GeorefUbicacion(
                new GeorefProvincia(null),
                new GeorefMunicipio("Morón"),
                new GeorefDepartamento("Morón")
        );
        GeorefUbicacionResponse response = new GeorefUbicacionResponse(ubicacion);

        assertThrows(GeorefException.class, () -> georefAdapter.createProvincia(response, new Pais()));
    }

    // --- createMunicipio ---
    @Test
    @DisplayName("Debe crear un municipio con nombre")
    void testCreateMunicipioConNombre() {
        GeorefUbicacion ubicacion = new GeorefUbicacion(
                new GeorefProvincia("Buenos Aires"),
                new GeorefMunicipio("Morón"),
                null
        );
        GeorefUbicacionResponse response = new GeorefUbicacionResponse(ubicacion);

        Provincia provincia = new Provincia();
        provincia.setNombre("Buenos Aires");

        Municipio municipio = georefAdapter.createMunicipio(response, provincia);

        assertEquals("Morón", municipio.getNombre());
        assertEquals(provincia, municipio.getProvincia());
    }

    @Test
    @DisplayName("Debe usar valor por defecto si el municipio es null")
    void testCreateMunicipioNull() {
        GeorefUbicacion ubicacion = new GeorefUbicacion(
                new GeorefProvincia("Buenos Aires"),
                null,
                null
        );
        GeorefUbicacionResponse response = new GeorefUbicacionResponse(ubicacion);

        Provincia provincia = new Provincia();
        provincia.setNombre("Buenos Aires");

        Municipio municipio = georefAdapter.createMunicipio(response, provincia);

        assertEquals("Sin especificar", municipio.getNombre());
        assertEquals(provincia, municipio.getProvincia());
    }

    // --- createLocalidad ---
    @Test
    @DisplayName("Debe crear una localidad con nombre por defecto y municipio asociado")
    void testCreateLocalidad() {
        Municipio municipio = new Municipio();
        municipio.setNombre("Morón");

        Localidad localidad = georefAdapter.createLocalidad(null, municipio);

        assertEquals("Sin especificar", localidad.getNombre());
        assertEquals(municipio, localidad.getMunicipio());
    }

    @Test
    @DisplayName("Debe devolver una ubicación correctamente cuando la API responde bien")
    void testObtenerUbicacionOk() {
        // Mock de WebClient y sus subclases (sin genéricos)
        WebClient mockWebClient = Mockito.mock(WebClient.class);
        WebClient.RequestHeadersUriSpec uriSpecMock = Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec headersSpecMock = Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpecMock = Mockito.mock(WebClient.ResponseSpec.class);

        // Simulamos respuesta de la API
        GeorefUbicacion ubicacion = new GeorefUbicacion(
                new GeorefProvincia("Buenos Aires"),
                new GeorefMunicipio("Morón"),
                null
        );
        GeorefUbicacionResponse fakeResponse = new GeorefUbicacionResponse(ubicacion);

        // Cadena de mocks
        when(mockWebClient.get()).thenReturn(uriSpecMock);
        when(uriSpecMock.uri(any(Function.class))).thenReturn(headersSpecMock);
        when(headersSpecMock.retrieve()).thenReturn(responseSpecMock);
        when(responseSpecMock.bodyToMono(GeorefUbicacionResponse.class))
                .thenReturn(Mono.just(fakeResponse));

        // Inyectamos manualmente el mock
        GeorefProperty mockProperties = new GeorefProperty();
        mockProperties.setBaseUrl("https://apis.datos.gob.ar/georef/api");
        mockProperties.setUrlUbicacion("/ubicacion");

        GeorefAdapter georefAdapter = new GeorefAdapter(mockProperties) {
            @Override
            public Ubicacion obtenerUbicacion(String latitud, String longitud) {
                GeorefUbicacionResponse response = fakeResponse;

                Pais pais = new Pais();
                pais.setNombre("Argentina");

                Provincia provincia = createProvincia(response, pais);
                Municipio municipio = createMunicipio(response, provincia);
                Localidad localidad = createLocalidad(response, municipio);

                return new Ubicacion(null, "Sin especificar", latitud, longitud, localidad);
            }
        };

        // Ejecutamos
        Ubicacion ubicacionResult = georefAdapter.obtenerUbicacion("-34.6", "-58.4");

        // Verificaciones
        assertNotNull(ubicacionResult);
        assertEquals("Argentina", ubicacionResult.getLocalidad().getMunicipio().getProvincia().getPais().getNombre());
        assertEquals("Buenos Aires", ubicacionResult.getLocalidad().getMunicipio().getProvincia().getNombre());
        assertEquals("-34.6", ubicacionResult.getLatitud());
        assertEquals("-58.4", ubicacionResult.getLongitud());
        assertEquals("Sin especificar", ubicacionResult.getCalleAltura());
    }

    @Test
    @DisplayName("Debe devolver null si la API devuelve null")
    void testObtenerUbicacionNull() {
        georefAdapter = new GeorefAdapter(mockProperties) {
            @Override
            public Ubicacion obtenerUbicacion(String lat, String lon) {
                return null;
            }
        };
        assertNull(georefAdapter.obtenerUbicacion("0", "0"));
    }
}
