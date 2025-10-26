package unitarios.normalizador.normalizacionService;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.*;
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
    private Ubicacion ubicacionMock;
    private LocalDateTime fechaOriginal;

    @BeforeEach
    void setUp() {
        fechaOriginal = LocalDateTime.of(2023, 5, 20, 10, 0);
        ubicacionMock = new Ubicacion();
        ubicacionMock.setCalleAltura("Av. Siempre Viva 742");

        hechoInput = HechoInputDTO.builder()
                .titulo("Título de prueba")
                .descripcion("Descripción de prueba")
                .categoria("Incidente vial")
                .ubicacion(ubicacionMock)
                .fechaAcontecimiento(fechaOriginal)
                .fechaAlta(LocalDateTime.now())
                .idFuente(1L)
                .idHechoExterno(99L)
                .build();

        cat = new Categoria("Terremoto");

        fuente = new Fuente();
    }

    @Test
    void normalizar_deberiaNormalizarCategoriaUbicacionYFecha() {
        // Arrange
        CategoriaInputDTO categoriaOutput = CategoriaInputDTO.builder()
                .id(1L)
                .categoria("Terremoto destructivo")
                .build();

        Ubicacion ubicacionNormalizada = new Ubicacion();
        ubicacionNormalizada.setCalleAltura("Av. Siempre Viva 742 - Normalizada");
        LocalDateTime fechaNormalizada = LocalDateTime.of(2023, 5, 21, 12, 0);

        when(categorySearchService.searchCategory(anyString())).thenReturn(Mono.just(categoriaOutput));
        when(georefAdapter.locationNormalizer(any(Ubicacion.class))).thenReturn(Mono.just(ubicacionNormalizada));
        when(dateNormalizer.normalizeDateTime(any(String.class))).thenReturn(fechaNormalizada);

        // Act
        Mono<Hecho> resultadoMono = normalizacionService.normalizar(hechoInput, fuente, cat);

        // Assert
        StepVerifier.create(resultadoMono)
                .assertNext(hecho -> {
                    verify(categorySearchService, times(1)).searchCategory("Terremoto");
                    verify(georefAdapter, times(1)).locationNormalizer(hechoInput.getUbicacion());
                    verify(dateNormalizer, times(1)).normalizeDateTime(hechoInput.getFechaAcontecimiento().toString());

                    assert hecho.getCategoria() != null;
                    assert hecho.getUbicacion() != null;
                    assert hecho.getUbicacion().getCalleAltura().equals("Av. Siempre Viva 742 - Normalizada");
                    assert hecho.getFechaAcontecimiento().equals(fechaNormalizada);
                })
                .verifyComplete();
    }


    @Test
    void normalizarUbicacion() {
        // ---------- ARRANGE ----------
        Ubicacion ubicacionEntrada = new Ubicacion();
        ubicacionEntrada.setLatitud("-34.6037");
        ubicacionEntrada.setLongitud("-58.3816");

        Pais pais = new Pais();
        pais.setNombre("Argentina");

        Provincia provincia = new Provincia();
        provincia.setNombre("Buenos Aires");
        provincia.setPais(pais);

        Municipio municipio = new Municipio();
        municipio.setNombre("CABA");
        municipio.setProvincia(provincia);

        Localidad localidad = new Localidad();
        localidad.setNombre("San Nicolás");
        localidad.setMunicipio(municipio);

        Ubicacion ubicacionNormalizada = new Ubicacion();
        ubicacionNormalizada.setLatitud("-34.6037");
        ubicacionNormalizada.setLongitud("-58.3816");
        ubicacionNormalizada.setLocalidad(localidad);

        when(georefAdapter.locationNormalizer(any(Ubicacion.class)))
                .thenReturn(Mono.just(ubicacionNormalizada));

        // ---------- ACT ----------
        Mono<Ubicacion> resultadoMono = georefAdapter.locationNormalizer(ubicacionEntrada);

        // ---------- ASSERT ----------
        StepVerifier.create(resultadoMono)
                .assertNext(ubicacion -> {
                    // Coordenadas
                    assert ubicacion.getLatitud().equals("-34.6037");
                    assert ubicacion.getLongitud().equals("-58.3816");

                    // Localidad
                    assert ubicacion.getLocalidad() != null;
                    assert ubicacion.getLocalidad().getNombre().equals("San Nicolás");

                    // Municipio
                    assert ubicacion.getLocalidad().getMunicipio() != null;
                    assert ubicacion.getLocalidad().getMunicipio().getNombre().equals("CABA");

                    // Provincia
                    assert ubicacion.getLocalidad().getMunicipio().getProvincia() != null;
                    assert ubicacion.getLocalidad().getMunicipio().getProvincia().getNombre().equals("Buenos Aires");

                    // País
                    assert ubicacion.getLocalidad().getMunicipio().getProvincia().getPais() != null;
                    assert ubicacion.getLocalidad().getMunicipio().getProvincia().getPais().getNombre().equals("Argentina");
                })
                .verifyComplete();
    }

    @Test
    void normalizar_sinCategoria_noDeberiaLlamarAlServicioDeCategorias() {
        // Arrange
        hechoInput = HechoInputDTO.builder()
                .titulo("Sin categoría")
                .descripcion("Descripción")
                .categoria(null)
                .ubicacion(ubicacionMock)
                .fechaAcontecimiento(fechaOriginal)
                .fechaAlta(LocalDateTime.now())
                .idFuente(1L)
                .idHechoExterno(100L)
                .build();

        when(georefAdapter.locationNormalizer(any(Ubicacion.class))).thenReturn(Mono.just(ubicacionMock));
        when(dateNormalizer.normalizeDateTime(any(String.class))).thenReturn(fechaOriginal);

        // Act
        Mono<Hecho> resultadoMono = normalizacionService.normalizar(hechoInput, fuente, cat);

        // Assert
        StepVerifier.create(resultadoMono)
                .assertNext(hecho -> {
                    verify(categorySearchService, never()).searchCategory(any());
                    verify(georefAdapter, times(1)).locationNormalizer(hechoInput.getUbicacion());
                    verify(dateNormalizer, times(1)).normalizeDateTime(hechoInput.getFechaAcontecimiento().toString());
                    assert hecho.getCategoria() == null;
                })
                .verifyComplete();
    }

    @Test
    void normalizar_sinUbicacion_noDeberiaLlamarAlGeorefAdapter() {
        // Arrange
        hechoInput = HechoInputDTO.builder()
                .titulo("Sin ubicación")
                .descripcion("Descripción")
                .categoria("Robo")
                .ubicacion(null)
                .fechaAcontecimiento(fechaOriginal)
                .fechaAlta(LocalDateTime.now())
                .idFuente(1L)
                .idHechoExterno(101L)
                .build();

        CategoriaOutputDTO categoriaOutput = CategoriaOutputDTO.builder()
                .id(2L)
                .categoria("Robo")
                .build();



        // when(categorySearchService.searchCategory("Robo")).thenReturn(Mono.just(categoriaOutput));
        when(dateNormalizer.normalizeDateTime(any(String.class))).thenReturn(fechaOriginal);

        // Act
        Mono<Hecho> resultadoMono = normalizacionService.normalizar(hechoInput, fuente, cat);

        // Assert
        StepVerifier.create(resultadoMono)
                .assertNext(hecho -> {
                    verify(georefAdapter, never()).locationNormalizer(any());
                    verify(dateNormalizer, times(1)).normalizeDateTime(hechoInput.getFechaAcontecimiento().toString());
                    assert hecho.getUbicacion() == null;
                })
                .verifyComplete();
    }
}


 */