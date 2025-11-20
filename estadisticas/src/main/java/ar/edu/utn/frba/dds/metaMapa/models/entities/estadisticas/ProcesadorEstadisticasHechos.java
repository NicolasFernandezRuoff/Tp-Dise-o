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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
@Getter
public class ProcesadorEstadisticasHechos {
    private final GestorHechos gestorHechos;
    private final GestorCategorias gestorCategorias;
    private final GestorColecciones gestorColecciones;
    private final ElaboradorValueObject elaboradorValueObject;

    private List<EstadisticasHechosCategorias> estadisticasHechosCategorias;
    private List<EstadisticasHechosProvinciaCategorias> estadisticasHechosProvinciaCategorias;
    private List<EstadisticasHechosProvinciasColecciones> estadisticasHechosProvinciasColecciones;
    private List<EstadisticasHechosHoraCategorias> estadisticasHechosHoraCategorias;

    private List<Coleccion> colecciones;
    private List<Categoria> categorias;

    @Autowired
    public ProcesadorEstadisticasHechos(GestorHechos gestorHechos, 
                                       GestorCategorias gestorCategorias, 
                                       GestorColecciones gestorColecciones) {
        this.gestorHechos = gestorHechos;
        this.gestorCategorias = gestorCategorias;
        this.gestorColecciones = gestorColecciones;
        this.elaboradorValueObject = new ElaboradorValueObject();
    }

    public void obtenerEstadisticas() {
        System.out.println("[ProcesadorEstadisticasHechos] Iniciando obtención de estadísticas...");
        
        try {
            System.out.println(" [ProcesadorEstadisticasHechos] Obteniendo hechos del agregador...");
            List<Hecho> hechos = gestorHechos.solicitar();
            System.out.println(" [ProcesadorEstadisticasHechos] Hechos obtenidos: " + (hechos != null ? hechos.size() : 0));
            
            System.out.println(" [ProcesadorEstadisticasHechos] Obteniendo colecciones...");
            this.colecciones = gestorColecciones.solicitar();
            System.out.println(" [ProcesadorEstadisticasHechos] Colecciones obtenidas: " + (colecciones != null ? colecciones.size() : 0));
            
            System.out.println(" [ProcesadorEstadisticasHechos] Obteniendo categorías...");
            this.categorias = gestorCategorias.solicitar();
            System.out.println(" [ProcesadorEstadisticasHechos] Categorías obtenidas: " + (categorias != null ? categorias.size() : 0));
            
            System.out.println(" [ProcesadorEstadisticasHechos] Generando estadísticas...");
            this.generarEstadisticas(hechos, colecciones, categorias);
            System.out.println(" [ProcesadorEstadisticasHechos] Estadísticas generadas exitosamente");
        } catch (Exception e) {
            System.out.println(" [ProcesadorEstadisticasHechos] Error al obtener estadísticas: " + e.getMessage());
            throw new RuntimeException("No se pudieron obtener las estadísticas. Verifique que el servicio del agregador esté disponible en el puerto 8081.", e);
        }
    }

    private void generarEstadisticas(List<Hecho> hechos,
                                    List<Coleccion> colecciones,
                                    List<Categoria> categorias){
        this.estadisticasHechosCategorias = elaboradorValueObject.getElaboradorPorCategoria().elaborarEstadisticas(colecciones, hechos, categorias);
        this.estadisticasHechosProvinciaCategorias = elaboradorValueObject.getElaboradorPorProvinciaCategoria().elaborarEstadisticas(colecciones, hechos, categorias);
        this.estadisticasHechosProvinciasColecciones = elaboradorValueObject.getElaboradorPorProvinciaColeccion().elaborarEstadisticas(colecciones, hechos, categorias);
        this.estadisticasHechosHoraCategorias = elaboradorValueObject.getElaboradorPorHoraYCategoria().elaborarEstadisticas(colecciones, hechos, categorias);
    }


}