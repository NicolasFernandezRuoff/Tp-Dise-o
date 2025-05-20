package ar.edu.utn.frba.dds.unitarios.Entrega1;


import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.criterioDePertenencia.*;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.CampoObligatorioException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.estatica.src.FuenteEstatica;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.estatica.src.Lector.LectorArchivoStrategy;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.estatica.src.Lector.LectorCsvStrategy;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Categoria;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Coleccion;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Etiqueta;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.hechos.Hecho;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.personas.Administrador;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


public class Escenario1 {
    private FuenteEstatica fuente;

    private Coleccion coleccionPrueba;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private LocalDate fechaInicial = LocalDate.parse("01/01/2000", formatter);
    private LocalDate fechaFinal = LocalDate.parse("01/01/2010", formatter);

    private CriterioFechaAcontecimiento criterioFechaAcontecimiento;
    private CriterioCategoria criterioCategoria;
    private CriterioCategoria filtroCategoria;
    private CriterioTitulo filtroDeTitulo;

    private Categoria categoriaPrueba;
    private Categoria categoriaFiltro;

    private Etiqueta etiquetaOlavarria;
    private Etiqueta etiquetaGrave;

    private Administrador administrador;


    @BeforeEach
    public void setUp()
            throws ArchivoInvalidoException, ObjetoNoNuloException, CampoObligatorioException
    {

        // Escenario 1.1
        String path = "src\\main\\resources\\csv\\Escenario1.csv";
        fuente = new FuenteEstatica(path);
        // Seteamos el tipo de algoritmo para leer CSVs
        LectorArchivoStrategy lectorArchivo = new LectorCsvStrategy();
        fuente.setLector(lectorArchivo);
        fuente.cargarHechos();


        administrador = new Administrador("Administrador", "Pepito", 0);




        // Escenario 1.2
        criterioFechaAcontecimiento = new CriterioFechaAcontecimiento(fechaInicial, fechaFinal);
        categoriaPrueba = new Categoria("Caída de aeronave");
        criterioCategoria = new CriterioCategoria(categoriaPrueba);


        // Escenario 1.3
        categoriaFiltro = new Categoria("Caída de Aeronave");
        filtroCategoria = new CriterioCategoria(categoriaFiltro);

        // Escenario 1.4
        filtroDeTitulo = new CriterioTitulo("Caída de aeronave impacta en Olavarría");
        etiquetaOlavarria = new Etiqueta("Olavarría");
        etiquetaGrave = new Etiqueta("Grave");

        //CriterioDePertenencia criterioCombinado = filtroCategoria.and(criterioFechaAcontecimiento);
        CriterioDePertenencia criterioSmoke = new CriterioSmoke();

        coleccionPrueba = new Coleccion("Coleccion Prueba", criterioSmoke , administrador);
        coleccionPrueba.agregarFuente(fuente);
    }

    // Test Escenario 1: mostrar cómo se crea una colección de forma manual a partir de estos datos.
    @Test
    @DisplayName("Como persona administradora, deseo crear una colección.")
    public void comoPersonaAdministradora() {
        Assertions.assertEquals(5, coleccionPrueba.obtenerHechosDeFuente().size());
    }

    // Test Escenario 1.2: mostrar que el filtrado de hechos por criterios de pertenencia se hace correctamente.
    @Test
    @DisplayName("Deseo agregar criterios de pertenencia.")
    public void criterioDePertenencia() {

        coleccionPrueba.setCriterioDePertenencia(criterioFechaAcontecimiento);
        coleccionPrueba.obtenerHechosDeFuente().forEach(hecho -> hecho.mostrar()); // 3
        Assertions.assertEquals(3, coleccionPrueba.obtenerHechosDeFuente().size());

        System.out.println("-------------------------------------------------------------------------");

        //Cambiamos el criterio de pertenencia a solo por categoría
        coleccionPrueba.setCriterioDePertenencia(criterioCategoria);
        coleccionPrueba.obtenerHechosDeFuente().forEach(hecho -> hecho.mostrar()); // 2
        Assertions.assertEquals(2, coleccionPrueba.obtenerHechosDeFuente().size());
    }

    // Test Escenario 1.3: mostrar que el filtrado de hechos por un nuevo criterio que ingresa el usuario se hace correctamente
    @Test
    @DisplayName("Deseo aplicar filtros por visualizador")
    public void aplicarFiltros() {
        coleccionPrueba.filtrarHechosPor(filtroCategoria).forEach(hecho -> hecho.mostrar());
        Assertions.assertEquals(0, coleccionPrueba.filtrarHechosPor(filtroCategoria).size());
    }

    // Test Escenario 1.4: mostrar que las etiquetas se guardan correctamente en el hecho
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