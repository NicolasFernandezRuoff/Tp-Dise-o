import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefProperty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GeorefAdapterIntegrationTest {

    @Test
    @DisplayName("ESTE TEST LE PEGA DIRECTAMENTE A LA API DE GEOREF, CUIDADO!!!!!")
    void testGeorefApiReal() {
        // Configuración real
        GeorefProperty properties = new GeorefProperty();
        properties.setBaseUrl("https://apis.datos.gob.ar/georef/api");
        properties.setUrlUbicacion("/ubicacion");

        // Adaptador real (sin mocks)
        GeorefAdapter adapter = new GeorefAdapter(properties);

        // Coordenadas reales de la respuesta esperada
        String latitud = "-32.8551545";
        String longitud = "-60.697636";

        // Llamada real a la API
        Ubicacion ubicacion = adapter.obtenerUbicacion(latitud, longitud);

        // Verificaciones
        assertNotNull(ubicacion, "La ubicación no debería ser nula");
        assertNotNull(ubicacion.getLocalidad(), "La localidad no debería ser nula");
        assertNotNull(ubicacion.getLocalidad().getMunicipio(), "El municipio no debería ser nulo");
        assertNotNull(ubicacion.getLocalidad().getMunicipio().getProvincia(), "La provincia no debería ser nula");

        // Validaciones esperadas según la API pública
        assertEquals("Santa Fe", ubicacion.getLocalidad().getMunicipio().getProvincia().getNombre());
        assertEquals("Argentina", ubicacion.getLocalidad().getMunicipio().getProvincia().getPais().getNombre());
        assertEquals("-32.8551545", ubicacion.getLatitud());
        assertEquals("-60.697636", ubicacion.getLongitud());

        System.out.println("Provincia: " + ubicacion.getLocalidad().getMunicipio().getProvincia().getNombre());
        System.out.println("Municipio: " + ubicacion.getLocalidad().getMunicipio().getNombre());
        System.out.println("Lat: " + ubicacion.getLatitud() + " Lon: " + ubicacion.getLongitud());
    }
}
