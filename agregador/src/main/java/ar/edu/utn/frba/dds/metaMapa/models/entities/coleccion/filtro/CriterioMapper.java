package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;

import java.util.List;
import java.util.stream.Collectors;

public class CriterioMapper {

    public static CriterioDTO toDTO(CriterioDePertenencia criterio) {

        CriterioDTO.CriterioDTOBuilder builder = CriterioDTO.builder();

        if (criterio instanceof CriterioCategoria) {
            CriterioCategoria critCat = (CriterioCategoria) criterio;
            builder.categoria(critCat.getCategoria().getDescripcion());

        } else if (criterio instanceof CriterioUbicacion) {
            CriterioUbicacion critUbi = (CriterioUbicacion) criterio;
            builder.latitud(String.valueOf(critUbi.getUbicacion().getLatitud()));
            builder.longitud(String.valueOf(critUbi.getUbicacion().getLongitud()));

        } else if (criterio instanceof CriterioFechaAcontecimiento) {
            CriterioFechaAcontecimiento critFecha = (CriterioFechaAcontecimiento) criterio;
            builder.fechaInicio(critFecha.getFechaInicial().toLocalDate().toString());
            builder.fechaFin(critFecha.getFechaFinal().toLocalDate().toString());

        } else if (criterio instanceof CriterioTitulo) {
            CriterioTitulo critTit = (CriterioTitulo) criterio;
            builder.titulo(critTit.getTitulo());
        }

        return builder.build();
    }

    public static List<CriterioDTO> toDTOs(List<CriterioDePertenencia> criterios) {
        return criterios.stream()
                .map(CriterioMapper::toDTO)
                .collect(Collectors.toList());
    }
}