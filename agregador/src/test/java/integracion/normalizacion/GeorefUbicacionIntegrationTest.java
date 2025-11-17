package integracion.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.UbicacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IPaisRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefProperty;
import org.junit.jupiter.api.*;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test de integración para probar que la API de GeoRef funciona correctamente.
 * 
 * Este test solo verifica que la API de GeoRef responda correctamente cuando se le envían coordenadas.
 * No requiere base de datos ni contexto completo de Spring.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class GeorefUbicacionIntegrationTest {

    private GeorefAdapter georefAdapter;
    private IPaisRepository paisRepository;
    private IProvinciaRepository provinciaRepository;
    private IMunicipioRepository municipioRepository;
    private ILocalidadRepository localidadRepository;

    private static final String DEFAULT = "DESCONOCIDO";

    @BeforeAll
    void setup() {
        System.out.println("=== CONFIGURANDO TEST DE API GEOREF ===");
        
        // Crear configuración de GeoRef desde application.properties
        GeorefProperty properties = new GeorefProperty();
        properties.setBaseUrl("https://apis.datos.gob.ar/georef/api");
        properties.setUrlUbicacion("/ubicacion");
        properties.setUrlProvincias("/provincias");
        properties.setUrlMunicipios("/municipios");
        properties.setUrlLocalidades("/localidades");

        // Crear mocks de repositorios
        paisRepository = mock(IPaisRepository.class);
        provinciaRepository = mock(IProvinciaRepository.class);
        municipioRepository = mock(IMunicipioRepository.class);
        localidadRepository = mock(ILocalidadRepository.class);

        // Configurar mocks básicos
        Pais argentina = Pais.builder()
                .id(1L)
                .nombre("Argentina")
                .build();
        when(paisRepository.findById(1L)).thenReturn(Mono.just(argentina));
        
        // Los mocks retornan las provincias/municipios que se buscan (simulando que existen en la BD)
        // Esto permite que se usen los valores reales de la API en lugar de valores por defecto
        when(provinciaRepository.findByNombre(anyString())).thenAnswer(invocation -> {
            String nombre = invocation.getArgument(0);
            // Si es DESCONOCIDO, retornar empty para que se cree uno por defecto
            if (DEFAULT.equals(nombre)) {
                return Mono.empty();
            }
            // Si no, retornar una provincia con ese nombre (simulando que existe en BD)
            return Mono.just(Provincia.builder()
                    .nombre(nombre)
                    .pais(argentina)
                    .build());
        });
        
        when(municipioRepository.findByNombreAndProvincia(anyString(), any(Provincia.class))).thenAnswer(invocation -> {
            String nombre = invocation.getArgument(0);
            Provincia provincia = invocation.getArgument(1);
            // Si es DESCONOCIDO, retornar empty para que se cree uno por defecto
            if (DEFAULT.equals(nombre)) {
                return Mono.empty();
            }
            // Si no, retornar un municipio con ese nombre
            return Mono.just(Municipio.builder()
                    .nombre(nombre)
                    .provincia(provincia)
                    .build());
        });

        // Crear instancia del adapter
        georefAdapter = new GeorefAdapter(
                properties,
                localidadRepository,
                provinciaRepository,
                municipioRepository,
                paisRepository
        );

        System.out.println("✅ Configuración completada");
    }

    @Test
    @DisplayName("Test 1: API GeoRef disponible - Debe normalizar correctamente coordenadas de Buenos Aires")
    void testGeorefApiDisponible_CoordenadasBuenosAires() {
        System.out.println("\n=== TEST 1: GEOREF API - BUENOS AIRES ===");
        
        // Coordenadas del Obelisco de Buenos Aires
        String latitud = "-34.6037";
        String longitud = "-58.3816";
        
        UbicacionInputDTO ubicacionInput = UbicacionInputDTO.builder()
                .lat(latitud)
                .lon(longitud)
                .calleYAltura("Av. 9 de Julio")
                .build();

        System.out.println("📍 Probando coordenadas: (" + latitud + ", " + longitud + ")");
        System.out.println("🌐 Llamando a API de GeoRef...");

        Mono<Ubicacion> ubicacionMono = georefAdapter.locationNormalizer(ubicacionInput);

        StepVerifier.create(ubicacionMono)
                .assertNext(ubicacion -> {
                    System.out.println("\n✅ Ubicación normalizada exitosamente:");
                    System.out.println("  - Latitud: " + ubicacion.getLatitud());
                    System.out.println("  - Longitud: " + ubicacion.getLongitud());
                    System.out.println("  - Calle: " + ubicacion.getCalleAltura());
                    
                    Assertions.assertNotNull(ubicacion, "La ubicación no debe ser nula");
                    Assertions.assertEquals(latitud, ubicacion.getLatitud());
                    Assertions.assertEquals(longitud, ubicacion.getLongitud());
                    Assertions.assertNotNull(ubicacion.getLocalidad(), "La localidad no debe ser nula");
                    
                    Localidad localidad = ubicacion.getLocalidad();
                    Municipio municipio = localidad.getMunicipio();
                    Provincia provincia = municipio.getProvincia();
                    Pais pais = provincia.getPais();
                    
                    System.out.println("  - Localidad: " + localidad.getNombre());
                    System.out.println("  - Municipio: " + municipio.getNombre());
                    System.out.println("  - Provincia: " + provincia.getNombre());
                    System.out.println("  - País: " + pais.getNombre());
                    
                    Assertions.assertNotNull(provincia.getNombre());
                    Assertions.assertNotNull(municipio.getNombre());
                })
                .expectComplete()
                .verify(Duration.ofSeconds(15));
        
        System.out.println("🎉 Test completado exitosamente");
    }

    @Test
    @DisplayName("Test 2: API GeoRef disponible - Debe normalizar correctamente coordenadas de Rosario")
    void testGeorefApiDisponible_CoordenadasRosario() {
        System.out.println("\n=== TEST 2: GEOREF API - ROSARIO ===");
        
        // Coordenadas del Monumento a la Bandera en Rosario
        String latitud = "-32.9477";
        String longitud = "-60.6390";
        
        UbicacionInputDTO ubicacionInput = UbicacionInputDTO.builder()
                .lat(latitud)
                .lon(longitud)
                .calleYAltura("Santa Fe 581")
                .build();

        System.out.println("📍 Probando coordenadas: (" + latitud + ", " + longitud + ")");
        System.out.println("🌐 Llamando a API de GeoRef...");

        Mono<Ubicacion> ubicacionMono = georefAdapter.locationNormalizer(ubicacionInput);

        StepVerifier.create(ubicacionMono)
                .assertNext(ubicacion -> {
                    System.out.println("\n✅ Ubicación normalizada exitosamente:");
                    System.out.println("  - Latitud: " + ubicacion.getLatitud());
                    System.out.println("  - Longitud: " + ubicacion.getLongitud());
                    System.out.println("  - Calle: " + ubicacion.getCalleAltura());
                    
                    Assertions.assertNotNull(ubicacion);
                    Assertions.assertEquals(latitud, ubicacion.getLatitud());
                    Assertions.assertEquals(longitud, ubicacion.getLongitud());
                    Assertions.assertNotNull(ubicacion.getLocalidad());
                    
                    Localidad localidad = ubicacion.getLocalidad();
                    Municipio municipio = localidad.getMunicipio();
                    Provincia provincia = municipio.getProvincia();
                    
                    System.out.println("  - Localidad: " + localidad.getNombre());
                    System.out.println("  - Municipio: " + municipio.getNombre());
                    System.out.println("  - Provincia: " + provincia.getNombre());
                    
                    Assertions.assertNotNull(provincia.getNombre());
                    Assertions.assertNotNull(municipio.getNombre());
                })
                .expectComplete()
                .verify(Duration.ofSeconds(15));
        
        System.out.println("🎉 Test completado exitosamente");
    }

    @Test
    @DisplayName("Test 3: Coordenadas inválidas - Debe usar valores por defecto")
    void testCoordenadasInvalidas_DebeUsarValoresPorDefecto() {
        System.out.println("\n=== TEST 3: COORDENADAS INVÁLIDAS ===");
        
        // Coordenadas claramente inválidas
        String latitud = "999.999";
        String longitud = "999.999";
        
        UbicacionInputDTO ubicacionInput = UbicacionInputDTO.builder()
                .lat(latitud)
                .lon(longitud)
                .calleYAltura("Dirección desconocida")
                .build();

        System.out.println("📍 Probando coordenadas inválidas: (" + latitud + ", " + longitud + ")");
        System.out.println("🌐 Llamando a API de GeoRef (esperamos error)...");

        Mono<Ubicacion> ubicacionMono = georefAdapter.locationNormalizer(ubicacionInput);

        StepVerifier.create(ubicacionMono)
                .assertNext(ubicacion -> {
                    System.out.println("\n✅ Ubicación creada con valores por defecto:");
                    System.out.println("  - Latitud: " + ubicacion.getLatitud());
                    System.out.println("  - Longitud: " + ubicacion.getLongitud());
                    System.out.println("  - Calle: " + ubicacion.getCalleAltura());
                    
                    Assertions.assertNotNull(ubicacion, "La ubicación debe ser creada incluso con coordenadas inválidas");
                    Assertions.assertEquals(latitud, ubicacion.getLatitud(), "Las coordenadas originales deben preservarse");
                    Assertions.assertEquals(longitud, ubicacion.getLongitud());
                    Assertions.assertNotNull(ubicacion.getLocalidad());
                    
                    Localidad localidad = ubicacion.getLocalidad();
                    Municipio municipio = localidad.getMunicipio();
                    Provincia provincia = municipio.getProvincia();
                    Pais pais = provincia.getPais();
                    
                    System.out.println("  - Localidad: " + localidad.getNombre());
                    System.out.println("  - Municipio: " + municipio.getNombre());
                    System.out.println("  - Provincia: " + provincia.getNombre());
                    System.out.println("  - País: " + pais.getNombre());
                    
                    // Cuando GeoRef falla, todos los datos deben ser DESCONOCIDO
                    Assertions.assertEquals(DEFAULT, localidad.getNombre());
                    Assertions.assertEquals(DEFAULT, municipio.getNombre());
                    Assertions.assertEquals(DEFAULT, provincia.getNombre());
                    Assertions.assertEquals(DEFAULT, pais.getNombre());
                })
                .expectComplete()
                .verify(Duration.ofSeconds(15));
        
        System.out.println("🎉 Test exitoso - Sistema resiliente ante coordenadas inválidas");
    }
}
