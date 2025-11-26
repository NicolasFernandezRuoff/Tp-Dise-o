package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.FactoryCriterio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICategoriaRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Collectors;

public class ColeccionMapper {

    public static ColeccionOutputDTO toDTO(Coleccion coleccion) {

        //System.out.println("Mapper Coleccion a DTO algoritmo de consenso: " + coleccion.getNombreAlgoritmoConsenso());


        return ColeccionOutputDTO.builder()
                .id(coleccion.getId())
                .titulo(coleccion.getTitulo())
                .descripcion(coleccion.getDescripcion())
                .algoritmoConsenso(coleccion.getAlgoritmoConsenso())
                .fuentes(coleccion.getFuentes().stream().map(FuenteMapper::toDTO).collect(Collectors.toList()))
                .criterioDePertenencia(
                        coleccion.getCriterios() == null ? null :
                        coleccion.getCriterios()
                                .stream()
                                .map(CriterioDePertenencia::toDTO)
                                .collect(Collectors.toList())
                )
                .build();
    }

    public static Coleccion toDomain(ColeccionInputDTO coleccionDTO) {

        return Coleccion.builder()
                .titulo(coleccionDTO.getTitulo())
                //.criterioDePertenencia(FactoryCriterio.crear(coleccionDTO.getCriterioDePertenencia()))
                //.algoritmoConsenso(getAlgoritmoConsenso(coleccionDTO.getAlgoritmoConsenso()))
                .algoritmoConsenso(coleccionDTO.getAlgoritmoConsenso())
                .algoritmoConsensoType(getAlgoritmoConsenso(coleccionDTO.getAlgoritmoConsenso()))
                .fuentes(coleccionDTO.getFuentes().stream().map(FuenteMapper::toDomain).collect(Collectors.toList()))
                .descripcion(coleccionDTO.getDescripcion())
                .build();
    }

    public static Coleccion toDomainSinFuentes(ColeccionInputDTO coleccionDTO, ICategoriaRepository categoriaRepository) {



        return Coleccion.builder()
                .titulo(coleccionDTO.getTitulo())
                .criterios(coleccionDTO.getCriterioDePertenencia() == null? null : coleccionDTO.getCriterioDePertenencia().stream()
                        .map(criterio -> FactoryCriterio.crearCriterio(criterio, categoriaRepository))
                        .collect(Collectors.toList()))
                .algoritmoConsenso(coleccionDTO.getAlgoritmoConsenso())
                .algoritmoConsensoType(getAlgoritmoConsenso(coleccionDTO.getAlgoritmoConsenso()))
                .descripcion(coleccionDTO.getDescripcion())
                .fuentes(new ArrayList<>())
                .build();
    }

    private static IAlgoritmoConsenso getAlgoritmoConsenso(AlgoritmoConsenso algoritmoConsensoEnum) {
        if (algoritmoConsensoEnum == null) {
            return new SinConsenso();
        }

        return switch (algoritmoConsensoEnum) {
            case MULTIPLES_MENCIONES -> new MultiplesMenciones();
            case MAYORIA_SIMPLE -> new MayoriaSimple();
            case CONSENSO_ABSOLUTO -> new ConsensoAbsoluto();
            case SIN_CONSENSO -> new SinConsenso();
        };
    }
}