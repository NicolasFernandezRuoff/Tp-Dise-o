package ar.edu.utn.frba.dds.unitarios.Unitarios;

import ar.edu.utn.frba.dds.metamapa.multimodel.domain.src.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.metamapa.multimodel.domain.src.hechos.Categoria;
import ar.edu.utn.frba.dds.metamapa.multimodel.domain.src.hechos.Hecho;
import ar.edu.utn.frba.dds.metamapa.multimodel.domain.src.hechos.Ubicacion;
import ar.edu.utn.frba.dds.metamapa.multimodel.domain.src.personas.Contribuyente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class builder {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private LocalDate fechaAcontecimiento = LocalDate.parse("01/01/2000", formatter);
    private Categoria categoria;
    private Ubicacion ubicacion;

    @BeforeEach
    public void setUp()
    throws ObjetoNoNuloException
    {
        categoria = new Categoria("Categoria");
        ubicacion = new Ubicacion("500","10");

    }

    @Test
    @DisplayName("prueba de buider de Hecho")
    public void crearHecho() {

        assertDoesNotThrow(() -> {Hecho.builder()
                .titulo("un titulo")
                .descripcion("una descripcion")
                .categoria(categoria)
                .ubicacion(ubicacion)
                .fechaAcontecimiento(fechaAcontecimiento)
                .build();});

        assertThrows(ObjetoNoNuloException.class, () -> {Hecho.builder()
                .descripcion("una descripcion")
                .categoria(categoria)
                .ubicacion(ubicacion)
                .fechaAcontecimiento(fechaAcontecimiento)
                .build();});

    }

    @Test
    @DisplayName("prueba de builder de Contribuyente")
    public void crearContribuyente() {
        assertDoesNotThrow(() -> {
            Contribuyente.builder()
                    .nombre("facu")
                    .apellido("cahue")
                    .fechaNacimiento(fechaAcontecimiento)
                    .build();
        });
        assertDoesNotThrow(() -> {
            Contribuyente.builder()
                    .nombre("facu")
                    .fechaNacimiento(fechaAcontecimiento)
                    .build();
        });
        assertDoesNotThrow(() -> {
            Contribuyente.builder()
                    .nombre("facu")
                    .apellido("cahue")
                    .build();
        });
        assertDoesNotThrow(() -> {
            Contribuyente.builder()
                    .build();
        });
        assertThrows(IllegalArgumentException.class, () -> {
            Contribuyente.builder()
                    .apellido("cahue")
                    .fechaNacimiento(fechaAcontecimiento)
                    .build();
        });
    }
}
