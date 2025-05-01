package ar.edu.utn.frba.dds.domain.fuentes.FactoryHecho;

import ar.edu.utn.frba.dds.domain.hechos.Categoria;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import ar.edu.utn.frba.dds.domain.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.domain.hechos.Ubicacion;
import ar.edu.utn.frba.dds.domain.validadores.Validador;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FactoryHecho {
    // Consideramos que al crearHecho le va a tener que llegar un vector ordenado por: Titulo, Desc, Cat, Lat, Long, Fecha
    // Si se llega a agregar o quitar una de las columnas mencionadas unicamente eliminamos ese campo en el enum y sacamos el campo acá
    public static Hecho crearHecho(String[] partesHecho) {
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
        // ToDo: aplicar builder de facu
        Hecho hecho = new Hecho(partesHecho[TITULO], partesHecho[DESCRIPCION], ubicacion, fecha, categoria, OrigenHecho.ESTATICA);
        return hecho;
    }
}