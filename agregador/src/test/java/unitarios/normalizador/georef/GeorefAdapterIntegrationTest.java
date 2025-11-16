/*package unitarios.normalizador.georef;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.UbicacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.responseApiGeoRef.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IPaisRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefProperty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class GeorefAdapterIntegrationTest {
}
/*
}
/*
    @Test
    @DisplayName("Test de integración con mocks - simula respuesta de API GeoRef")
    void testGeorefAdapterWithMocks() {
        // Configuración
        GeorefProperty properties = new GeorefProperty();
        properties.setBaseUrl("https://apis.datos.gob.ar/georef/api");
        properties.setUrlUbicacion("/ubicacion");

        // Mocks de repositorios
        ILocalidadRepository localidadRepository = Mockito.mock(ILocalidadRepository.class);
        IProvinciaRepository provinciaRepository = Mockito.mock(IProvinciaRepository.class);
        IMunicipioRepository municipioRepository = Mockito.mock(IMunicipioRepository.class);
        IPaisRepository paisRepository = Mockito.mock(IPaisRepository.class);

        // Mock de respuesta de la API GeoRef
        Centroide centroide = new Centroide(-32.8551545, -60.697636);
        GeorefProvincia georefProvincia = new GeorefProvincia("Santa Fe", centroide);
        GeorefMunicipio georefMunicipio = new GeorefMunicipio("Rosario", centroide, georefProvincia);
        GeorefDepartamento georefDepartamento = new GeorefDepartamento("Rosario");
        
        GeorefUbicacion georefUbicacion = new GeorefUbicacion(georefProvincia, georefMunicipio, georefDepartamento);
        GeorefUbicacionResponse mockResponse = new GeorefUbicacionResponse(georefUbicacion);

        // Configurar mocks de repositorios para retornar entidades existentes
        Pais pais = Pais.builder().nombre("Argentina").build();
        Provincia provincia = Provincia.builder().nombre("Santa Fe").pais(pais).build();
        Municipio municipio = Municipio.builder().nombre("Rosario").provincia(provincia).build();
        Localidad localidad = Localidad.builder().nombre("Sin Localidad").municipio(municipio).build();

        when(paisRepository.findByNombre("Argentina")).thenReturn(Mono.just(pais));
        when(provinciaRepository.findByNombre("Santa Fe")).thenReturn(Mono.just(provincia));
        when(municipioRepository.findByNombreAndProvincia("Rosario", provincia)).thenReturn(Mono.just(municipio));
        when(localidadRepository.findByNombreAndMunicipio("Sin Localidad", municipio)).thenReturn(Mono.just(localidad));

        // Crear adapter con WebClient mockeado
        GeorefAdapter adapter = new GeorefAdapter(properties, localidadRepository, provinciaRepository, municipioRepository, paisRepository) {
            @Override
            public Mono<Ubicacion> locationNormalizer(UbicacionInputDTO ubicacion) {
                // Simular respuesta exitosa de la API
                return Mono.just(Ubicacion.builder()
                        .latitud(ubicacion.getLat())
                        .longitud(ubicacion.getLon())
                        .calleAltura("Sin especificar")
                        .localidad(localidad)
                        .build());
            }
        };

        // Coordenadas de prueba
        String latitud = "-32.8551545";
        String longitud = "-60.697636";

        UbicacionInputDTO ubicacionInput = UbicacionInputDTO.builder()
                .lat(latitud)
                .lon(longitud)
                .build();

        // Ejecutar test
        Mono<Ubicacion> ubicacionMono = adapter.locationNormalizer(ubicacionInput);
        Ubicacion ubicacionNormalizada = ubicacionMono.block();

        // Verificaciones
        assertNotNull(ubicacionNormalizada, "La ubicación no debería ser nula");
        assertNotNull(ubicacionNormalizada.getLocalidad(), "La localidad no debería ser nula");
        assertNotNull(ubicacionNormalizada.getLocalidad().getMunicipio(), "El municipio no debería ser nulo");
        assertNotNull(ubicacionNormalizada.getLocalidad().getMunicipio().getProvincia(), "La provincia no debería ser nula");

        // Validaciones esperadas
        assertEquals("Santa Fe", ubicacionNormalizada.getLocalidad().getMunicipio().getProvincia().getNombre());
        assertEquals("Argentina", ubicacionNormalizada.getLocalidad().getMunicipio().getProvincia().getPais().getNombre());
        assertEquals("-32.8551545", ubicacionNormalizada.getLatitud());
        assertEquals("-60.697636", ubicacionNormalizada.getLongitud());

        System.out.println("Provincia: " + ubicacionNormalizada.getLocalidad().getMunicipio().getProvincia().getNombre());
        System.out.println("Municipio: " + ubicacionNormalizada.getLocalidad().getMunicipio().getNombre());
        System.out.println("Lat: " + ubicacionNormalizada.getLatitud() + " Lon: " + ubicacionNormalizada.getLongitud());
    }
}
*/