package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.IEstadistica;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.solicitudes.EstadisticasSolicitudesSpam;

public class EstadisticaMapper {

    public static IEstadisticaDTO toDTO(IEstadistica estadistica){

        if (estadistica instanceof EstadisticasHechosCategorias estaHechoCate){
            return EstadisticaHechosCategoriaDTO.builder()
                    .categoria(estaHechoCate.getCategoria().getNombre())
                    .cantidadHechos(estaHechoCate.getCantidadHechos())
                    .build();
        }

        else if (estadistica instanceof EstadisticasHechosHoraCategorias estaHechoHoraCate){
            return EstadisticaHechosHoraCategoriaDTO.builder()
                    .categoria(estaHechoHoraCate.getCategoria().getNombre())
                    .cantidadHechos(estaHechoHoraCate.getCantidadHechos())
                    .hora(estaHechoHoraCate.getHora())
                    .build();
        }

        else if (estadistica instanceof EstadisticasHechosProvinciaCategorias estaHechoProvCate){
            return EstadisticaHechosProvinciaCategoriaDTO.builder()
                    .categoria(estaHechoProvCate.getCategoria().getNombre())
                    .nombreProvincia(estaHechoProvCate.getNombreProvincia())
                    .cantidadHechos(estaHechoProvCate.getCantidadHechos())
                    .build();
        }

        else if (estadistica instanceof EstadisticasHechosProvinciasColecciones estaHechoProvColec){
            long coleccionId = estaHechoProvColec.getColeccion() != null ? estaHechoProvColec.getColeccion().getId() : 0L;
            String nombreColeccion = estaHechoProvColec.getColeccion() != null ? estaHechoProvColec.getColeccion().getTitulo() : "Sin colección";
            return EstadisticaHechosProvinciaColeccionDTO.builder()
                    .nombreProvincia(estaHechoProvColec.getNombreProvincia())
                    .cantidadHechos(estaHechoProvColec.getCantidadHechos())
                    .coleccion(coleccionId)
                    .nombreColeccion(nombreColeccion)
                    .build();
        }

        else if (estadistica instanceof EstadisticasSolicitudesSpam estaSoliSpam){
            return EstadisticasSolicitudesSpamDTO.builder()
                    .cantidadSolicitudes(estaSoliSpam.getCantidadSolicitudes())
                    .cantidadSpam(estaSoliSpam.getCantidadSpam())
                    .build();
        } else {
            throw new IllegalArgumentException(
                    "Tipo de estadística no soportado: " + estadistica.getClass().getName()
            );
        }
    }
}
