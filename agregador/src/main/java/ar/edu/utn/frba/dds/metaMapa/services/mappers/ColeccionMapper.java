package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionOutputDTO;

public class ColeccionMapper {

    public static ColeccionOutputDTO toDTO(Coleccion coleccion) {
        return ColeccionOutputDTO.builder()
                .id(coleccion.getId())
                .titulo(coleccion.getTitulo())
                .descripcion(coleccion.getDescripcion())
                .algoritmoConsenso(coleccion.getAlgoritmoConsenso() != null ?
                        AlgoritmoConsenso.valueOf(coleccion.getAlgoritmoConsenso().getNombre()) :
                        AlgoritmoConsenso.SIN_CONSENSO)
                .fuentes(coleccion.getFuentes())
                .build();
    }

    public static Coleccion toDomain(ColeccionInputDTO coleccionDTO) {
        return new Coleccion(
                coleccionDTO.getTitulo(),
                coleccionDTO.getCriterioDePertenencia(),
                getAlgoritmoConsenso(coleccionDTO.getAlgoritmoConsenso())
        );
    }

    public static Coleccion toDomain(ColeccionOutputDTO coleccionDTO) {
        return new Coleccion(
                coleccionDTO.getTitulo(),
                coleccionDTO.getCriterioDePertenencia(),
                getAlgoritmoConsenso(coleccionDTO.getAlgoritmoConsenso())
        );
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
