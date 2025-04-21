package ar.edu.utn.frba.dds.unitarios;

import ar.edu.utn.frba.dds.domain.criterioDePertenencia.CriterioCategoria;
import ar.edu.utn.frba.dds.domain.criterioDePertenencia.CriterioFechaAcontecimiento;
import ar.edu.utn.frba.dds.domain.criterioDePertenencia.CriterioTitulo;
import ar.edu.utn.frba.dds.domain.fuentes.FuenteEstatica;
import ar.edu.utn.frba.dds.domain.hechos.Categoria;
import ar.edu.utn.frba.dds.domain.hechos.Coleccion;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import ar.edu.utn.frba.dds.domain.personas.Administrador;
import org.junit.jupiter.api.*;

import java.net.URISyntaxException;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Escenario1 {
    //Fuente
    private FuenteEstatica fuente;

    //Hechos
    private Hecho hecho1;
    private Hecho hecho2;
    private Hecho hecho3;
    private Hecho hecho4;
    private Hecho hecho5;

    //Colecciones
    private Coleccion coleccionPrueba;


    //Fechas
    // Formato dia / mes / año
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private LocalDate fechaInicial = LocalDate.parse("01/01/2000", formatter);
    private LocalDate fechaFinal = LocalDate.parse("01/01/2010", formatter);

    // Criterios
    private CriterioFechaAcontecimiento criteioFechaAcontecimiento;
    private CriterioCategoria criterioCategoria;
    private CriterioCategoria filtroCategoria;
    private CriterioTitulo filtroDeTitulo;


    //categoria 
    private Categoria categoriaPrueba;
    private Categoria categoriaFiltro;

    //Administrador
    private Administrador administrador;


    @BeforeEach
    public void setUp() throws URISyntaxException {

        // Escenario 1.1
        fuente = new FuenteEstatica();

        String path = "src\\main\\resources\\csv\\Escenario1.csv";
        fuente.agregarDataset(path);

        coleccionPrueba = new Coleccion("Coleccion Prueba", "Esto es una prueba"); // Sin criterios asociodos
        coleccionPrueba.setFuente(fuente);

        // Escenario 1.2
        criteioFechaAcontecimiento = new CriterioFechaAcontecimiento(fechaInicial, fechaFinal);

        categoriaPrueba = new Categoria("Caída de aeronave");
        criterioCategoria = new CriterioCategoria(categoriaPrueba);

        // Escenario 1.3
        categoriaFiltro = new Categoria("Caída de Aeronave");
        filtroCategoria = new CriterioCategoria(categoriaFiltro);

        // Escenario 1.4
        filtroDeTitulo = new CriterioTitulo("Caída de aeronave impacta en Olavarría");



    }

    // Test Escenario 1
    @Test
    @DisplayName("Como persona administradora, deseo crear una colección.")
    public void comoPersonaAdministradora() {
        Assertions.assertEquals(coleccionPrueba.obtenerHechosDeFuente().size(), 5);
    }

    // Test Escenario 1.2
    @Test
    @DisplayName("Deseo agrega criterios de pertenencia.")
    public void criterioDePertenencia() {
        coleccionPrueba.agregarCriterioDePertenencia(criteioFechaAcontecimiento);
        coleccionPrueba.obtenerHechosDeFuente().forEach(hecho -> hecho.mostrar()); // 3
        Assertions.assertEquals(coleccionPrueba.obtenerHechosDeFuente().size(), 3);

        System.out.println("-------------------------------------------------------------------------");

        coleccionPrueba.agregarCriterioDePertenencia(criterioCategoria);
        coleccionPrueba.obtenerHechosDeFuente().forEach(hecho -> hecho.mostrar()); // 2
        Assertions.assertEquals(coleccionPrueba.obtenerHechosDeFuente().size(), 2);
    }

    // Test Escenario 1.3
    @Test
    @DisplayName("Deseo aplicar filtros por visualizador")
    public void aplicarFiltros() {
        coleccionPrueba.filtrarHechosPor(filtroCategoria).forEach(hecho -> hecho.mostrar()); // No muestra nada es correcto
    }

    // Test Escenario 1.4
    @Test
    @DisplayName("Deseo aplicar Etiquetas")
    public void aplicarEtiquetas() {
        final Hecho hecho = coleccionPrueba.filtrarHechosPor(filtroDeTitulo).get(0);
        administrador = new Administrador("Administrador");
        administrador.etiquetarHecho(hecho, "Olavarría");
        administrador.etiquetarHecho(hecho, "Grave");
        hecho.mostrar();
        Assertions.assertEquals("Olavarría", hecho.getEtiquetas().get(0));
        Assertions.assertEquals("Grave", hecho.getEtiquetas().get(1));
    }
}