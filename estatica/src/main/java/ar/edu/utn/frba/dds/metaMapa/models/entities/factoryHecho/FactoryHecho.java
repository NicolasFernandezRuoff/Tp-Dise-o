package ar.edu.utn.frba.dds.metaMapa.models.entities.factoryHecho;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.metaMapa.models.validadores.Validador;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdGenerador;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FactoryHecho {
    private static final Logger log = LoggerFactory.getLogger(FactoryHecho.class.getName());
    // Consideramos que al crearHecho le va a tener que llegar un vector ordenado por: Titulo, Desc, Cat, Lat, Long, Fecha
    // Si se llega a agregar o quitar una de las columnas mencionadas unicamente eliminamos ese campo en el enum y sacamos el campo acá
    public static Hecho crearHecho(String[] partesHecho, Long idFuente) throws ObjetoNoNuloException {
        Validador.esNoNulo(FactoryHecho.class, (Object) partesHecho);
        int TITULO = CabeceraArchivo.TITULO.ordinal();
        int DESCRIPCION = CabeceraArchivo.DESCRIPCION.ordinal();
        int CATEGORIA = CabeceraArchivo.CATEGORIA.ordinal();
        int LATITUD = CabeceraArchivo.LATITUD.ordinal();
        int LONGITUD = CabeceraArchivo.LONGITUD.ordinal();
        int FECHA_HECHO = CabeceraArchivo.FECHA_HECHO.ordinal();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try {
            return Hecho.builder()
                    .idFuente(idFuente)
                    .id(IdGenerador.generarId())
                    .titulo(partesHecho[TITULO])
                    .descripcion(partesHecho[DESCRIPCION])
                    .categoria(new Categoria(partesHecho[CATEGORIA]))
                    .ubicacion(new Ubicacion(
                            partesHecho[LATITUD],
                            partesHecho[LONGITUD]
                    ))
                    .fechaAlta(LocalDateTime.now())
                    .fechaAcontecimiento(partesHecho[FECHA_HECHO])
                    .origen(OrigenHecho.ESTATICA)
                    .updateAt(LocalDateTime.now())
                    .consensuado(true) // Por defecto Esta consensuado ???????
                    .build();
        } catch (Exception e) {
            log.warn(e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
