package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class FactoryCriterio {

    public static CriterioDePertenencia crearCriterio(CriterioDTO criterioDTO) {

        if(criterioDTO.getCategoria() != null && !criterioDTO.getCategoria().isBlank()){
            return new CriterioCategoria(new Categoria(criterioDTO.getCategoria()));
        }

        if(criterioDTO.getLatitud() != null && criterioDTO.getLongitud() != null){
            Ubicacion ubi = new Ubicacion(criterioDTO.getLongitud(), criterioDTO.getLatitud());
            return new CriterioUbicacion(ubi);
        }

        if(criterioDTO.getFechaFin() != null && criterioDTO.getFechaInicio() != null){
            LocalDateTime inicio = LocalDate.parse(criterioDTO.getFechaInicio()).atTime(0,0);  //todo pasarlo a LocalDate
            LocalDateTime fin = LocalDate.parse(criterioDTO.getFechaFin()).atTime(0,0);
            return new CriterioFechaAcontecimiento(inicio, fin);
        }

        if(criterioDTO.getTitulo() != null && !criterioDTO.getTitulo().isBlank()){
            return new CriterioTitulo(criterioDTO.getTitulo());
        }

        return new CriterioSmoke();
    }

}
