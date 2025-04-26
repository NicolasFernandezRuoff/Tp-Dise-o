package ar.edu.utn.frba.dds.unitarios;

import ar.edu.utn.frba.dds.domain.criterioDePertenencia.CriterioCategoria;
import ar.edu.utn.frba.dds.domain.criterioDePertenencia.CriterioFechaAcontecimiento;
import ar.edu.utn.frba.dds.domain.criterioDePertenencia.CriterioTitulo;
import ar.edu.utn.frba.dds.domain.criterioDePertenencia.GrupoDeCriterios;
import ar.edu.utn.frba.dds.domain.fuentes.FuenteEstatica;
import ar.edu.utn.frba.dds.domain.hechos.Categoria;
import ar.edu.utn.frba.dds.domain.hechos.Coleccion;
import ar.edu.utn.frba.dds.domain.hechos.Etiqueta;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import ar.edu.utn.frba.dds.domain.personas.Administrador;
import org.junit.jupiter.api.*;
import java.net.URISyntaxException;
import java.security.Guard;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Escenario1 {
    private FuenteEstatica fuente;

    private Coleccion coleccionPrueba;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private LocalDate fechaInicial = LocalDate.parse("01/01/2000", formatter);
    private LocalDate fechaFinal = LocalDate.parse("01/01/2010", formatter);

    private CriterioFechaAcontecimiento criteioFechaAcontecimiento;
    private CriterioCategoria criterioCategoria;
    private CriterioCategoria filtroCategoria;
    private CriterioTitulo filtroDeTitulo;

    private Categoria categoriaPrueba;
    private Categoria categoriaFiltro;

    private Etiqueta etiquetaOlavarria;
    private Etiqueta etiquetaGrave;

    private Administrador administrador;

    private GrupoDeCriterios grupoDeCriterios;

    @BeforeEach
    public void setUp() throws URISyntaxException {

        // Escenario 1.1


        String path = "src\\main\\resources\\csv\\Escenario1.csv";
        fuente = new FuenteEstatica(path);

        administrador = new Administrador("Administrador", "Pepito", 0);

        grupoDeCriterios = new GrupoDeCriterios("Grupo Prueba");

        coleccionPrueba = new Coleccion("Coleccion Prueba", grupoDeCriterios , administrador);
        coleccionPrueba.agregarFuente(fuente);

        // Escenario 1.2
        criteioFechaAcontecimiento = new CriterioFechaAcontecimiento(fechaInicial, fechaFinal);

        categoriaPrueba = new Categoria("Caída de aeronave");
        criterioCategoria = new CriterioCategoria(categoriaPrueba);

        // Escenario 1.3
        categoriaFiltro = new Categoria("Caída de Aeronave");
        filtroCategoria = new CriterioCategoria(categoriaFiltro);

        // Escenario 1.4
        filtroDeTitulo = new CriterioTitulo("Caída de aeronave impacta en Olavarría");
        etiquetaOlavarria = new Etiqueta("Olavarría");
        etiquetaGrave = new Etiqueta("Grave");
    }

    // Test Escenario 1
    @Test
    @DisplayName("Como persona administradora, deseo crear una colección.")
    public void comoPersonaAdministradora() {
        Assertions.assertEquals(5, coleccionPrueba.obtenerHechosDeFuente().size());
    }

    // Test Escenario 1.2
    @Test
    @DisplayName("Deseo agrega criterios de pertenencia.")
    public void criterioDePertenencia() {
        grupoDeCriterios.agregarCriterioDePertenencia(criteioFechaAcontecimiento);
        coleccionPrueba.obtenerHechosDeFuente().forEach(hecho -> hecho.mostrar()); // 3
        Assertions.assertEquals(3, coleccionPrueba.obtenerHechosDeFuente().size());

        System.out.println("-------------------------------------------------------------------------");

        grupoDeCriterios.agregarCriterioDePertenencia(criterioCategoria);
        coleccionPrueba.obtenerHechosDeFuente().forEach(hecho -> hecho.mostrar()); // 2
        Assertions.assertEquals(2, coleccionPrueba.obtenerHechosDeFuente().size());
    }

    // Test Escenario 1.3
    @Test
    @DisplayName("Deseo aplicar filtros por visualizador")
    public void aplicarFiltros() {
        coleccionPrueba.filtrarHechosPor(filtroCategoria).forEach(hecho -> hecho.mostrar());
        Assertions.assertEquals(0, coleccionPrueba.filtrarHechosPor(filtroCategoria).size());
    }

    // Test Escenario 1.4
    @Test
    @DisplayName("Deseo aplicar Etiquetas")
    public void aplicarEtiquetas() {
        Hecho hecho = coleccionPrueba.filtrarHechosPor(filtroDeTitulo).get(0);
        hecho.agregarEtiqueta(etiquetaOlavarria);
        hecho.agregarEtiqueta(etiquetaGrave);

        Assertions.assertEquals(etiquetaOlavarria, hecho.getEtiquetas().get(0));
        Assertions.assertEquals(etiquetaGrave, hecho.getEtiquetas().get(1));
    }
}