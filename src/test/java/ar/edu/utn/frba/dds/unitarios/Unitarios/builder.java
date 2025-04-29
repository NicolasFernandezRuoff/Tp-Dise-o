package ar.edu.utn.frba.dds.unitarios.Unitarios;

import ar.edu.utn.frba.dds.domain.hechos.Categoria;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import ar.edu.utn.frba.dds.domain.hechos.Ubicacion;
import ar.edu.utn.frba.dds.domain.personas.Contribuyente;
import ar.edu.utn.frba.dds.domain.solicitud.CambioDeEstado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class builder {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private LocalDate fechaAcontecimiento = LocalDate.parse("01/01/2000", formatter);
    private Categoria categoria;
    private Ubicacion ubicacion;

    @BeforeEach
    public void setUp() {
        categoria = new Categoria("Categoria");
        ubicacion = new Ubicacion("500","10");

    }

    @Test
    @DisplayName("prueba de buider de Hecho")
    public void crearHecho() {
        Hecho hecho1 = Hecho.builder()
                .titulo("un titulo")
                .descripcion("una descripcion")
                .categoria(categoria)
                .ubicacion(ubicacion)
                .fechaAcontecimiento(fechaAcontecimiento)
                .build();
        System.out.println("mostrando hecho1:");
        hecho1.mostrar();

        Hecho hechosinTitulo = Hecho.builder()
                .descripcion("una descripcion")
                .categoria(categoria)
                .ubicacion(ubicacion)
                .fechaAcontecimiento(fechaAcontecimiento)
                .build();

        System.out.println("mostrando hechosinTitulo:");
        hechosinTitulo.mostrar();
    }

    @Test
    @DisplayName("prueba de builder de Contribuyente")
    public void crearContribuyente() {
        Contribuyente contribuyenteNormal = Contribuyente.builder()
                .nombre("facu")
                .apellido("cahue")
                .fechaNacimiento(fechaAcontecimiento)
                .build();
        System.out.println("1");
        Contribuyente contribuyenteSinApellido = Contribuyente.builder()
                .nombre("facu")
                .fechaNacimiento(fechaAcontecimiento)
                .build();
        System.out.println("2");
        Contribuyente contribuyenteSinfecha = Contribuyente.builder()
                .nombre("facu")
                .apellido("cahue")
                .build();
        System.out.println("3");
        Contribuyente contribuyenteanonimo = Contribuyente.builder()
                .build();
        System.out.println("4");
        Contribuyente contribuyenteDestructor = Contribuyente.builder()
                .apellido("cahue")
                .fechaNacimiento(fechaAcontecimiento)
                .build();
        System.out.println("5");
    }

}
