package ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores.ElaboradorEstadisticasHechosPorProvinciaCategoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores.ElaboradorEstadisticasPorCategoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores.ElaboradorEstadisticasPorHoraYCategoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.elaboradores.ElaboradorEstadisticasPorProvinciaColeccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.GestorHechos;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Getter
public class ProcesadorEstadisticasHechos {
    private GestorHechos gestorHechos;
    private GestorCategorias gestorCategorias;
    private GestorColecciones gestorColecciones;
    private ElaboradorValueObject elaboradorValueObject;

    private List<EstadisticasHechosCategorias> estadisticasHechosCategorias;
    private List<EstadisticasHechosProvinciaCategorias> estadisticasHechosProvinciaCategorias;
    private List<EstadisticasHechosProvinciasColecciones> estadisticasHechosProvinciasColecciones;
    private List<EstadisticasHechosHoraCategorias> estadisticasHechosHoraCategorias;

    private List<Coleccion> colecciones;
    private List<Categoria> categorias;

    public ProcesadorEstadisticasHechos() {
        System.out.println("CREANDO GESTORES !!");
        this.gestorHechos = new GestorHechos();
        this.gestorCategorias = new GestorCategorias();
        this.gestorColecciones = new GestorColecciones();
        this.elaboradorValueObject = new ElaboradorValueObject();
    }

    public void obtenerEstadisticas() {
        List<Hecho> hechos = gestorHechos.solicitar();
        this.colecciones = gestorColecciones.solicitar();
        this.categorias = gestorCategorias.solicitar();
        this.generarEstadisticas(hechos, colecciones, categorias);
    }

    private void generarEstadisticas(List<Hecho> hechos,
                                    List<Coleccion> colecciones,
                                    List<Categoria> categorias){
        this.estadisticasHechosCategorias = elaboradorValueObject.getElaboradorPorCategoria().elaborarEstadicias(colecciones, hechos, categorias);
        this.estadisticasHechosProvinciaCategorias = elaboradorValueObject.getElaboradorPorProvinciaCategoria().elaborarEstadicias(colecciones, hechos, categorias);
        this.estadisticasHechosProvinciasColecciones = elaboradorValueObject.getElaboradorPorProvinciaColeccion().elaborarEstadicias(colecciones, hechos, categorias);
        this.estadisticasHechosHoraCategorias = elaboradorValueObject.getElaboradorPorHoraYCategoria().elaborarEstadicias(colecciones, hechos, categorias);
    }


}