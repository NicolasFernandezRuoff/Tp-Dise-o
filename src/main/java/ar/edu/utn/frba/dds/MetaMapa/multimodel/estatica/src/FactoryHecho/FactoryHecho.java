package FactoryHecho;

import src.exceptions.ObjetoNoNuloException;
import src.hechos.Categoria;
import src.hechos.Hecho;
import src.hechos.OrigenHecho;
import src.hechos.Ubicacion;
import src.validadores.Validador;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FactoryHecho {
    // Consideramos que al crearHecho le va a tener que llegar un vector ordenado por: Titulo, Desc, Cat, Lat, Long, Fecha
    // Si se llega a agregar o quitar una de las columnas mencionadas unicamente eliminamos ese campo en el enum y sacamos el campo acá
    public static Hecho crearHecho(String[] partesHecho) throws ObjetoNoNuloException {
        Validador.esNoNulo(FactoryHecho.class, (Object) partesHecho);

        int TITULO = CabeceraArchivo.TITULO.ordinal();
        int DESCRIPCION = CabeceraArchivo.DESCRIPCION.ordinal();
        int CATEGORIA = CabeceraArchivo.CATEGORIA.ordinal();
        int LATITUD = CabeceraArchivo.LATITUD.ordinal();
        int LONGITUD = CabeceraArchivo.LONGITUD.ordinal();
        int FECHA_HECHO = CabeceraArchivo.FECHA_HECHO.ordinal();

        Categoria categoria = new Categoria(partesHecho[CATEGORIA]);
        Ubicacion ubicacion = new Ubicacion(partesHecho[LATITUD], partesHecho[LONGITUD]);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fecha = LocalDate.parse(partesHecho[FECHA_HECHO], formatter);

        return Hecho
                .builder()
                .titulo(partesHecho[TITULO])
                .descripcion(partesHecho[DESCRIPCION])
                .ubicacion(ubicacion)
                .fechaAcontecimiento(fecha)
                .categoria(categoria)
                .origen(OrigenHecho.ESTATICA)
                .build();
    }
}