package unitarios.normalizador.georef;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.UbicacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefProperty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;

public class GeorefAdapterIntegrationTest {

    @Test
    @DisplayName("ESTE TEST LE PEGA DIRECTAMENTE A LA API DE GEOREF, CUIDADO!!!!!")
    void testGeorefApiReal() {
        // Configuración real
        GeorefProperty properties = new GeorefProperty();
        properties.setBaseUrl("https://apis.datos.gob.ar/georef/api");
        properties.setUrlUbicacion("/ubicacion");

        // Adaptador real (sin mocks) - Necesitamos crear mocks para los repositorios
        ILocalidadRepository localidadRepository = org.mockito.Mockito.mock(ILocalidadRepository.class);
        IProvinciaRepository provinciaRepository = org.mockito.Mockito.mock(IProvinciaRepository.class);
        IMunicipioRepository municipioRepository = org.mockito.Mockito.mock(IMunicipioRepository.class);
        
        GeorefAdapter adapter = new GeorefAdapter(properties, localidadRepository, provinciaRepository, municipioRepository);

        // Coordenadas reales de la respuesta esperada
        String latitud = "-32.8551545";
        String longitud = "-60.697636";

        UbicacionInputDTO ubicacionInput = UbicacionInputDTO.builder()
                .lat(latitud)
                .lon(longitud)
                .build();

        // Llamada real a la API — ahora devuelve Mono<Ubicacion>
        Mono<Ubicacion> ubicacionMono = adapter.locationNormalizer(ubicacionInput);

        // Bloqueamos para obtener el resultado (solo en test)
        Ubicacion ubicacionNormalizada = ubicacionMono.block();

        // Verificaciones
        assertNotNull(ubicacionNormalizada, "La ubicación no debería ser nula");
        assertNotNull(ubicacionNormalizada.getLocalidad(), "La localidad no debería ser nula");
        assertNotNull(ubicacionNormalizada.getLocalidad().getMunicipio(), "El municipio no debería ser nulo");
        assertNotNull(ubicacionNormalizada.getLocalidad().getMunicipio().getProvincia(), "La provincia no debería ser nula");

        // Validaciones esperadas según la API pública
        assertEquals("Santa Fe", ubicacionNormalizada.getLocalidad().getMunicipio().getProvincia().getNombre());
        assertEquals("Argentina", ubicacionNormalizada.getLocalidad().getMunicipio().getProvincia().getPais().getNombre());
        assertEquals("-32.8551545", ubicacionNormalizada.getLatitud());
        assertEquals("-60.697636", ubicacionNormalizada.getLongitud());

        System.out.println("Provincia: " + ubicacionNormalizada.getLocalidad().getMunicipio().getProvincia().getNombre());
        System.out.println("Municipio: " + ubicacionNormalizada.getLocalidad().getMunicipio().getNombre());
        System.out.println("Lat: " + ubicacionNormalizada.getLatitud() + " Lon: " + ubicacionNormalizada.getLongitud());
    }
}
