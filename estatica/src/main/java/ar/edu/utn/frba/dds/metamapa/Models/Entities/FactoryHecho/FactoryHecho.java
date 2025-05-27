package ar.edu.utn.frba.dds.metaMapa.models.entities.factoryHecho;

import ar.edu.utn.frba.dds.metaMapa.dtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.UbicacionDTO;
import ar.edu.utn.frba.dds.metaMapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.metaMapa.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.validadores.Validador;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdGenerador;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FactoryHecho {
    // Consideramos que al crearHecho le va a tener que llegar un vector ordenado por: Titulo, Desc, Cat, Lat, Long, Fecha
    // Si se llega a agregar o quitar una de las columnas mencionadas unicamente eliminamos ese campo en el enum y sacamos el campo acá
    public static HechoOutputDTO crearHecho(String[] partesHecho, Integer idFuente) throws ObjetoNoNuloException {
        Validador.esNoNulo(FactoryHecho.class, (Object) partesHecho);
        int TITULO = CabeceraArchivo.TITULO.ordinal();
        int DESCRIPCION = CabeceraArchivo.DESCRIPCION.ordinal();
        int CATEGORIA = CabeceraArchivo.CATEGORIA.ordinal();
        int LATITUD = CabeceraArchivo.LATITUD.ordinal();
        int LONGITUD = CabeceraArchivo.LONGITUD.ordinal();
        int FECHA_HECHO = CabeceraArchivo.FECHA_HECHO.ordinal();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            return HechoOutputDTO.builder()
                    .idFuente(idFuente)
                    .idHecho(IdGenerador.generarId())
                    .titulo(partesHecho[TITULO])
                    .descripcion(partesHecho[DESCRIPCION])
                    .categoria(new CategoriaDTO(partesHecho[CATEGORIA]))
                    .ubicacion(new UbicacionDTO(
                            partesHecho[LATITUD],
                            partesHecho[LONGITUD]
                    ))
                    .fechaAlta(LocalDateTime.now())
                    .fechaDeAcontecimiento(LocalDate.parse(partesHecho[FECHA_HECHO], formatter).atStartOfDay())
                    .origen(OrigenHecho.ESTATICA.name())
                    .updateAt(LocalDateTime.now())
                    .build();
        } catch (Exception e) {

            e.printStackTrace();
            throw e;
        }

    }
}