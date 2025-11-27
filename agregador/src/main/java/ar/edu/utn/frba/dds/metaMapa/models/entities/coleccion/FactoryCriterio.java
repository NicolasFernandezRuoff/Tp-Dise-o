package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CategoriaNotFound;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICategoriaRepository;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public class FactoryCriterio {

    public static CriterioDePertenencia crearCriterio(CriterioDTO criterioDTO, ICategoriaRepository categoriaRepository) {

        if(criterioDTO.getCategoria() != null && !criterioDTO.getCategoria().isBlank()){
            Optional<Categoria> categoria = categoriaRepository.findByDescripcionOptional(criterioDTO.getCategoria());
            if (categoria.isEmpty()) {throw new CategoriaNotFound(criterioDTO.getCategoria());}
            return new CriterioCategoria(categoria.get());
        }

        if(criterioDTO.getLatitud() != null && criterioDTO.getLongitud() != null){
            Ubicacion ubi = new Ubicacion(criterioDTO.getLongitud(), criterioDTO.getLatitud());
            return new CriterioUbicacion(ubi);
        }


        if (criterioDTO.getFechaInicio() != null && !criterioDTO.getFechaInicio().isBlank()
                && criterioDTO.getFechaFin() != null && !criterioDTO.getFechaFin().isBlank()) {

            LocalDateTime inicio = LocalDate.parse(criterioDTO.getFechaInicio()).atStartOfDay();
            LocalDateTime fin = LocalDate.parse(criterioDTO.getFechaFin()).atStartOfDay();

            return new CriterioFechaAcontecimiento(inicio, fin);
        }

        if(criterioDTO.getTitulo() != null && !criterioDTO.getTitulo().isBlank()){
            return new CriterioTitulo(criterioDTO.getTitulo());
        }

        return new CriterioSmoke();
    }

}
