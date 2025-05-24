package ar.edu.utn.frba.dds.metaMapa.models.Entities.FactoryHecho;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.metaMapa.models.Utils.IdHechosGenerador;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.UbicacionDTO;
import ar.edu.utn.frba.dds.MetaMapa.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.MetaMapa.validadores.Validador;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FactoryHecho {
    // Consideramos que al crearHecho le va a tener que llegar un vector ordenado por: Titulo, Desc, Cat, Lat, Long, Fecha
    // Si se llega a agregar o quitar una de las columnas mencionadas unicamente eliminamos ese campo en el enum y sacamos el campo acá
    public static HechoOutputDTO crearHecho(String[] partesHecho, Integer idFuente) throws ObjetoNoNuloException {
        Validador.esNoNulo(FactoryHecho.class, (Object) partesHecho);
        System.out.println("ENTRE A PARTE DE HECHO");
        int TITULO = CabeceraArchivo.TITULO.ordinal();
        int DESCRIPCION = CabeceraArchivo.DESCRIPCION.ordinal();
        int CATEGORIA = CabeceraArchivo.CATEGORIA.ordinal();
        int LATITUD = CabeceraArchivo.LATITUD.ordinal();
        int LONGITUD = CabeceraArchivo.LONGITUD.ordinal();
        int FECHA_HECHO = CabeceraArchivo.FECHA_HECHO.ordinal();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        System.out.println("ANTES DE CREAR EL DTO");
        System.out.println(idFuente);

        try {
            return HechoOutputDTO.builder()
                    .idFuente(idFuente)
                    .idHecho(IdHechosGenerador.generarId())
                    .titulo(partesHecho[TITULO])
                    .descripcion(partesHecho[DESCRIPCION])
                    .categoria(partesHecho[CATEGORIA])
                    .ubicacion(new UbicacionDTO(
                            partesHecho[LATITUD],
                            partesHecho[LONGITUD]
                    ))
                    .fechaAlta(LocalDate.now().atStartOfDay())
                    .fechaHecho(LocalDate.parse(partesHecho[FECHA_HECHO], formatter).atStartOfDay())
                    .origen(OrigenHecho.ESTATICA.name())
                    .build();
        } catch (Exception e) {
            System.out.println("Error construyendo HechoOutputDTO con datos:");
            for (int i = 0; i < partesHecho.length; i++) {
                System.out.println("Parte[" + i + "]: " + partesHecho[i]);
            }
            e.printStackTrace();
            throw e;
        }

    }
}