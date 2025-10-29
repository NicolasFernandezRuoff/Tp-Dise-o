package unitarios.normalizador.normalizacionService;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ubicacion.UbicacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.DateNormalizer;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.NormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch.CategorySearchService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.GeorefAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
/*
@ExtendWith(MockitoExtension.class)
class NormalizacionServiceTest {

    @Mock
    private DateNormalizer dateNormalizer;

    @Mock
    private CategorySearchService categorySearchService;

    @Mock
    private GeorefAdapter georefAdapter;

    @InjectMocks
    private NormalizacionService normalizacionService;

    private HechoInputDTO hechoInput;
    private Fuente fuente;
    private Categoria cat;
    private UbicacionInputDTO ubicacionInputMock;
    private LocalDateTime fechaOriginal;

    @BeforeEach
    void setUp() {
        fechaOriginal = LocalDateTime.of(2023, 5, 20, 10, 0);
        ubicacionInputMock = UbicacionInputDTO.builder()
                .lat("-34.6")
                .lon("-58.4")
                .calle("Av. Siempre Viva")
                .altura(742L)
                .build();

        hechoInput = HechoInputDTO.builder()
                .titulo("Título de prueba")
                .descripcion("Descripción de prueba")
                .categoria("Incidente vial")
                .ubicacion(ubicacionInputMock)
                .fechaAcontecimiento(fechaOriginal.toString())
                .fechaAlta(LocalDateTime.now())
                .idFuente(1L)
                .idHechoExterno(99L)
                .build();

        cat = new Categoria("Terremoto");

        fuente = new Fuente();
    }

    @Test
    void testNormalizacionServiceInitialization() {
        // Test básico de inicialización
        assertNotNull(normalizacionService);
        assertNotNull(hechoInput);
        assertNotNull(ubicacionInputMock);
        assertEquals("Título de prueba", hechoInput.getTitulo());
        assertEquals("Incidente vial", hechoInput.getCategoria());
        assertEquals("-34.6", hechoInput.getUbicacion().getLat());
        assertEquals("-58.4", hechoInput.getUbicacion().getLon());
    }


    @Test
    void testGeorefAdapterMock() {
        // Test básico del mock de GeorefAdapter
        assertNotNull(georefAdapter);
        
        // Verificamos que el mock funciona correctamente
        UbicacionInputDTO ubicacionTest = UbicacionInputDTO.builder()
                .lat("-34.6")
                .lon("-58.4")
                .calle("Av. Siempre Viva")
                .altura(742L)
                .build();
        
        Ubicacion ubicacionResultado = new Ubicacion();
        ubicacionResultado.setLatitud("-34.6");
        ubicacionResultado.setLongitud("-58.4");
        
        when(georefAdapter.locationNormalizer(any(UbicacionInputDTO.class)))
                .thenReturn(Mono.just(ubicacionResultado));
        
        Mono<Ubicacion> resultado = georefAdapter.locationNormalizer(ubicacionTest);
        Ubicacion ubicacion = resultado.block();
        
        assertNotNull(ubicacion);
        assertEquals("-34.6", ubicacion.getLatitud());
        assertEquals("-58.4", ubicacion.getLongitud());
    }
}


 */