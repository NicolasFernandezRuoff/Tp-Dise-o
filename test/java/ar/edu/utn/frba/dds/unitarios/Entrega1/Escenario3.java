package ar.edu.utn.frba.dds.unitarios.Entrega1;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.CampoObligatorioException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.CaracteresObligatoriosException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.dinamica.src.FuenteDinamica;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.*;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.personas.Administrador;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.personas.Contribuyente;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.solicitud.CambioDeEstado;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.solicitud.EstadoSolicitud;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.solicitud.SolicitudDeEliminacion;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Escenario3 {

    private Hecho hecho;
    private FuenteDinamica fuente;
    private Ubicacion ubicacion;
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private LocalDate fechaDeHecho;
    private Categoria categoria;
    private String motivoDeEliminacion;
    private SolicitudDeEliminacion solicitud1;
    private SolicitudDeEliminacion solicitud2;
    private Coleccion coleccionPrueba;
    private Administrador administrador;
    private Contribuyente contribuyente;
    

    @BeforeEach
    public void init()
    throws CampoObligatorioException, ObjetoNoNuloException
    {
        fechaDeHecho = LocalDate.parse("05/07/2005", formatter);
        administrador = new Administrador("Administrador", "Pepito", 0);
        contribuyente = Contribuyente.builder().nombre("facundito").apellido("contreras").fechaNacimiento(fechaDeHecho).build();
        ubicacion = new Ubicacion("-32.786098","-60.741543");
        categoria =new Categoria("Evento sanitario");
        fuente = new FuenteDinamica();
        hecho = Hecho.builder()
                .titulo("Brote de enfermedad contagiosa causa estragos en San Lorenzo, Santa Fe")
                .descripcion("Grave brote de enfermedad contagiosa ocurrió en las inmediaciones de San Lorenzo, Santa Fe. El incidente dejó varios heridos y daños materiales. Se ha declarado estado de emergencia en la región para facilitar la asistencia.")
                .ubicacion(ubicacion)
                .fechaAcontecimiento(fechaDeHecho)
                .categoria(categoria)
                .origen(OrigenHecho.DINAMICA)
                .build();

        fuente.agregarHecho(hecho);

        motivoDeEliminacion = "texto de prueba ";
        SolicitudDeEliminacion.setCaracteresMinimos(2); // Static para los test

         // Sin criterios asociado
        CriterioDePertenencia criterioDePertenencia = null;

        // Extra
        coleccionPrueba = new Coleccion("Coleccion Prueba", criterioDePertenencia, administrador); // Sin criterios asociodos
        coleccionPrueba.agregarFuente(fuente);

    }

    // Test 3: mostrar que se puede aceptar o rechazar la solicitud de eliminación de un hecho
    @Test
    @DisplayName("Como persona contribuyente, deseo poder solicitar la eliminación de un hecho")
    public void comoPersonaContribuyente()
    throws ObjetoNoNuloException, CaracteresObligatoriosException
    {
        solicitud1 = new SolicitudDeEliminacion(hecho, motivoDeEliminacion, contribuyente);
        solicitud1.agregarCambioDeEstado(CambioDeEstado.builder().estado(EstadoSolicitud.CANCELADO).build());
        System.out.println("Estado de solicitud1 es: " +  solicitud1.estadoReciente().getEstado());

        solicitud2 = new SolicitudDeEliminacion(hecho, motivoDeEliminacion, contribuyente);
        solicitud2.agregarCambioDeEstado(CambioDeEstado.builder().estado(EstadoSolicitud.ACEPTADO).build());
        solicitud2.getHecho().setEliminado(true);
        System.out.println("Estado de solicitud2 es: " +  solicitud2.estadoReciente().getEstado());

        // Prueba extra lo agrego a una coleccion y no deveria printearse
        System.out.println("Hechos Restantes (debe ser vacio)");
        coleccionPrueba.obtenerHechosDeFuente().forEach(hecho -> hecho.mostrar());
        Assertions.assertEquals(0, coleccionPrueba.obtenerHechosDeFuente().size());
    }
}