package ar.edu.utn.frba.dds.unitarios;

import ar.edu.utn.frba.dds.domain.fuentes.FuenteDinamica;
import ar.edu.utn.frba.dds.domain.hechos.*;
import ar.edu.utn.frba.dds.domain.personas.Administrador;
import ar.edu.utn.frba.dds.domain.solicitud.SolicitudDeEliminacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Escenario3 {

    // Hecho
    private Hecho hecho;

    //Fuentes
    private FuenteDinamica fuente;

    //Ubuciacion
    private Ubicacion ubicacion;

    //Fecha
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private LocalDate fechaDeHecho;

    //Categoria
    private Categoria categoria;

    //Texo
    private String texto;

    //solicitud
    private SolicitudDeEliminacion solicitud;

    // Administrador
    private Administrador administrador;

    @BeforeEach
    public void init() {

        ubicacion = new Ubicacion("-32.786098","-60.741543");
        fechaDeHecho = LocalDate.parse("05/07/2005", formatter);
        categoria =new Categoria("Evento sanitario");
        hecho = new Hecho("Brote de enfermedad contagiosa causa estragos en San Lorenzo, Santa Fe",
                "Grave brote de enfermedad contagiosa ocurrió en las inmediaciones de San Lorenzo, Santa Fe. El incidente dejó varios heridos y daños materiales. Se ha declarado estado de emergencia en la región para facilitar la asistencia.",
                ubicacion,
                fechaDeHecho,
                categoria,
                OrigenHecho.CARGA_MANUAL);
    }
    @Test
    @DisplayName("Como persona contribuyente, deseo poder solicitar la eliminación de un hecho")
    public void comoPersonaContribuyente() {
        solicitud = new SolicitudDeEliminacion(hecho, texto);
        administrador = new Administrador("Administrador");

    }

}
