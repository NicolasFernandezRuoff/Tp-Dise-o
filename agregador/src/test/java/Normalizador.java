import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;


public class Normalizador { //todo renombrar la clase a NormalizadorTest


    private GeorefAdapter georefAdapter;

    @BeforeEach
    void setUp() {
        GeorefProperty mockProps = Mockito.mock(GeorefProperty.class);
        Mockito.when(mockProps.getBaseUrl()).thenReturn("https://apis.datos.gob.ar/georef/api");
        Mockito.when(mockProps.getUrlUbicacion()).thenReturn("/ubicacion");
        georefAdapter = new GeorefAdapter(mockProps);
    }

    @Test
    @DisplayName("test de prueba")
    public void test() {
        String uno = "1";
        Assertions.assertEquals("1", uno);
    }
}
